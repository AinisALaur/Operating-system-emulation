package org.example.Kernel.Process;

@FunctionalInterface
public interface ProcessFactory {
  Process create(
      int id,
      String name,
      CPUState cpuState,
      ProcessState.State initialState,
      ProcessPriority.Priority priority,
      Process parent);
}
