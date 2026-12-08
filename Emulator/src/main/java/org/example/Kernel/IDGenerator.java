package org.example.Kernel;

public class IDGenerator {
  private static final IDGenerator instance = null;

  // may change int to long for more unique ids, this requires changing the id type in other classes
  // as well (Process, Resource, ...)
  private int currentProcessId;
  private int currentResourceId;

  public static IDGenerator getInstance() {
    if (instance == null) {
      return new IDGenerator();
    }
    return instance;
  }

  public IDGenerator() {
    this.currentProcessId = 0;
    this.currentResourceId = 0;
  }

  public int getCurrentProcessId() {
    int returnId = currentProcessId;
    ++currentProcessId;
    return returnId;
  }

  public int getCurrentResourceId() {
    int returnId = currentResourceId;
    ++currentResourceId;
    return returnId;
  }
}
