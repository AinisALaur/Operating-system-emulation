package org.example.Kernel.Process;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** One FIFO queue per priority: highest priority first, oldest first within it. */
public class ProcessList {
  private final Map<Process.Priority, Deque<Process>> queues =
      new EnumMap<>(Process.Priority.class);

  public ProcessList() {
    for (Process.Priority priority : Process.Priority.values()) {
      queues.put(priority, new ArrayDeque<>());
    }
  }

  public void addProcess(Process process) {
    queues.get(process.getPriority()).addLast(process);
  }

  public void removeProcess(Process process) {
    queues.get(process.getPriority()).remove(process);
  }

  public boolean containsProcess(Process process) {
    return queues.get(process.getPriority()).contains(process);
  }

  /** Returns the next process without removing it, or null if the list is empty. */
  public Process peekProcess() {
    List<Process> ordered = getProcesses();
    return ordered.isEmpty() ? null : ordered.get(0);
  }

  /** Removes and returns the next process, or null if the list is empty. */
  public Process pollProcess() {
    Process next = peekProcess();
    if (next != null) {
      removeProcess(next);
    }
    return next;
  }

  /** Returns a read-only copy in scheduling order. */
  public List<Process> getProcesses() {
    List<Process> ordered = new ArrayList<>();
    Process.Priority[] priorities = Process.Priority.values();
    for (int i = priorities.length - 1; i >= 0; i--) {
      ordered.addAll(queues.get(priorities[i]));
    }
    return Collections.unmodifiableList(ordered);
  }

  public Process getProcess(int index) {
    return getProcesses().get(index);
  }

  public int getProcessCount() {
    return getProcesses().size();
  }

  public void clearProcesses() {
    queues.values().forEach(Deque::clear);
  }
}
