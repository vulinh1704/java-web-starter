package com.codegym.shop.server;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.NetworkInterface;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/** Xử lý lỗi hay gặp nhất khi chạy máy chủ: cổng đang bị dùng. */
final class Ports {

    // Không dùng 8005 vì đó là cổng mặc định của Tomcat cài rời.
    static final int SHUTDOWN_PORT = 18005;
    static final String SHUTDOWN_COMMAND = "SHUTDOWN-JAVA-WEB-STARTER";

    private static final boolean WINDOWS = System.getProperty("os.name").toLowerCase().contains("win");

    private Ports() {
    }

    /** Lần chạy trước còn mở thì yêu cầu nó tắt. Trả về true nếu đã tắt được một máy chủ cũ. */
    static boolean stopPreviousServer(int port) throws InterruptedException {
        if (isFree(SHUTDOWN_PORT)) {
            return false;
        }
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(InetAddress.getLoopbackAddress(), SHUTDOWN_PORT), 500);
            socket.getOutputStream().write(SHUTDOWN_COMMAND.getBytes(StandardCharsets.US_ASCII));
        } catch (IOException e) {
            return false;
        }
        for (int i = 0; i < 50; i++) {
            if (isFree(SHUTDOWN_PORT) && isFree(port)) {
                return true;
            }
            Thread.sleep(100);
        }
        return false;
    }

    static int firstFree(int start) {
        for (int port = start; port < start + 50; port++) {
            if (isFree(port)) {
                return port;
            }
        }
        throw new IllegalStateException("Các cổng từ " + start + " đến " + (start + 49) + " đều đang bị dùng.");
    }

    /**
     * Thử mở cổng ở địa chỉ chung, rồi ở từng địa chỉ của localhost. Riêng macOS và Linux còn thử kết nối vào cổng,
     * vì macOS vẫn cho mở một cổng đang có chương trình khác dùng.
     */
    static boolean isFree(int port) {
        try {
            new ServerSocket(port).close();
            for (InetAddress address : InetAddress.getAllByName("localhost")) {
                if (NetworkInterface.getByInetAddress(address) == null) {
                    continue;
                }
                new ServerSocket(port, 1, address).close();
                if (!WINDOWS && answers(address, port)) {
                    return false;
                }
            }
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    private static boolean answers(InetAddress address, int port) {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(address, port), 500);
            return true;
        } catch (IOException e) {
            return false;
        }
    }
}
