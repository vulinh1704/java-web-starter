package com.codegym.shop.server;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/** Giúp cửa sổ dòng lệnh trên Windows in đúng tiếng Việt. */
final class Console {

    private Console() {
    }

    static void useUtf8() throws InterruptedException {
        boolean windows = System.getProperty("os.name").toLowerCase().contains("win");
        if (windows && System.console() != null) {
            try {
                new ProcessBuilder("cmd", "/c", "chcp 65001 > nul").inheritIO().start().waitFor();
            } catch (IOException e) {
                return;
            }
        }
        System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(new FileOutputStream(FileDescriptor.err), true, StandardCharsets.UTF_8));
    }
}
