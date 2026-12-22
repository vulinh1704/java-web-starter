package com.codegym.shop.server;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

/** Chờ tới khi có file được thêm, sửa hoặc xóa trong một thư mục. */
class FileWatcher {

    private static final int CHECK_EVERY_MS = 400;

    private final Path folder;
    private final String extension;
    private long lastSeen;

    FileWatcher(Path folder, String extension) throws IOException {
        this.folder = folder;
        this.extension = extension;
        this.lastSeen = fingerprint();
    }

    /** Khi thấy thay đổi thì đợi các file ghi xong hẳn (hai lần kiểm tra giống nhau) mới trả về. */
    void waitForChange() throws IOException, InterruptedException {
        long current;
        do {
            Thread.sleep(CHECK_EVERY_MS);
            current = fingerprint();
        } while (current == lastSeen);

        long previous;
        do {
            previous = current;
            Thread.sleep(CHECK_EVERY_MS);
            current = fingerprint();
        } while (current != previous);
        lastSeen = current;
    }

    List<Path> files() throws IOException {
        try (Stream<Path> files = Files.walk(folder)) {
            return files.filter(file -> file.toString().endsWith(extension)).sorted().toList();
        }
    }

    /** Một con số đại diện cho tên, thời điểm sửa và độ lớn của mọi file. */
    private long fingerprint() throws IOException {
        long result = 1;
        for (Path file : files()) {
            try {
                result = result * 31 + file.hashCode();
                result = result * 31 + Files.getLastModifiedTime(file).toMillis();
                result = result * 31 + Files.size(file);
            } catch (NoSuchFileException e) {
                result++;
            }
        }
        return result;
    }
}
