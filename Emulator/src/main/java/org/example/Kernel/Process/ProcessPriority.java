package org.example.Kernel.Process;

public class ProcessPriority {
  enum Priority {
    LOW,
    MEDIUM,
    HIGH,
    SYSTEM
  }

  private Priority priority;

  public ProcessPriority(Priority priority) {
    if (!isPriorityValid(priority)) {
      throw new IllegalArgumentException("Invalid process priority: " + priority);
    }
    this.priority = priority;
  }

  public Priority getPriority() {
    return priority;
  }

  public void setPriority(Priority priority) {
    if (!isPriorityValid(priority)) {
      throw new IllegalArgumentException("Invalid process priority: " + priority);
    }
    this.priority = priority;
  }

  private boolean isPriorityValid(Priority priority) {
    return priority == Priority.LOW
        || priority == Priority.MEDIUM
        || priority == Priority.HIGH
        || priority == Priority.SYSTEM;
  }
}
