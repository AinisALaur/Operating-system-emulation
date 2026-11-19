package org.example.Kernel;

public class ResourceElement {
  private final Resource resource;
  private Process receiver;
  private Process sender;
  private boolean returnList;

  public ResourceElement(Resource resource, Process receiver, Process sender, boolean returnList) {
    this.resource = resource;
    this.receiver = receiver;
    this.sender = sender;
    this.returnList = returnList;
  }

  public Resource getResource() {
    return resource;
  }

  public Process getReceiver() {
    return receiver;
  }

  public Process getSender() {
    return sender;
  }

  public boolean isReturnList() {
    return returnList;
  }

  public void setReceiver(Process receiver) {
    this.receiver = receiver;
  }

  public void setSender(Process sender) {
    this.sender = sender;
  }

  public void setReturnList(boolean returnList) {
    this.returnList = returnList;
  }
}
