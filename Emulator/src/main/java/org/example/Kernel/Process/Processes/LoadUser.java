package org.example.Kernel.Process.Processes;

import java.util.List;
import org.example.CPU;
import org.example.ChannelDevice;
import org.example.Config;
import org.example.Kernel.Kernel;
import org.example.Kernel.Process.*;
import org.example.Kernel.Process.Process;
import org.example.Kernel.Resource.Element;
import org.example.Mapper;
import org.example.RAM;

public class LoadUser extends Process {
  /** "programReady" element: blocks are the VRAM elements the VM now uses, page table is last. */
  public record Program(int pageTable, List<Element> blocks) {}

  private static final int BLOCK_BYTES = Config.block_size * Config.ram_word_size;

  private Process handler;
  private List<String> parameters;
  private List<Element> blocks;

  public LoadUser(
      int id,
      String name,
      CPUState cpuState,
      Process.State initialState,
      Process.Priority priority,
      Process parent) {
    super(id, name, cpuState, initialState, priority, parent);
  }

  @SuppressWarnings("unchecked")
  @Override
  public void exec() {
    switch (getStep()) {
      case 1 -> {
        setStep(2);
        request("loadProgram");
      }
      case 2 -> {
        Element element = take("loadProgram");
        handler = element.getSender();
        parameters = (List<String>) element.getData();
        setStep(3);
        request("SRAM", Config.supervisor_block_amount);
      }
      case 3 -> {
        setStep(4);
        request("VRAM", Config.vm_block_amount + 1);
      }
      case 4 -> {
        blocks = getElements(Kernel.getInstance().getResource("VRAM"));
        fillPageTable();
        setStep(5);
      }
      case 5 -> {
        // the blocks are not put back into VRAM: they go to the VMHandler with the program,
        // so they are returned when it is deleted
        takeAll("VRAM");
        setStep(6);
      }
      case 6 -> {
        setStep(7);
        request("ChannelDevice");
      }
      case 7 -> {
        loadProgram();
        setStep(8);
      }
      case 8 -> {
        setStep(1);
        releaseHeld("ChannelDevice");
        releaseHeld("SRAM");
        release("programReady", new Program(pageTable(), blocks), handler);
      }
      default -> throw new IllegalStateException("Incorrect process step: " + getStep());
    }
  }

  private int pageTable() {
    return (int) blocks.get(blocks.size() - 1).getData();
  }

  private void fillPageTable() {
    RAM ram = RAM.getInstance();
    for (int i = 0; i < Config.vm_block_amount; ++i) {
      int block = (int) blocks.get(i).getData();
      ram.writeWordAt(pageTable() * BLOCK_BYTES + i * Config.ram_word_size, Mapper.toHex(block));
      for (int word = 0; word < Config.block_size; ++word) {
        ram.clearWordAt(block * BLOCK_BYTES + word * Config.ram_word_size); // left by an old VM
      }
    }
  }

  // Same transfer as RM.loadUserData, but with the blocks from VRAM
  private void loadProgram() {
    CPU.getInstance().setPTR(String.format("%02X", pageTable()).toCharArray());

    ChannelDevice channelDevice = ChannelDevice.getInstance();
    channelDevice.setST('2');
    channelDevice.setDT('1');
    channelDevice.setSB(String.format("%02X", Config.supervisor_first_block).toCharArray());
    channelDevice.setDB(String.format("%02X", Config.code_segment_block).toCharArray());
    channelDevice.xchg();

    RAM ram = RAM.getInstance();
    for (int i = 0; i < parameters.size(); ++i) {
      int pointer = Config.parameter_block * BLOCK_BYTES + i * Config.ram_word_size;
      ram.writeWordAt(ram.getPointerFromPTR(pointer), parameters.get(i));
    }
  }
}
