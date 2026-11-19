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

  public CPUState(CPU cpu) {
    this.r0 = cpu.getR0();
    this.r1 = cpu.getR1();
    this.ip = cpu.getIP();
    this.sf = cpu.getSF();
    this.ptr = cpu.getPTR();
    this.mode = cpu.getMODE();
    this.pi = cpu.getPI();
    this.si = cpu.getSI();
    this.ti = cpu.getTI();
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
