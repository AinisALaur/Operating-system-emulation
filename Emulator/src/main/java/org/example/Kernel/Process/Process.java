package org.example.Kernel.Process;

import org.example.Kernel.Resource.ElementList;
import org.example.Kernel.Resource.ResourceList;

public abstract class Process {
  // big maybe if we need process list that this process is part of
  // use CPU.getinstance() to reach CPU
  private final int id;
  private final String name;

  private int step = 1;

  private CPUState cpuState;

  private ProcessState state;
  private final ProcessPriority priority;

  private Process parent;
  private final ProcessList children;

  private final ResourceList createdResources;
  private final ElementList ownedResourceElements;

  protected Process(
      int id,
      String name,
      CPUState cpuState,
      ProcessState.State state,
      ProcessPriority.Priority priority,
      Process parent) {
    this.id = id;
    this.name = name;
    this.cpuState = cpuState;
    this.state = new ProcessState(state);
    this.priority = new ProcessPriority(priority);
    this.parent = parent;
    this.children = new ProcessList();
    this.createdResources = new ResourceList();
    this.ownedResourceElements = new ElementList();
  }

  public int getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public CPUState getCpuState() {
    return cpuState;
  }

  public ProcessState getState() {
    return state;
  }

  public ProcessPriority getPriority() {
    return priority;
  }

  public Process getParent() {
    return parent;
  }

  public ProcessList getChildren() {
    return children;
  }

  public ResourceList getCreatedResources() {
    return createdResources;
  }

  public ElementList getOwnedResourceElements() {
    return ownedResourceElements;
  }

  public void setCPUState(CPUState cpuState) {
    this.cpuState = cpuState;
  }

  public void setState(ProcessState state) {
    this.state = state;
  }

  public void setStep(int step) {
    this.step = step;
  }

  public int getStep() {
    return step;
  }

  public abstract void exec();
}
