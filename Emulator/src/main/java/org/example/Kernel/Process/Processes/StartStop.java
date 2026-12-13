package org.example.Kernel.Process.Processes;

import java.util.List;
import org.example.Kernel.Kernel;
import org.example.Kernel.Process.*;
import org.example.Kernel.Process.Process;
import org.example.Kernel.Resource.*;

public class StartStop extends Process {
  private static final int SUPERVISOR_BLOCKS = 16;
  private static final int USER_BLOCKS = 51;

  private static final List<String> DYNAMIC_RESOURCES =
      List.of(
          "shutdown",
          "fileName",
          "createVM",
          "loadProgram",
          "programReady",
          "userInput",
          "programUserInput",
          "interrupt",
          "specificInterrupt",
          "message",
          "nonexistent");

  public StartStop(
      int id,
      String name,
      CPUState cpuState,
      Process.State state,
      Process.Priority priority,
      Process parent) {
    super(id, name, cpuState, state, priority, parent);
  }

  @Override
  public void exec() {
    Kernel kernel = Kernel.getInstance();

    switch (getStep()) {
      case 1 -> {
        setStep(2);
        createStaticResource(kernel, "SRAM", SUPERVISOR_BLOCKS);
        createStaticResource(kernel, "VRAM", USER_BLOCKS);
        createStaticResource(kernel, "ChannelDevice", 1);
        createStaticResource(kernel, "HDD", 1);
        for (String name : DYNAMIC_RESOURCES) {
          kernel.createResource(name, this);
        }
      }
      case 2 -> {
        setStep(3);
        createSystemProcess(kernel, "Idle", Process.Priority.LOW, Idle::new);
        createSystemProcess(kernel, "Interrupt", Process.Priority.HIGH, Interrupt::new);
        createSystemProcess(kernel, "Print", Process.Priority.HIGH, Print::new);
        createSystemProcess(kernel, "LoadUser", Process.Priority.HIGH, LoadUser::new);
        createSystemProcess(
            kernel, "VMHandlerManager", Process.Priority.HIGH, VMHandlerManager::new);
        createSystemProcess(kernel, "LoadSupervisor", Process.Priority.HIGH, LoadSupervisor::new);
        createSystemProcess(
            kernel, "ReadFromInterface", Process.Priority.HIGH, ReadFromInterface::new);
      }
      case 3 -> {
        setStep(4);
        kernel.requestResource(kernel.getResource("shutdown"), this, 1);
      }
      case 4 -> {
        setStep(5);
        // getProcesses() returns a copy, so deleting while looping is safe
        for (Process child : getChildren().getProcesses()) {
          kernel.deleteProcess(child);
        }
      }
      case 5 -> {
        for (Resource resource : List.copyOf(getCreatedResources().getResources())) {
          kernel.deleteResource(resource);
        }
        kernel.deleteProcess(this); // nothing is left to run, so Kernel.run() returns
      }
      default -> throw new IllegalStateException("Incorrect process step: " + getStep());
    }
  }

  private void createStaticResource(Kernel kernel, String name, int elementCount) {
    Resource resource = kernel.createResource(name, this, true);
    for (int i = 0; i < elementCount; i++) {
      // data is the block number (or just 0 for a single device)
      kernel.releaseResource(resource, new Element(i, this, null));
    }
  }

  private void createSystemProcess(
      Kernel kernel, String name, Process.Priority priority, ProcessFactory factory) {
    kernel.createProcess(name, new CPUState(), Process.State.READY, priority, this, factory);
  }
}
