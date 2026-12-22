package com.codegym.shop.server;

import jakarta.servlet.ServletException;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.LifecycleState;
import org.apache.catalina.connector.Request;
import org.apache.catalina.connector.Response;
import org.apache.catalina.core.StandardContext;
import org.apache.catalina.valves.ValveBase;

import java.io.IOException;

/**
 * Bật và nạp lại ứng dụng, đồng thời đứng trước ứng dụng để nhận mọi request.
 *
 * <p>Request tới trong lúc đang nạp thì được giữ lại chờ. Ứng dụng không khởi động được
 * (ví dụ hai servlet trùng đường dẫn) thì trang web hiện nguyên nhân thay vì đứng im.
 */
class AppLoader extends ValveBase {

    private static final long MAX_WAIT_MS = 15_000;

    private final String contextPath;
    private StandardContext app;
    private boolean loading = true;
    private String problem;

    AppLoader(String contextPath) {
        super(true);
        this.contextPath = contextPath;
    }

    /** Bật ứng dụng lần đầu. */
    void load(StandardContext app) {
        this.app = app;
        load();
    }

    /** Tắt rồi bật lại ứng dụng với code mới. Trả về true nếu ứng dụng chạy được. */
    boolean load() {
        setStatus(true, null);
        String found = null;
        try {
            if (app.getState() != LifecycleState.NEW) {
                app.stop();
            }
            app.start();
            if (!app.getState().isAvailable()) {
                found = "Xem dòng lỗi trên cửa sổ đang chạy máy chủ.";
            }
        } catch (LifecycleException e) {
            found = rootCause(e);
        }
        setStatus(false, found);
        if (found != null) {
            System.out.println("Ứng dụng không khởi động được: " + found);
            System.out.println("Sửa rồi lưu lại, máy chủ sẽ tự chạy tiếp.");
        }
        return found == null;
    }

    @Override
    public void invoke(Request request, Response response) throws IOException, ServletException {
        String found = waitUntilLoaded();
        if (found != null) {
            response.sendError(503, "Ứng dụng không khởi động được: " + found);
        } else if (request.getRequestURI().equals("/")) {
            response.sendRedirect(contextPath + "/");
        } else if (request.getContext() == null && isForApp(request)) {
            // Request tới lúc ứng dụng đang tắt để nạp lại: báo trình duyệt gửi lại y nguyên (307).
            String query = request.getQueryString() == null ? "" : "?" + request.getQueryString();
            response.setStatus(307);
            response.setHeader("Location", request.getRequestURI() + query);
        } else {
            getNext().invoke(request, response);
        }
    }

    private boolean isForApp(Request request) {
        return request.getRequestURI().startsWith(contextPath + "/");
    }

    private synchronized void setStatus(boolean loading, String problem) {
        this.loading = loading;
        this.problem = problem;
        notifyAll();
    }

    private synchronized String waitUntilLoaded() {
        long deadline = System.currentTimeMillis() + MAX_WAIT_MS;
        try {
            while (loading && System.currentTimeMillis() < deadline) {
                wait(500);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return loading ? "Nạp code mới quá lâu, hãy tắt máy chủ rồi chạy lại." : problem;
    }

    private static String rootCause(Throwable error) {
        while (error.getCause() != null) {
            error = error.getCause();
        }
        return error.getMessage() != null ? error.getMessage() : error.toString();
    }
}
