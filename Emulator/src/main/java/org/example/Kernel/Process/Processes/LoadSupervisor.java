package org.example.Kernel.Process.Processes;

import java.io.File;
import java.util.List;
import org.example.ChannelDevice;
import org.example.Config;
import org.example.Kernel.Process.*;
import org.example.Kernel.Process.Process;
import org.example.RAM;
import org.example.RM;

public class LoadSupervisor extends Process {
  /** "fileName" element: parameters are the words for the new program's parameter block. */
  public record FileRequest(String fileName, List<String> parameters) {}

  private static final int SUPERVISOR_START =
      Config.supervisor_first_block * Config.block_size * Config.ram_word_size;
  private static final int SUPERVISOR_END = Config.ram_size * Config.ram_word_size;

  private FileRequest fileRequest;
  private String error; // why the loaded program is not valid, null if it is

  public LoadSupervisor(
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
        request("fileName");
      }
      case 2 -> {
        fileRequest = (FileRequest) take("fileName").getData();
        setStep(3);
        request("HDD");
      }
      case 3 ->
          setStep(
              ChannelDevice.containsFile(new File(RM.geHDD()), fileRequest.fileName()) ? 5 : 4);
      case 4 -> {
        setStep(1);
        releaseHeld("HDD");
        release("message", "File not found: " + fileRequest.fileName());
      }
      // SRAM before ChannelDevice, the same order LoadUser uses. The other way round, one holds
      // the channel device waiting for SRAM while the other holds SRAM waiting for the device
      case 5 -> {
        setStep(6);
        request("SRAM", Config.supervisor_block_amount);
      }
      case 6 -> {
        setStep(7);
        request("ChannelDevice");
      }
      case 7 -> {
        // the channel device rejects a badly formatted file while copying it
        error = null;
        try {
          RM.getInstance().loadToSupervisor(fileRequest.fileName());
        } catch (RuntimeException e) {
          error = e.getMessage();
        }
        setStep(8);
      }
      case 8 -> {
        if (error == null) {
          error = checkLoadedProgram();
        }
        if (error != null) {
          clearSupervisorMemory();
        }
        setStep(9);
      }
      case 9 -> setStep(error == null ? 10 : 11);
      case 10 -> {
        setStep(1);
        releaseHeld("SRAM");
        releaseHeld("ChannelDevice");
        releaseHeld("HDD");
        release("createVM", new VMHandlerManager.Command(true, fileRequest.parameters()));
      }
      case 11 -> {
        setStep(1);
        releaseHeld("SRAM");
        releaseHeld("ChannelDevice");
        releaseHeld("HDD");
        release("message", error);
      }
      default -> throw new IllegalStateException("Incorrect process step: " + getStep());
    }
  }

  // Words are already 4 characters (checked by the channel device), only addresses are left
  private String checkLoadedProgram() {
    RAM ram = RAM.getInstance();
    for (int pointer = SUPERVISOR_START;
        pointer < SUPERVISOR_END;
        pointer += Config.ram_word_size) {
      String word = ram.readWordAt(pointer);
      if (word.isBlank()) {
        return null;
      }
      boolean isAddress = word.charAt(0) == '$' && word.charAt(3) == '$';
      if (isAddress
          && (Character.digit(word.charAt(1), 16) < 0 || Character.digit(word.charAt(2), 16) < 0)) {
        return "Invalid address '" + word + "' in " + fileRequest.fileName();
      }
    }
    return null;
  }

  private void clearSupervisorMemory() {
    for (int pointer = SUPERVISOR_START;
        pointer < SUPERVISOR_END;
        pointer += Config.ram_word_size) {
      RAM.getInstance().clearWordAt(pointer);
    }
  }
}
