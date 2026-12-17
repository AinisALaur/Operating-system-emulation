package org.example.Kernel.Process.Processes;

import org.example.InterruptHandler;
import org.example.Kernel.Process.*;
import org.example.Kernel.Process.Process;

public class Interrupt extends Process {
  public enum Type {
    PROGRAM,
    SUPERVISOR,
    TIMER
  }

  /**
   * "specificInterrupt" element. code is the PI or SI value; x, y, z and length are the operands of
   * Pxyz (x alone for GONx).
   */
  public record Info(Type type, char code, char x, char y, char z, char[] length) {}

  private Process vm;
  private Info info;
  private Process handler;

  public Interrupt(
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
        setStep(2);
        request("interrupt");
      }
      case 2 -> {
        vm = take("interrupt").getSender();
        info = identify(vm.getCpuState());
        setStep(3);
      }
      case 3 -> {
        handler = vm.getParent();
        setStep(4);
      }
      case 4 -> {
        setStep(1);
        release("specificInterrupt", info, handler);
      }
      default -> throw new IllegalStateException("Incorrect process step: " + getStep());
    }
  }

  private Info identify(CPUState registers) {
    Type type;
    char code;
    if (registers.getPI() != '0') {
      type = Type.PROGRAM;
      code = registers.getPI();
    } else if (registers.getSI() != '0') {
      type = Type.SUPERVISOR;
      code = registers.getSI();
    } else {
      type = Type.TIMER;
      code = registers.getTI();
    }
    InterruptHandler operands = InterruptHandler.getInstance();
    return new Info(type, code, operands.getX(), operands.getY(), operands.getZ(), operands.getB());
  }
}
