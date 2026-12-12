package org.example.Kernel.Process;

import org.example.Kernel.Resource.ElementList;
import org.example.Kernel.Resource.ResourceList;

public abstract class Process {
  public enum Priority {
    LOW,
    MEDIUM,
    HIGH
  }

  public enum State {
    RUNNING,
    READY,
    READY_STOPPED,
    BLOCKED,
    BLOCKED_STOPPED
  }

  // big maybe if we need process list that this process is part of
  // use CPU.getinstance() to reach CPU
  private final int id;
  private final String name;

  private int step = 1;

  private CPUState cpuState;

  private State state;
  private final Priority priority;

  private Process parent;
  private final ProcessList children;

  private final ResourceList createdResources;
  private final ElementList ownedResourceElements;

  protected Process(
      int id, String name, CPUState cpuState, State state, Priority priority, Process parent) {
    if (state == null) {
      throw new IllegalArgumentException("Invalid process state: " + state);
    }
    if (priority == null) {
      throw new IllegalArgumentException("Invalid process priority: " + priority);
    }
    this.id = id;
    this.name = name;
    this.cpuState = cpuState;
    this.state = state;
    this.priority = priority;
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

  public State getState() {
    return state;
  }

  public Priority getPriority() {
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

  public void setState(State state) {
    if (state == null) {
      throw new IllegalArgumentException("Invalid process state: " + state);
    }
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
