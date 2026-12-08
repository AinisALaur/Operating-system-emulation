package org.example.Kernel.Process;

import org.example.CPU;

public class CPUState {

  private char[] r0;
  private char[] r1;
  private char[] ip;
  private char[] sf;
  private char[] ptr;
  private char mode;
  private char pi;
  private char si;
  private char ti;

  public CPUState() {
    this.r0 = CPU.getInstance().getR0();
    this.r1 = CPU.getInstance().getR1();
    this.ip = CPU.getInstance().getIP();
    this.sf = CPU.getInstance().getSF();
    this.ptr = CPU.getInstance().getPTR();
    this.mode = CPU.getInstance().getMODE();
    this.pi = CPU.getInstance().getPI();
    this.si = CPU.getInstance().getSI();
    this.ti = CPU.getInstance().getTI();
  }

  // Only getters provided so far, should be enough (we will create new object each time), if no,
  // add them

  public char[] getR0() {
    return r0;
  }

  public char[] getR1() {
    return r1;
  }

  public char[] getIP() {
    return ip;
  }

  public char[] getSF() {
    return sf;
  }

  public char[] getPTR() {
    return ptr;
  }

  public char getMode() {
    return mode;
  }

  public char getPI() {
    return pi;
  }

  public char getSI() {
    return si;
  }

  public char getTI() {
    return ti;
  }
}
