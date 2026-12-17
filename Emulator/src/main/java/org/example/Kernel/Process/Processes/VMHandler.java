package org.example.Kernel.Process.Processes;

import java.util.ArrayList;
import java.util.List;
import org.example.CPU;
import org.example.ChannelDevice;
import org.example.Config;
import org.example.Kernel.Kernel;
import org.example.Kernel.Process.*;
import org.example.Kernel.Process.Process;
import org.example.Mapper;
import org.example.RAM;

public class VMHandler extends Process {
  private static final int BLOCK_BYTES = Config.block_size * Config.ram_word_size;

  private final List<String> parameters;
  private Process vm;
  private Interrupt.Info interrupt;

  public VMHandler(
      int id,
      String name,
      CPUState cpuState,
      Process.State initialState,
      Process.Priority priority,
      Process parent,
      List<String> parameters) {
    super(id, name, cpuState, initialState, priority, parent);
    this.parameters = parameters;
  }

  @Override
  public void exec() {
    Kernel kernel = Kernel.getInstance();

    switch (getStep()) {
      case 1 -> {
        setStep(2);
        release("loadProgram", parameters);
      }
      case 2 -> {
        setStep(3);
        request("programReady");
      }
      case 3 -> {
        LoadUser.Program program = (LoadUser.Program) take("programReady").getData();
        // keeping the blocks means the kernel gives them back to VRAM when this process is deleted
        receiveElements(kernel.getResource("VRAM"), program.blocks());
        CPUState vmRegisters = initialRegisters(program.pageTable());
        setStep(4);
        vm =
            kernel.createProcess(
                "VM", vmRegisters, Process.State.READY, Process.Priority.MEDIUM, this, VM::new);
      }
      case 4 -> {
        setStep(5);
        request("specificInterrupt");
      }
      case 5 -> {
        interrupt = (Interrupt.Info) take("specificInterrupt").getData();
        setStep(6);
        kernel.stopProcess(vm);
      }
      case 6 -> setStep(interrupt.type() == Interrupt.Type.PROGRAM ? 7 : 9);
      case 7 -> {
        setStep(8);
        release("message", programInterruptMessage(interrupt.code()));
      }
      case 8 -> {
        setStep(4);
        release("createVM", new VMHandlerManager.Command(false, List.of()));
      }
      case 9 -> setStep(interrupt.type() == Interrupt.Type.TIMER ? 10 : 12);
      case 10 -> {
        withVmRegisters(() -> CPU.getInstance().setTI('F'));
        setStep(11);
      }
      case 11 -> activateVm();
      case 12 -> setStep(interrupt.type() == Interrupt.Type.SUPERVISOR ? 15 : 13);
      case 13 -> {
        setStep(14);
        release("shutdown", null);
      }
      case 14 -> request("nonexistent"); // waits here until StartStop deletes it
      case 15 -> setStep(interrupt.code() == '1' ? 16 : 18); // GETD
      case 16 -> {
        setStep(17);
        release("message", "Process (pid = " + vm.getId() + ") is waiting for a number");
        request("programUserInput");
      }
      case 17 -> readNumber();
      case 18 -> setStep(interrupt.code() == '2' ? 19 : 22); // Pxyz
      case 19 -> {
        setStep(20);
        request("ChannelDevice");
      }
      case 20 -> {
        withVmRegisters(this::output);
        setStep(21);
      }
      case 21 -> {
        setStep(27);
        releaseHeld("ChannelDevice");
      }
      case 22 -> setStep(interrupt.code() == '3' ? 23 : 24); // HALT
      case 23 -> {
        setStep(4);
        release("createVM", new VMHandlerManager.Command(false, List.of()));
      }
      case 24 -> setStep(interrupt.code() == '4' ? 25 : 26); // GONx
      case 25 -> startOtherProgram();
      case 26 -> {
        setStep(4);
        release("shutdown", null);
      }
      case 27 -> activateVm();
      default -> throw new IllegalStateException("Incorrect process step: " + getStep());
    }
  }

  private void readNumber() {
    String input = (String) take("programUserInput").getData();
    String number;
    try {
      number = Mapper.toHex(Integer.parseInt(input)); // range checked like ChannelDevice does
    } catch (IllegalArgumentException e) {
      setStep(16);
      release(
          "message",
          "Enter a number between "
              + Config.min_number_in_register
              + " and "
              + Config.max_number_in_register);
      return;
    }
    withVmRegisters(
        () -> {
          CPU.getInstance().setR1(number.toCharArray());
          CPU.getInstance().setSI('0');
        });
    activateVm();
  }

  // Same transfer as InterruptHandler does for SI = 2
  private void output() {
    ChannelDevice channelDevice = ChannelDevice.getInstance();
    int word = Mapper.toInt(String.valueOf(interrupt.y()));
    int byteOffset = Mapper.toInt(String.valueOf(interrupt.z()));
    int length = Mapper.toInt(new String(interrupt.length()));
    channelDevice.setST('1');
    channelDevice.setDT('3');
    channelDevice.setSB(interrupt.x());
    channelDevice.setFF(
        String.format("%02X", word * Config.ram_word_size + byteOffset).toCharArray());
    channelDevice.setBL(String.format("%02X", length).toCharArray());
    channelDevice.xchg();
    CPU.getInstance().setSI('0');
  }

  // GONx: the file name is in R1, block x is copied into the new program's parameter block
  private void startOtherProgram() {
    List<String> blockX = new ArrayList<>();
    String[] fileName = new String[1];
    withVmRegisters(
        () -> {
          RAM ram = RAM.getInstance();
          int start = Mapper.toInt(String.valueOf(interrupt.x())) * BLOCK_BYTES;
          for (int i = 0; i < Config.block_size; ++i) {
            blockX.add(ram.readWordAt(ram.getPointerFromPTR(start + i * Config.ram_word_size)));
          }
          fileName[0] = new String(CPU.getInstance().getR1()).trim();
          CPU.getInstance().setSI('0');
        });
    setStep(27);
    release("fileName", new LoadSupervisor.FileRequest(fileName[0], blockX));
  }

  private void activateVm() {
    setStep(4);
    vm.setStep(1);
    Kernel.getInstance().activateProcess(vm);
  }

  private CPUState initialRegisters(int pageTable) {
    CPU cpu = CPU.getInstance();
    CPUState own = new CPUState();
    cpu.clearRegisters();
    cpu.setPTR(String.format("%02X", pageTable).toCharArray());
    cpu.setIP(
        String.format("%02X", Config.code_segment_start / Config.ram_word_size).toCharArray());
    CPUState vmRegisters = new CPUState();
    own.load();
    return vmRegisters;
  }

  // The CPU holds this process' registers, so the stopped VM's are swapped in for the action.
  // Must run before any primitive in the step: after one, the CPU may belong to another process.
  private void withVmRegisters(Runnable action) {
    CPUState own = new CPUState();
    vm.getCpuState().load();
    action.run();
    vm.setCpuState(new CPUState());
    own.load();
  }

  private static String programInterruptMessage(char pi) {
    return switch (pi) {
      case '1' -> "Program interrupt: Invalid address";
      case '2' -> "Program interrupt: Invalid OP code";
      case '3' -> "Program interrupt: Invalid number";
      default -> "Program interrupt: Unknown (" + pi + ")";
    };
  }
}
