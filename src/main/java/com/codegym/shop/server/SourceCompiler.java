package com.codegym.shop.server;

import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/** Biên dịch src/main/java khi chạy bằng run.bat hoặc run.sh. Trong IDE thì IDE làm việc này. */
class SourceCompiler {

    private final Path classes;
    private final FileWatcher sources;

    SourceCompiler(Path project) throws IOException {
        this.classes = project.resolve("out/classes");
        this.sources = new FileWatcher(project.resolve("src/main/java"), ".java");
    }

    FileWatcher sources() {
        return sources;
    }

    /** Biên dịch lần đầu. Code đang lỗi thì chờ người dùng sửa rồi thử lại. */
    Path compileUntilSuccess() throws IOException, InterruptedException {
        deleteClassesOlderThan(Long.MAX_VALUE);
        while (!compile()) {
            System.out.println("Code đang lỗi, xem dòng error ở trên. Sửa rồi lưu lại, máy chủ sẽ tự chạy tiếp.");
            sources.waitForChange();
        }
        return classes;
    }

    boolean compile() throws IOException {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) {
            throw new IllegalStateException("Máy đang dùng JRE. Hãy cài JDK: https://adoptium.net");
        }
        Files.createDirectories(classes);
        List<String> arguments = new ArrayList<>(List.of("-encoding", "UTF-8", "-g", "-parameters",
                "-cp", System.getProperty("java.class.path"), "-d", classes.toString()));
        for (Path file : sources.files()) {
            arguments.add(file.toString());
        }
        long startedAt = System.currentTimeMillis();
        boolean success = compiler.run(null, null, null, arguments.toArray(new String[0])) == 0;
        if (success) {
            // File .class không được ghi lại là của lớp đã đổi tên hoặc đã xóa.
            deleteClassesOlderThan(startedAt);
        }
        return success;
    }

    private void deleteClassesOlderThan(long time) throws IOException {
        if (!Files.exists(classes)) {
            return;
        }
        try (Stream<Path> files = Files.walk(classes)) {
            for (Path file : files.filter(Files::isRegularFile).toList()) {
                if (Files.getLastModifiedTime(file).toMillis() < time) {
                    Files.delete(file);
                }
            }
        }
    }
}
