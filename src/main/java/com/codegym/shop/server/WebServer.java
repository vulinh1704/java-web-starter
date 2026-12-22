package com.codegym.shop.server;

import jakarta.servlet.ServletException;
import org.apache.catalina.WebResourceRoot;
import org.apache.catalina.connector.Request;
import org.apache.catalina.connector.Response;
import org.apache.catalina.core.StandardContext;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.valves.ValveBase;
import org.apache.catalina.webresources.DirResourceSet;
import org.apache.catalina.webresources.StandardRoot;
import org.apache.tomcat.util.scan.StandardJarScanFilter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Bật Tomcat nằm sẵn trong thư mục lib và nạp ứng dụng vào đó.
 *
 * <p>Tomcat cài rời đọc ứng dụng trong thư mục webapps. Ở đây Tomcat được nhúng vào chương trình,
 * nên lớp này chỉ cho nó biết: trang web nằm ở src/main/webapp, servlet nằm ở nơi chứa file .class.
 */
public class WebServer {

    // Chỉ hiện cảnh báo và lỗi, ẩn các dòng thông tin nội bộ của Tomcat.
    private static final Logger TOMCAT_LOG = Logger.getLogger("org.apache");
    private static final Logger SESSION_LOG = Logger.getLogger("org.apache.catalina.util.SessionIdGeneratorBase");

    private final int defaultPort;
    private final String contextPath;

    public WebServer(int defaultPort, String contextPath) {
        this.defaultPort = defaultPort;
        this.contextPath = contextPath;
    }

    public void start() throws Exception {
        Console.useUtf8();
        Path project = findProject();
        boolean restarted = Ports.stopPreviousServer(defaultPort);
        int port = Ports.firstFree(defaultPort);

        // run.bat chạy với -Dshop.compile=true: máy chủ tự biên dịch src/main/java.
        // Chạy trong IDE: IDE đã biên dịch, chỉ cần dùng lại các file .class đó.
        SourceCompiler compiler = Boolean.getBoolean("shop.compile") ? new SourceCompiler(project) : null;
        Path classes = compiler != null ? compiler.compileUntilSuccess() : folderOfCompiledClasses();

        TOMCAT_LOG.setLevel(Level.WARNING);
        SESSION_LOG.setLevel(Level.SEVERE);

        Tomcat tomcat = new Tomcat();
        tomcat.setBaseDir(project.resolve("out/tomcat").toString());
        tomcat.setPort(port);
        tomcat.getConnector();
        tomcat.getServer().setPort(Ports.SHUTDOWN_PORT);
        tomcat.getServer().setShutdown(Ports.SHUTDOWN_COMMAND);

        StandardContext app = addApplication(tomcat, project.resolve("src/main/webapp"), classes);
        redirectRootTo(tomcat, contextPath + "/");
        tomcat.start();

        String url = "http://localhost:" + port + contextPath + "/";
        printBanner(url, port);
        if (!restarted) {
            openBrowser(url);
        }
        startLiveReload(app, compiler, classes);
        tomcat.getServer().await();
        tomcat.stop();
    }

    private StandardContext addApplication(Tomcat tomcat, Path webapp, Path classes) {
        StandardContext app = (StandardContext) tomcat.addWebapp(contextPath, webapp.toString());
        app.setParentClassLoader(WebServer.class.getClassLoader());
        app.setRequestCharacterEncoding("UTF-8");
        app.setResponseCharacterEncoding("UTF-8");

        app.setClearReferencesThreadLocals(false);
        app.setClearReferencesRmiTargets(false);

        // Các thư viện này không chứa thẻ JSP hay cấu hình web, bỏ qua để nạp lại ứng dụng nhanh hơn.
        StandardJarScanFilter filter = new StandardJarScanFilter();
        filter.setTldSkip("tomcat-*.jar,ecj-*.jar,mysql-*.jar,jakarta.servlet.jsp.jstl-api-*.jar");
        filter.setPluggabilitySkip("tomcat-*.jar,ecj-*.jar,mysql-*.jar,jakarta.servlet.jsp.jstl-*.jar");
        app.getJarScanner().setJarScanFilter(filter);

        WebResourceRoot resources = new StandardRoot(app);
        resources.setCachingAllowed(false);
        resources.addPreResources(new DirResourceSet(resources, "/WEB-INF/classes", classes.toString(), "/"));
        app.setResources(resources);
        app.getPipeline().addValve(new RequestLogValve());
        return app;
    }

    /** Code đổi thì nạp lại ứng dụng ở luồng riêng, không cần tắt bật máy chủ. */
    private void startLiveReload(StandardContext app, SourceCompiler compiler, Path classes) throws IOException {
        FileWatcher watcher = compiler != null ? compiler.sources() : new FileWatcher(classes, ".class");
        Thread thread = new Thread(() -> {
            try {
                while (true) {
                    watcher.waitForChange();
                    if (compiler == null || compiler.compile()) {
                        app.reload();
                        System.out.println("Đã cập nhật code mới, tải lại trang để xem.");
                    } else {
                        System.out.println("Code đang lỗi, xem dòng error ở trên. Trang web vẫn chạy bản cũ.");
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (IOException e) {
                System.out.println("Không theo dõi được thay đổi, hãy chạy lại khi sửa code: " + e.getMessage());
            }
        }, "live-reload");
        thread.setDaemon(true);
        thread.start();
    }

    /** Mở http://localhost:8080/ thì chuyển sang địa chỉ của ứng dụng. */
    private void redirectRootTo(Tomcat tomcat, String target) {
        tomcat.getHost().getPipeline().addValve(new ValveBase(true) {
            @Override
            public void invoke(Request request, Response response) throws IOException, ServletException {
                if (request.getRequestURI().equals("/")) {
                    response.sendRedirect(target);
                } else {
                    getNext().invoke(request, response);
                }
            }
        });
    }

    /** Tìm thư mục gốc của dự án, dù IDE chạy chương trình từ thư mục nào. */
    private static Path findProject() throws Exception {
        for (Path start : List.of(Path.of("").toAbsolutePath(), folderOfCompiledClasses())) {
            for (Path folder = start; folder != null; folder = folder.getParent()) {
                if (Files.isDirectory(folder.resolve("src/main/webapp")) && Files.isDirectory(folder.resolve("lib"))) {
                    return folder;
                }
            }
        }
        throw new IllegalStateException("Không tìm thấy src/main/webapp. Hãy mở đúng thư mục gốc của dự án.");
    }

    private static Path folderOfCompiledClasses() throws Exception {
        return Path.of(WebServer.class.getProtectionDomain().getCodeSource().getLocation().toURI());
    }

    private void printBanner(String url, int port) {
        System.out.println();
        System.out.println("  Trang web đang chạy tại  " + url);
        if (port != defaultPort) {
            System.out.println("  Cổng " + defaultPort + " đang bị chương trình khác dùng nên đã chuyển sang cổng " + port + ".");
        }
        System.out.println("  Tắt máy chủ: nhấn Ctrl + C hoặc nút Stop.");
        System.out.println();
    }

    private static void openBrowser(String url) {
        if (System.getenv("NO_BROWSER") != null) {
            return;
        }
        String os = System.getProperty("os.name").toLowerCase();
        List<String> command = os.contains("win") ? List.of("rundll32", "url.dll,FileProtocolHandler", url)
                : os.contains("mac") ? List.of("open", url)
                : List.of("xdg-open", url);
        try {
            new ProcessBuilder(command).start();
        } catch (IOException e) {
            System.out.println("  Không tự mở được trình duyệt, hãy mở địa chỉ trên bằng tay.");
        }
    }
}
