package org.example.Kernel.Process.Processes;

import org.example.Kernel.Process.*;
import org.example.Kernel.Process.Process;

public class Print extends Process {
  private String message;

  public Print(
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
        request("message");
      }
      case 2 -> {
        message = (String) take("message").getData();
        setStep(3);
        request("ChannelDevice");
      }
      case 3 -> {
        // the channel device has no supervisor -> output transfer, so the message goes out directly
        System.out.println(message);
        setStep(4);
      }
      case 4 -> {
        setStep(1);
        releaseHeld("ChannelDevice");
      }
      default -> throw new IllegalStateException("Incorrect process step: " + getStep());
    }
  }
}
