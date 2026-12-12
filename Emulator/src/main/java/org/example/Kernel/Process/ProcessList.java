package org.example.Kernel.Process;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

public class ProcessList {
  private static final Comparator<Process> PRIORITY_ORDER =
      Comparator.comparingInt((Process process) -> process.getPriority().getPriority().ordinal())
          .reversed();

  private final PriorityQueue<Process> processes = new PriorityQueue<>(PRIORITY_ORDER);

  public void addProcess(Process process) {
    processes.add(process);
  }

  public void removeProcess(Process process) {
    processes.remove(process);
  }

  public boolean containsProcess(Process process) {
    return processes.contains(process);
  }

  public Process peekProcess() {
    return processes.peek();
  }

  public Process pollProcess() {
    return processes.poll();
  }

  public List<Process> getProcesses() {
    ArrayList<Process> orderedProcesses = new ArrayList<>(processes);
    orderedProcesses.sort(PRIORITY_ORDER);
    return Collections.unmodifiableList(orderedProcesses);
  }

  public Process getProcess(int index) {
    List<Process> orderedProcesses = getProcesses();
    if (index < 0 || index >= orderedProcesses.size()) {
      throw new IndexOutOfBoundsException("Invalid process index");
    }
    return orderedProcesses.get(index);
  }

  public int getProcessCount() {
    return processes.size();
  }

  public void clearProcesses() {
    processes.clear();
  }
}
