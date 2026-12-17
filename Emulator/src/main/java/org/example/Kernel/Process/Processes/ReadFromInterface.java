package org.example.Kernel.Process.Processes;

import java.util.List;
import org.example.Config;
import org.example.Kernel.Kernel;
import org.example.Kernel.Process.*;
import org.example.Kernel.Process.Process;
import org.example.Kernel.Resource.Element;

public class ReadFromInterface extends Process {
  /** "userInput" element: command = true for system commands, false for program data. */
  public record Input(boolean command, String text) {}

  private static final String RUN_COMMAND = "run ";

  private Input input;

  public ReadFromInterface(
      int id,
      String name,
      CPUState cpuState,
      Process.State initialState,
      Process.Priority priority,
      Process parent) {
    super(id, name, cpuState, initialState, priority, parent);
  }

  /** The interface outside the model: turns a typed line into a "userInput" element. */
  public static void receive(Process sender, String line) {
    Kernel kernel = Kernel.getInstance();
    String text = line.trim();
    boolean programWaits = !kernel.getResource("programUserInput").getWaiting().isEmpty();
    // while a program waits for data everything typed is its input, only shutdown stays a command
    boolean command = !programWaits || text.equals("shutdown");
    kernel.releaseResource(
        kernel.getResource("userInput"), new Element(new Input(command, text), sender, null));
  }

  @Override
  public void exec() {
    switch (getStep()) {
      case 1 -> {
        setStep(2);
        request("userInput");
      }
      case 2 -> {
        input = (Input) take("userInput").getData();
        setStep(input.command() ? 3 : 9);
      }
      case 3 -> setStep(input.text().equals("shutdown") ? 4 : 6);
      case 4 -> {
        setStep(5);
        release("shutdown", null);
      }
      case 5 -> request("nonexistent"); // waits here until StartStop deletes it
      case 6 -> setStep(isRunCommand(input.text()) ? 8 : 7);
      case 7 -> {
        setStep(1);
        release("message", errorMessage(input.text()));
      }
      case 8 -> {
        setStep(1);
        release("fileName", new LoadSupervisor.FileRequest(fileName(input.text()), List.of()));
      }
      case 9 -> {
        setStep(1);
        release("programUserInput", input.text());
      }
      default -> throw new IllegalStateException("Incorrect process step: " + getStep());
    }
  }

  private static boolean isRunCommand(String text) {
    if (!text.startsWith(RUN_COMMAND)) {
      return false;
    }
    String fileName = fileName(text);
    return !fileName.isEmpty() && fileName.length() <= Config.ram_word_size;
  }

  private static String fileName(String text) {
    return text.substring(RUN_COMMAND.length()).trim();
  }

  private static String errorMessage(String text) {
    if (text.startsWith(RUN_COMMAND)) {
      return "File name must contain between 1 and " + Config.ram_word_size + " characters";
    }
    return "Unknown command: " + text + " (use: run <file>, shutdown)";
  }
}
