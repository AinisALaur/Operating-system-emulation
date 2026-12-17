package org.example;

import java.util.Scanner;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

// Input device outside the model: a background thread types lines into a buffer, so the OS can
// check for input without stopping (pollLine) or wait for it when there is nothing else to do
public class Keyboard {
  private static Keyboard instance = null;

  private final BlockingQueue<String> lines = new LinkedBlockingQueue<>();

  public static Keyboard getInstance() {
    if (instance == null) {
      instance = new Keyboard();
    }
    return instance;
  }

  private Keyboard() {
    Thread reader =
        new Thread(
            () -> {
              Scanner scanner = new Scanner(System.in);
              while (scanner.hasNextLine()) {
                lines.add(scanner.nextLine());
              }
              lines.add("shutdown"); // input closed, nobody can type commands anymore
            });
    reader.setDaemon(true);
    reader.start();
  }

  public String waitForLine() {
    try {
      return lines.take();
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      return "shutdown";
    }
  }

  // returns null if nothing was typed
  public String pollLine() {
    return lines.poll();
  }
}
