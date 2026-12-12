package org.example.Kernel.Resource;

import org.example.Kernel.Process.Process;

public class Element {
  private final Object data;
  private final Process sender;
  private final Process receiver; // null means any process may take it

  public Element(Object data, Process sender, Process receiver) {
    this.data = data;
    this.sender = sender;
    this.receiver = receiver;
  }

  public Object getData() {
    return data;
  }

  public Process getSender() {
    return sender;
  }

  public Process getReceiver() {
    return receiver;
  }
}
