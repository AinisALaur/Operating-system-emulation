package org.example.Kernel.Process.Processes;

import java.util.List;
import org.example.Kernel.Kernel;
import org.example.Kernel.Process.*;
import org.example.Kernel.Process.Process;
import org.example.Kernel.Resource.Element;

public class VMHandlerManager extends Process {
  /** "createVM" element: create = false asks to delete the VMHandler that sent it. */
  public record Command(boolean create, List<String> parameters) {}

  private Element element;

  public VMHandlerManager(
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
    Kernel kernel = Kernel.getInstance();

    switch (getStep()) {
      case 1 -> {
        setStep(2);
        request("createVM");
      }
      case 2 -> {
        element = take("createVM");
        setStep(((Command) element.getData()).create() ? 3 : 4);
      }
      case 3 -> {
        List<String> parameters = ((Command) element.getData()).parameters();
        setStep(1);
        kernel.createProcess(
            "VMHandler",
            new CPUState(),
            Process.State.READY,
            Process.Priority.HIGH,
            this,
            (id, name, cpuState, state, priority, parent) ->
                new VMHandler(id, name, cpuState, state, priority, parent, parameters));
      }
      case 4 -> {
        setStep(1);
        kernel.deleteProcess(element.getSender()); // also deletes its VM and frees its memory
      }
      default -> throw new IllegalStateException("Incorrect process step: " + getStep());
    }
  }
}
