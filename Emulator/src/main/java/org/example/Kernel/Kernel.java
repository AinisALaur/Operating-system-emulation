package org.example.Kernel;

import org.example.Kernel.Process.*;
import org.example.Kernel.Process.Process;
import org.example.Kernel.Resource.*;

public class Kernel {
  private static Kernel instance = null;

  private ResourceList resourceList;

  private Process runningProcess;

  private ProcessList readyProcesses;
  private ProcessList readyStoppedProcesses;
  private ProcessList blockedProcesses;
  private ProcessList blockedStoppedProcesses;

  public static Kernel getInstance() {
    if (instance == null) {
      return new Kernel();
    }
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
    runningProcess = process;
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
      int id,
      String name,
      CPUState cpuState,
      ProcessState.State state,
      ProcessPriority.Priority priority,
      Process parent,
      ProcessList children,
      ResourceList createdResources,
      ElementList ownedResourceElements) {
    int pid = IDGenerator.getInstance().getCurrentProcessId();
    Process newProcess =
        new Process(
            pid,
            name,
            cpuState,
            state,
            priority,
            parent,
            children,
            createdResources,
            ownedResourceElements);
    // may need to reconsider this part
    switch (state) {
      case READY:
        addReadyProcess(newProcess);
        break;
      case READY_STOPPED:
        addReadyStoppedProcess(newProcess);
        break;
      case BLOCKED:
        addBlockedProcess(newProcess);
        break;
      case BLOCKED_STOPPED:
        addBlockedStoppedProcess(newProcess);
        break;
    }
    schedule();
    return newProcess;
  }

  // TODO: implement other process primitives

  // TODO: implement other resource primitives

  public void schedule() {
    // TODO: implement process scheduling logic here
  }
  
  public void distribute() {
    // TODO: implement resource distribution logic here
  }
}
