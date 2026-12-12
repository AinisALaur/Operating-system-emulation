package org.example.Kernel.Process.Processes;

import org.example.Kernel.Process.*;
import org.example.Kernel.Process.Process;

public class ReadFromInterface extends Process {
  public ReadFromInterface(
      int id,
      String name,
      CPUState cpuState,
      ProcessState.State initialState,
      ProcessPriority.Priority priority,
      Process parent) {
    super(id, name, cpuState, initialState, priority, parent);
  }

  @Override
  public void exec() {
    switch (getStep()) {
      case 1 -> setStep(1);
      default -> throw new IllegalStateException("Incorrect process step: " + getStep());
    }
  }
}
