package org.example.Kernel;

import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import org.example.Kernel.Process.*;
import org.example.Kernel.Process.Process;
import org.example.Kernel.Resource.*;

public class Kernel {
  private static final Kernel instance = new Kernel();

  private ResourceList resourceList;

  private Process runningProcess;

  private ProcessList readyProcesses;
  private ProcessList readyStoppedProcesses;
  private ProcessList blockedProcesses;
  private ProcessList blockedStoppedProcesses;

  public static Kernel getInstance() {
    return instance;
  }

  private Kernel() {
    resourceList = new ResourceList();

    runningProcess = null;

    readyProcesses = new ProcessList();
    readyStoppedProcesses = new ProcessList();
    blockedProcesses = new ProcessList();
    blockedStoppedProcesses = new ProcessList();
  }

  public ResourceList getResourceList() {
    return resourceList;
  }

  public Process getRunningProcess() {
    return runningProcess;
  }

  public ProcessList getReadyProcesses() {
    return readyProcesses;
  }

  public ProcessList getReadyStoppedProcesses() {
    return readyStoppedProcesses;
  }

  public ProcessList getBlockedProcesses() {
    return blockedProcesses;
  }

  public ProcessList getBlockedStoppedProcesses() {
    return blockedStoppedProcesses;
  }

  public Process createProcess(
      String name,
      CPUState cpuState,
      Process.State state,
      Process.Priority priority,
      Process parent,
      ProcessFactory factory) {
    if (factory == null) {
      throw new IllegalArgumentException("Factory cannot be null");
    }
    if (name == null) {
      throw new IllegalArgumentException("Name cannot be null");
    }
    if (cpuState == null) {
      throw new IllegalArgumentException("CPU state cannot be null");
    }
    if (state == null) {
      throw new IllegalArgumentException("State cannot be null");
    }
    if (priority == null) {
      throw new IllegalArgumentException("Priority cannot be null");
    }
    if (state == Process.State.RUNNING) {
      throw new IllegalArgumentException("A new process must start in a non-running state");
    }

    int pid = IDGenerator.getInstance().getCurrentProcessId();
    Process newProcess =
        Objects.requireNonNull(
            factory.create(pid, name, cpuState, state, priority, parent), "created process");
    if (newProcess.getId() != pid
        || !Objects.equals(newProcess.getName(), name)
        || newProcess.getCpuState() != cpuState
        || newProcess.getState() != state
        || newProcess.getPriority() != priority
        || newProcess.getParent() != parent) {
      throw new IllegalArgumentException("Factory must use the supplied process attributes");
    }
    if (newProcess.getParent() != null) {
      requireRegistered(newProcess.getParent());
      newProcess.getParent().getChildren().addProcess(newProcess);
    }

    addProcessToState(newProcess, state);
    schedule();
    return newProcess;
  }

  public void stopProcess(Process process) {
    requireRegistered(process);
    Process.State stoppedState;
    switch (process.getState()) {
      case RUNNING:
      case READY:
        stoppedState = Process.State.READY_STOPPED;
        break;
      case BLOCKED:
        stoppedState = Process.State.BLOCKED_STOPPED;
        break;
      default:
        throw new IllegalStateException("Process cannot be stopped from its current state");
    }
    moveProcessToState(process, stoppedState);
    schedule();
  }

  public void activateProcess(Process process) {
    requireRegistered(process);
    Process.State activeState;
    switch (process.getState()) {
      case READY_STOPPED:
        activeState = Process.State.READY;
        break;
      case BLOCKED_STOPPED:
        activeState = Process.State.BLOCKED;
        break;
      default:
        throw new IllegalStateException("Only a stopped process can be activated");
    }
    moveProcessToState(process, activeState);
    schedule();
  }

  public void deleteProcess(Process process) {
    requireRegistered(process);
    deleteProcessAndChildren(process);
    schedule();
  }

  private void deleteProcessAndChildren(Process process) {
    for (Process child : process.getChildren().getProcesses()) {
      deleteProcessAndChildren(child);
    }

    // a dead process must not receive elements later
    for (Resource resource : resourceList.getResources()) {
      resource.getWaiting().removeIf(request -> request.getProcess() == process);
    }
    for (Resource resource : List.copyOf(process.getCreatedResources().getResources())) {
      unregisterResource(resource);
    }

    releaseHeldElements(process);
    removeProcessFromState(process, process.getState());

    if (process.getParent() != null) {
      process.getParent().getChildren().removeProcess(process);
    }
  }

  private void releaseHeldElements(Process process) {
    for (Resource resource : process.getHeldResources()) {
      List<Element> held = process.takeElements(resource);
      if (!resource.isReusable() || !resourceList.getResources().contains(resource)) {
        continue;
      }
      for (Element element : held) {
        resource.getElements().add(new Element(element.getData(), process, null));
      }
      distribute(resource);
    }
  }

  private void moveProcessToState(Process process, Process.State nextState) {
    Process.State currentState = process.getState();
    if (currentState == nextState) {
      return;
    }
    removeProcessFromState(process, currentState);
    process.setState(nextState);
    addProcessToState(process, nextState);
  }

  private void removeProcessFromState(Process process, Process.State state) {
    boolean removed;
    switch (state) {
      case RUNNING:
        removed = runningProcess == process;
        if (removed) {
          process.setCpuState(new CPUState()); // save registers
          runningProcess = null;
        }
        break;
      case READY:
        removed = removeFromList(readyProcesses, process);
        break;
      case READY_STOPPED:
        removed = removeFromList(readyStoppedProcesses, process);
        break;
      case BLOCKED:
        removed = removeFromList(blockedProcesses, process);
        break;
      case BLOCKED_STOPPED:
        removed = removeFromList(blockedStoppedProcesses, process);
        break;
      default:
        throw new IllegalStateException("Unknown process state: " + state);
    }
    if (!removed) {
      throw new IllegalStateException("Process is not registered in its current state");
    }
  }

  private boolean removeFromList(ProcessList list, Process process) {
    if (!list.containsProcess(process)) {
      return false;
    }
    list.removeProcess(process);
    return true;
  }

  private void addProcessToState(Process process, Process.State state) {
    switch (state) {
      case RUNNING:
        if (runningProcess != null) {
          throw new IllegalStateException("A process is already running");
        }
        runningProcess = process;
        process.getCpuState().load(); // restore registers
        break;
      case READY:
        readyProcesses.addProcess(process);
        break;
      case READY_STOPPED:
        readyStoppedProcesses.addProcess(process);
        break;
      case BLOCKED:
        blockedProcesses.addProcess(process);
        break;
      case BLOCKED_STOPPED:
        blockedStoppedProcesses.addProcess(process);
        break;
      default:
        throw new IllegalStateException("Unknown process state: " + state);
    }
  }

  private void requireRegistered(Process process) {
    if (process == null) {
      throw new IllegalArgumentException("Process cannot be null");
    }
    Process.State state = process.getState();
    boolean registered;
    switch (state) {
      case RUNNING:
        registered = runningProcess == process;
        break;
      case READY:
        registered = readyProcesses.containsProcess(process);
        break;
      case READY_STOPPED:
        registered = readyStoppedProcesses.containsProcess(process);
        break;
      case BLOCKED:
        registered = blockedProcesses.containsProcess(process);
        break;
      case BLOCKED_STOPPED:
        registered = blockedStoppedProcesses.containsProcess(process);
        break;
      default:
        throw new IllegalStateException("Unknown process state: " + state);
    }
    if (!registered) {
      throw new IllegalArgumentException("Process is not registered with this kernel");
    }
  }

  public Resource getResource(String name) {
    for (Resource resource : resourceList.getResources()) {
      if (resource.getName().equals(name)) {
        return resource;
      }
    }
    throw new IllegalArgumentException("No such resource: " + name);
  }

  /** Creates a message resource: its elements are discarded with their holder. */
  public Resource createResource(String name, Process creator) {
    return createResource(name, creator, false);
  }

  public Resource createResource(String name, Process creator, boolean reusable) {
    requireRegistered(creator);
    int id = IDGenerator.getInstance().getCurrentResourceId();
    Resource resource = new Resource(id, name, creator, reusable);
    resourceList.addResource(resource);
    creator.getCreatedResources().addResource(resource);
    schedule();
    return resource;
  }

  public void deleteResource(Resource resource) {
    unregisterResource(resource);
    schedule();
  }

  private void unregisterResource(Resource resource) {
    resourceList.removeResource(resource);
    resource.getCreator().getCreatedResources().removeResource(resource);
  }

  public void requestResource(Resource resource, Process process, int count) {
    requireRegistered(process);
    Resource.Request request = new Resource.Request(process, count);
    addByPriority(resource.getWaiting(), request);
    distribute(resource);
    if (resource.getWaiting().contains(request)) {
      boolean stopped = process.getState() == Process.State.READY_STOPPED;
      moveProcessToState(process, stopped ? Process.State.BLOCKED_STOPPED : Process.State.BLOCKED);
    }
    schedule();
  }

  /** Higher priority waits in front; equal priorities keep arrival order. */
  private void addByPriority(List<Resource.Request> waiting, Resource.Request request) {
    int index = 0;
    while (index < waiting.size()
        && waiting
                .get(index)
                .getProcess()
                .getPriority()
                .compareTo(request.getProcess().getPriority())
            >= 0) {
      index++;
    }
    waiting.add(index, request);
  }

  public void releaseResource(Resource resource, Element element) {
    resource.getElements().add(element);
    distribute(resource);
    schedule();
  }

  private void distribute(Resource resource) {
    Iterator<Resource.Request> requests = resource.getWaiting().iterator();
    while (requests.hasNext()) {
      Resource.Request request = requests.next();
      Process process = request.getProcess();
      List<Element> match =
          resource.getElements().stream()
              .filter(e -> e.getReceiver() == null || e.getReceiver() == process)
              .limit(request.getCount())
              .collect(Collectors.toList());
      if (match.size() < request.getCount()) {
        continue;
      }
      resource.getElements().removeAll(match);
      requests.remove();
      process.receiveElements(resource, match);
      unblock(process);
    }
  }

  private void unblock(Process process) {
    if (process.getState() == Process.State.BLOCKED) {
      moveProcessToState(process, Process.State.READY);
    } else if (process.getState() == Process.State.BLOCKED_STOPPED) {
      moveProcessToState(process, Process.State.READY_STOPPED);
    }
  }

  /** Puts the running process at the back of its queue and picks the next one. */
  public void schedule() {
    if (runningProcess != null) {
      moveProcessToState(runningProcess, Process.State.READY);
    }
    Process next = readyProcesses.peekProcess();
    if (next != null) {
      moveProcessToState(next, Process.State.RUNNING);
    }
  }

  /** Runs one step at a time until nothing is ready. The primitives do the scheduling. */
  public void run() {
    while (step() != null) {}
  }

  /** Runs one step of the running process and returns it, or null if nothing is ready. */
  public Process step() {
    if (runningProcess == null) {
      schedule();
    }
    Process process = runningProcess;
    if (process != null) {
      process.exec();
    }
    return process;
  }
}
