package org.example.Kernel.Process;

@FunctionalInterface
public interface ProcessFactory {
  Process create(
      int id,
      String name,
      CPUState cpuState,
      Process.State initialState,
      Process.Priority priority,
      Process parent);
}
