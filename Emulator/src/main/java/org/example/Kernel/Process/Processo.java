public class Processo {
  // big maybe if we need process list that this process is part of
  // use CPU.getinstance() to reach CPU

  private final int id;
  private final String name;

  private CPUState cpuState;

  private ProcessState state;
  private final ProcessPriority priority;

  private Processo parent;
  private ProcessList children;

  private ResourceList createdResources;
  private ResourceElementList ownedResourceElements;

  public Processo(
      int id,
      String name,
      CPUState cpuState,
      ProcessState state,
      ProcessPriority priority,
      Processo parent,
      ProcessList children,
      ResourceList createdResources,
      ResourceElementList ownedResourceElements) {
    this.id = id;
    this.name = name;
    this.cpuState = new CPUState();
    this.state = new ProcessState(state);
    this.priority = new ProcessPriority(priority);
    this.parent = null;
    this.children = new ProcessList();
    this.createdResources = new ResourceList();
    this.ownedResourceElements = new ResourceElementList();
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

  public Processo getParent() {
    return parent;
  }

  public ProcessList getChildren() {
    return children;
  }

  public ResourceList getCreatedResources() {
    return createdResources;
  }

  public ResourceElementList getOwnedResourceElements() {
    return ownedResourceElements;
  }

  public void setCPUState(CPUState cpuState) {
    this.cpuState = cpuState;
  }

  public void setState(ProcessState state) {
    this.state = state;
  }

  // TODO: add other setters if needed
  // TODO: implement

}
