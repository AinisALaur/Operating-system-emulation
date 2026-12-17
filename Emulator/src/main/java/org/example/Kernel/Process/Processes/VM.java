package org.example.Kernel.Process.Processes;

import org.example.CPU;
import org.example.Kernel.Process.*;
import org.example.Kernel.Process.Process;

public class VM extends Process {
  // the interpreter works on whatever is in the CPU, and the kernel loads this process' registers
  private final org.example.VM machine = new org.example.VM();

  public VM(
      int id,
      String name,
      CPUState cpuState,
      Process.State initialState,
      Process.Priority priority,
      Process parent) {
    super(id, name, cpuState, initialState, priority, parent);
  }

  @Override
  public void exec() {
    switch (getStep()) {
      case 1 -> {
        CPU.getInstance().setMODE('0');
        setStep(2);
      }
      case 2 -> {
        machine.exec();
        setStep(3);
      }
      case 3 -> setStep(machine.test() ? 4 : 2);
      case 4 -> {
        CPU.getInstance().setMODE('1');
        setStep(5);
      }
      case 5 -> {
        setCpuState(new CPUState());
        setStep(6);
      }
      case 6 -> {
        // the HIGH priority Interrupt and VMHandler run next and stop this VM before it gets
        // the CPU again; VMHandler also sets the step when it activates it
        setStep(1);
        release("interrupt", null);
      }
      default -> throw new IllegalStateException("Incorrect process step: " + getStep());
    }
  }
}
