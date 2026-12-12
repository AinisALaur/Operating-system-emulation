package org.example.Kernel;

import java.util.Objects;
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

  public void addResource(Resource resource) {
    resourceList.addResource(resource);
  }

  public void removeResource(Resource resource) {
    resourceList.removeResource(resource);
  }

  public void setRunningProcess(Process process) {
    if (process == runningProcess) {
      return;
    }

    if (process != null) {
      requireRegistered(process);
      if (process.getState().getState() != ProcessState.State.READY) {
        throw new IllegalStateException("Only a ready process can be scheduled");
      }
    }

    if (runningProcess != null) {
      moveProcessToState(runningProcess, ProcessState.State.READY);
    }
    if (process != null) {
      moveProcessToState(process, ProcessState.State.RUNNING);
    }
  }

  public void addReadyProcess(Process process) {
    readyProcesses.addProcess(process);
  }

  public void removeReadyProcess(Process process) {
    readyProcesses.removeProcess(process);
  }

  public void addReadyStoppedProcess(Process process) {
    readyStoppedProcesses.addProcess(process);
  }

  public void removeReadyStoppedProcess(Process process) {
    readyStoppedProcesses.removeProcess(process);
  }

  public void addBlockedProcess(Process process) {
    blockedProcesses.addProcess(process);
  }

  public void removeBlockedProcess(Process process) {
    blockedProcesses.removeProcess(process);
  }

  public void addBlockedStoppedProcess(Process process) {
    blockedStoppedProcesses.addProcess(process);
  }

  public void removeBlockedStoppedProcess(Process process) {
    blockedStoppedProcesses.removeProcess(process);
  }

  public Process createProcess(
      String name,
      CPUState cpuState,
      ProcessState.State state,
      ProcessPriority.Priority priority,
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
    if (state == ProcessState.State.RUNNING) {
      throw new IllegalArgumentException("A new process must start in a non-running state");
    }

    int pid = IDGenerator.getInstance().getCurrentProcessId();
    Process newProcess =
        Objects.requireNonNull(
            factory.create(pid, name, cpuState, state, priority, parent), "created process");
    if (newProcess.getId() != pid
        || !Objects.equals(newProcess.getName(), name)
        || newProcess.getCpuState() != cpuState
        || newProcess.getState().getState() != state
        || newProcess.getPriority().getPriority() != priority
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
    ProcessState.State stoppedState;
    switch (process.getState().getState()) {
      case RUNNING:
      case READY:
        stoppedState = ProcessState.State.READY_STOPPED;
        break;
      case BLOCKED:
        stoppedState = ProcessState.State.BLOCKED_STOPPED;
        break;
      default:
        throw new IllegalStateException("Process cannot be stopped from its current state");
    }
    moveProcessToState(process, stoppedState);
    schedule();
  }

  public void activateProcess(Process process) {
    requireRegistered(process);
    ProcessState.State activeState;
    switch (process.getState().getState()) {
      case READY_STOPPED:
        activeState = ProcessState.State.READY;
        break;
      case BLOCKED_STOPPED:
        activeState = ProcessState.State.BLOCKED;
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

    removeProcessFromState(process, process.getState().getState());

    if (process.getParent() != null) {
      process.getParent().getChildren().removeProcess(process);
    }
  }

  private void moveProcessToState(Process process, ProcessState.State nextState) {
    ProcessState.State currentState = process.getState().getState();
    if (currentState == nextState) {
      return;
    }
    removeProcessFromState(process, currentState);
    process.setState(new ProcessState(nextState));
    addProcessToState(process, nextState);
  }

  private void removeProcessFromState(Process process, ProcessState.State state) {
    boolean removed;
    switch (state) {
      case RUNNING:
        removed = runningProcess == process;
        if (removed) {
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

  private void addProcessToState(Process process, ProcessState.State state) {
    switch (state) {
      case RUNNING:
        if (runningProcess != null) {
          throw new IllegalStateException("A process is already running");
        }
        runningProcess = process;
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
    ProcessState.State state = process.getState().getState();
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

  public void createResource() {}

  public void deleteResource() {}

  public void blockOnResource() {}

  public void releaseResource() {}

  // TODO: implement other resource primitives

  public void schedule() {
    // TODO: implement process scheduling logic here
  }

  public void distribute() {
    // TODO: implement resource distribution logic here
  }
}
