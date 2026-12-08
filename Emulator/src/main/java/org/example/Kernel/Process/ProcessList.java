package org.example.Kernel.Process;

import java.util.ArrayList;

public class ProcessList {
  private ArrayList<Process> processes;

  public ProcessList() {
    processes = new ArrayList<Process>();
  }

  public void addProcess(Process process) {
    processes.add(process);
  }

  public void removeProcess(Process process) {
    processes.remove(process);
  }

  public ArrayList<Process> getProcesses() {
    return processes;
  }

  public Process getProcess(int index) {
    if (index < 0 || index >= processes.size()) {
      throw new IndexOutOfBoundsException("Invalid process index");
    }
    return processes.get(index);
  }

  public int getProcessCount() {
    return processes.size();
  }
}
