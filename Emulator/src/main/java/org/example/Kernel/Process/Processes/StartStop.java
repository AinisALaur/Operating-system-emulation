package org.example.Kernel.Process.Processes;

import org.example.Kernel.Kernel;
import org.example.Kernel.Process.*;
import org.example.Kernel.Process.Process;

public class StartStop extends Process {
  public StartStop(int id) {
    super(
        id,
        "StartStop",
        new CPUState(),
        ProcessState.State.READY,
        ProcessPriority.Priority.HIGH,
        null);
  }

  @Override
  public void exec() {
    Kernel kernel = Kernel.getInstance();

    switch (getStep()) {
      case 1 -> {
        setStep(2);
        kernel.createResource(); // TODO: all system resources
      }
      case 2 -> {
        setStep(3);
        createSystemProcess(kernel, "Idle", ProcessPriority.Priority.LOW, Idle::new);
        createSystemProcess(kernel, "Interrupt", ProcessPriority.Priority.HIGH, Interrupt::new);
        createSystemProcess(kernel, "Print", ProcessPriority.Priority.HIGH, Print::new);
        createSystemProcess(kernel, "LoadUser", ProcessPriority.Priority.HIGH, LoadUser::new);
        createSystemProcess(kernel, "VMHandlerManager", ProcessPriority.Priority.HIGH, VMHandlerManager::new);
        createSystemProcess(kernel, "LoadSupervisor", ProcessPriority.Priority.HIGH, LoadSupervisor::new);
        createSystemProcess(kernel, "ReadFromInterface", ProcessPriority.Priority.HIGH, ReadFromInterface::new);
      }
      case 3 -> {
        setStep(4);
        kernel.blockOnResource(); // TODO: "shutdown"
      }
      case 4 -> {
        setStep(5);
        // kernel.deleteProcess(); // TODO: all processes except StartStop
      }
      case 5 -> {
        kernel.deleteResource(); // TODO: all resources
        // kernel.stop(); // ends the main loop
      }
      default -> throw new IllegalStateException("Incorrect process step: " + getStep());
    }
  }

  private void createSystemProcess(
      Kernel kernel, String name, ProcessPriority.Priority priority, ProcessFactory factory) {
    kernel.createProcess(name, new CPUState(), ProcessState.State.READY, priority, this, factory);
  }
}
