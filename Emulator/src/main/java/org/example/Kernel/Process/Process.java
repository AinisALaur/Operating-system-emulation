package org.example.Kernel.Process;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.example.Kernel.Resource.Element;
import org.example.Kernel.Resource.Resource;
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

  // use CPU.getInstance() to reach CPU
  private final int id;
  private final String name;

  private int step = 1;

  private CPUState cpuState;

  private State state;
  private final Priority priority;

  private final Process parent;
  private final ProcessList children = new ProcessList();

  private final ResourceList createdResources = new ResourceList();
  private final Map<Resource, List<Element>> ownedElements = new HashMap<>();

  protected Process(
      int id, String name, CPUState cpuState, State state, Priority priority, Process parent) {
    if (state == null) {
      throw new IllegalArgumentException("Process state cannot be null");
    }
    if (priority == null) {
      throw new IllegalArgumentException("Process priority cannot be null");
    }
    this.id = id;
    this.name = name;
    this.cpuState = cpuState;
    this.state = state;
    this.priority = priority;
    this.parent = parent;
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

  public void setCpuState(CPUState cpuState) {
    this.cpuState = cpuState;
  }

  public State getState() {
    return state;
  }

  public void setState(State state) {
    if (state == null) {
      throw new IllegalArgumentException("Process state cannot be null");
    }
    this.state = state;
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

  public int getStep() {
    return step;
  }

  public void setStep(int step) {
    this.step = step;
  }

  // called by the kernel when a request is satisfied
  public void receiveElements(Resource resource, List<Element> elements) {
    ownedElements.computeIfAbsent(resource, r -> new ArrayList<>()).addAll(elements);
  }

  // looks at what is held without giving it up
  public List<Element> getElements(Resource resource) {
    return List.copyOf(ownedElements.getOrDefault(resource, List.of()));
  }

  public List<Resource> getHeldResources() {
    return List.copyOf(ownedElements.keySet());
  }

  // removes and returns everything held from this resource
  public List<Element> takeElements(Resource resource) {
    List<Element> taken = ownedElements.remove(resource);
    return taken != null ? taken : new ArrayList<>();
  }

  public abstract void exec();
}
