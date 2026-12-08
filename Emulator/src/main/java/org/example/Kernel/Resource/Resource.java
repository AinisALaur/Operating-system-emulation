package org.example.Kernel.Resource;

import org.example.Kernel.Process.Process;
import org.example.Kernel.Process.ProcessList;

public class Resource {
  private final int id;
  private final String name;

  private ElementList resourceElements;

  private final Process creator;
  private ProcessList waitingProcesses;

  // maybe add resource element count per each waiting process

  public Resource(
      int id,
      String name,
      ElementList resourceElements,
      Process creator,
      ProcessList waitingProcesses) {
    this.id = id;
    this.name = name;
    this.resourceElements = new ElementList();
    this.creator = creator;
    this.waitingProcesses = new ProcessList();
  }

  public int getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public ElementList getResourceElements() {
    return resourceElements;
  }

  public Process getCreator() {
    return creator;
  }

  public ProcessList getWaitingProcesses() {
    return waitingProcesses;
  }

  public void addWaitingProcess(Process process) {
    waitingProcesses.addProcess(process);
  }

  public void removeWaitingProcess(Process process) {
    waitingProcesses.removeProcess(process);
  }

  public void addResourceElement(Element element) {
    resourceElements.addResourceElement(element);
  }

  public void removeResourceElement(Element element) {
    resourceElements.removeResourceElement(element);
  }
}
