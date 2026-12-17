package org.example;

import org.example.Kernel.Kernel;
import org.example.Kernel.Process.CPUState;
import org.example.Kernel.Process.Process;
import org.example.Kernel.Process.Processes.Idle;
import org.example.Kernel.Process.Processes.ReadFromInterface;
import org.example.Kernel.Process.Processes.StartStop;

public class Main {
  public static void main(String[] args) {
    Keyboard keyboard = Keyboard.getInstance();
    System.out.print("Step mode? (y/n): ");
    boolean stepMode = keyboard.waitForLine().trim().equalsIgnoreCase("y");
    System.out.println("Commands: run <file>, shutdown");

    Kernel kernel = Kernel.getInstance();
    kernel.createProcess(
        "StartStop",
        new CPUState(),
        Process.State.READY,
        Process.Priority.HIGH,
        null,
        StartStop::new);

    // The user interface is outside the model: typed lines are handed to the OS between steps
    while (true) {
      Process running = kernel.getRunningProcess();
      if (!stepMode) {
        String line;
        if (running instanceof Idle) {
          // only Idle is ready, so nothing can happen until the user types something
          System.out.print("> ");
          line = keyboard.waitForLine();
        } else {
          line = keyboard.pollLine();
        }
        if (line != null && !line.isBlank()) {
          ReadFromInterface.receive(null, line);
          running = kernel.getRunningProcess();
        }
      }

      int step = running != null ? running.getStep() : 0;
      Process process = kernel.step();
      if (process == null) {
        break;
      }

      if (stepMode) {
        System.out.print(
            "[" + process.getName() + " #" + process.getId() + "] step " + step + " ");
        String line = keyboard.waitForLine().trim();
        if (!line.isEmpty()) {
          ReadFromInterface.receive(null, line);
        }
      }
    }
  }
}
