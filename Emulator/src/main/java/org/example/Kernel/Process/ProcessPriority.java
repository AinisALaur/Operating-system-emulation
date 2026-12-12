package org.example.Kernel.Process;

public class ProcessPriority {
  public enum Priority {
    LOW,
    MEDIUM,
    HIGH
  }

  private final Priority priority;

  public ProcessPriority(Priority priority) {
    if (!isPriorityValid(priority)) {
      throw new IllegalArgumentException("Invalid process priority: " + priority);
    }
    this.priority = priority;
  }

  public Priority getPriority() {
    return priority;
  }

  private boolean isPriorityValid(Priority priority) {
    return priority == Priority.LOW || priority == Priority.MEDIUM || priority == Priority.HIGH;
  }
}
