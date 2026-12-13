package org.example.Kernel.Resource;

import java.util.ArrayList;
import java.util.List;
import org.example.Kernel.Process.Process;

public class Resource {
  public static class Request {
    private final Process process;
    private final int count;

    public Request(Process process, int count) {
      this.process = process;
      this.count = count;
    }

    public Process getProcess() {
      return process;
    }

    public int getCount() {
      return count;
    }
  }

  private final int id;
  private final String name;
  private final Process creator;
  // true: elements are returned when their holder is deleted (memory, devices)
  // false: elements are messages and are discarded
  private final boolean reusable;
  private final List<Element> elements = new ArrayList<>();
  private final List<Request> waiting = new ArrayList<>();

  public Resource(int id, String name, Process creator, boolean reusable) {
    this.reusable = reusable;
    this.id = id;
    this.name = name;
    this.creator = creator;
  }

  public int getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public Process getCreator() {
    return creator;
  }

  public boolean isReusable() {
    return reusable;
  }

  public List<Element> getElements() {
    return elements;
  }

  public List<Request> getWaiting() {
    return waiting;
  }

  public void addElement(Element element) {
    elements.add(element);
  }

  public void removeElement(Element element) {
    elements.remove(element);
  }

  public void addRequest(Request request) {
    waiting.add(request);
  }

  public void removeRequest(Request request) {
    waiting.remove(request);
  }
}
