package server;

import jakarta.servlet.ServletException;
import org.apache.catalina.connector.Request;
import org.apache.catalina.connector.Response;
import org.apache.catalina.valves.ValveBase;

import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/** In mỗi request ra màn hình, ví dụ: 10:52:01  200  GET /hello?name=An  (3 ms) */
class RequestLogValve extends ValveBase {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    RequestLogValve() {
        super(true);
    }

    @Override
    public void invoke(Request request, Response response) throws IOException, ServletException {
        if (isAskedByBrowser(request.getRequestURI())) {
            getNext().invoke(request, response);
            return;
        }
        long start = System.nanoTime();
        try {
            getNext().invoke(request, response);
        } finally {
            long millis = (System.nanoTime() - start) / 1_000_000;
            String query = request.getQueryString() == null ? "" : "?" + request.getQueryString();
            System.out.printf("%s  %d  %s %s%s  (%d ms)%n", LocalTime.now().format(TIME), response.getStatus(),
                    request.getMethod(), request.getRequestURI(), query, millis);
        }
    }

    /** Trình duyệt tự xin các file này, in ra chỉ làm người học tưởng trang của mình có lỗi 404. */
    private static boolean isAskedByBrowser(String uri) {
        return uri.equals("/favicon.ico") || uri.startsWith("/.well-known/");
    }
}
