package com.codegym.shop.server;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/** Chương trình đang giữ một cổng: mã tiến trình (PID) và tên. */
record PortOwner(long pid, String name) {

    private static final boolean WINDOWS = System.getProperty("os.name").toLowerCase().contains("win");

    /** Trả về rỗng nếu hệ điều hành không cho biết. */
    static Optional<PortOwner> of(int port) {
        try {
            List<String> pids = WINDOWS ? windowsPids(port) : run("lsof", "-nP", "-iTCP:" + port, "-sTCP:LISTEN", "-t");
            if (pids.isEmpty()) {
                return Optional.empty();
            }
            long pid = Long.parseLong(pids.get(0).trim());
            return Optional.of(new PortOwner(pid, nameOf(pid)));
        } catch (IOException | NumberFormatException e) {
            return Optional.empty();
        }
    }

    /** Lệnh tắt chương trình. Rỗng nếu đó là tiến trình của Windows, không nên tắt. */
    Optional<String> stopCommand() {
        if (WINDOWS) {
            return pid <= 4 ? Optional.empty() : Optional.of("taskkill /PID " + pid + " /F");
        }
        return Optional.of("kill " + pid);
    }

    /** Mỗi dòng của netstat: TCP, địa chỉ trên máy, địa chỉ bên kia, trạng thái, PID. */
    private static List<String> windowsPids(int port) throws IOException {
        return run("netstat", "-ano").stream()
                .map(line -> line.trim().split("\\s+"))
                .filter(column -> column.length == 5 && column[0].equals("TCP"))
                .filter(column -> column[1].endsWith(":" + port) && column[2].endsWith(":0"))
                .map(column -> column[4])
                .toList();
    }

    private static String nameOf(long pid) throws IOException {
        Optional<String> command = ProcessHandle.of(pid).flatMap(process -> process.info().command());
        if (command.isPresent()) {
            return Path.of(command.get()).getFileName().toString();
        }
        if (WINDOWS) {
            // Kết quả dạng: "tên.exe","1234",...
            for (String line : run("tasklist", "/FI", "PID eq " + pid, "/FO", "CSV", "/NH")) {
                if (line.startsWith("\"")) {
                    return line.substring(1, line.indexOf('"', 1));
                }
            }
        }
        return "chương trình khác";
    }

    private static List<String> run(String... command) throws IOException {
        Process process = new ProcessBuilder(command).redirectError(ProcessBuilder.Redirect.DISCARD).start();
        try (var output = process.inputReader(StandardCharsets.ISO_8859_1)) {
            List<String> lines = output.lines().toList();
            process.waitFor(3, TimeUnit.SECONDS);
            return lines;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return List.of();
        } finally {
            process.destroy();
        }
    }
}
