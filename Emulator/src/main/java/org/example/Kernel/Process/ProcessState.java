package org.example.Kernel.Process;

public class ProcessState {
  public enum State {
    RUNNING,
    READY,
    READY_STOPPED,
    BLOCKED,
    BLOCKED_STOPPED
  }

  private State state;

  public ProcessState(State state) {
    if (!isStateValid(state)) {
      throw new IllegalArgumentException("Invalid process state: " + state);
    }
    this.state = state;
  }

  public State getState() {
    return state;
  }

  public void setState(State state) {
    if (!isStateValid(state)) {
      throw new IllegalArgumentException("Invalid process state: " + state);
    }
    this.state = state;
  }

  private boolean isStateValid(State state) {
    return state == State.RUNNING
        || state == State.READY
        || state == State.READY_STOPPED
        || state == State.BLOCKED
        || state == State.BLOCKED_STOPPED;
  }
}
