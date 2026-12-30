# Java Web Starter

Dự án mẫu để học Java web (Servlet, JSP, JDBC). Tomcat đã nằm sẵn trong dự án: **chỉ cần có JDK là chạy được**, không phải cài Tomcat, Maven hay plugin.

## Chạy dự án

### Chuẩn bị: JDK 17 trở lên

JDK **không** nằm trong dự án, máy phải có sẵn. Mở terminal và kiểm tra:

```
javac -version
```

Hiện số 17 trở lên là được. Số nhỏ hơn hoặc báo không tìm thấy lệnh thì cài JDK 21:

| Hệ điều hành | Cách cài |
|---|---|
| Windows | Gõ `winget install EclipseAdoptium.Temurin.21.JDK`, hoặc tải file `.msi` tại [adoptium.net](https://adoptium.net/temurin/releases/?version=21) |
| macOS | Tải file `.pkg` tại [adoptium.net](https://adoptium.net/temurin/releases/?version=21) |

Cài xong phải **mở terminal mới** rồi kiểm tra lại.

### Các bước

1. Tải dự án: bấm **Code → Download ZIP** rồi giải nén, hoặc dùng Git:

   ```
   git clone https://github.com/vulinh1704/java-web-starter.git
   ```

2. Chọn một cách chạy:

   | Cách chạy | Thao tác |
   |---|---|
   | Không cần IDE | Windows: bấm đúp `run.bat`. macOS, Linux: `sh run.sh` |
   | VS Code | Mở thư mục dự án, nhấn `F5`. Cần tiện ích [Extension Pack for Java](https://marketplace.visualstudio.com/items?itemName=vscjava.vscode-java-pack) |
   | IntelliJ IDEA | Mở thư mục dự án, bấm nút Run cạnh hàm `main` trong `Main.java` |

3. Trình duyệt tự mở <http://localhost:8080/>.

## Cấu trúc dự án

**Bạn viết ở đây**

| Vị trí | Dùng để |
|---|---|
| `src/main/java/controller` | Viết servlet, mỗi chức năng một lớp Java. Xem mẫu `HelloServlet`. |
| `src/main/webapp` | Viết giao diện: JSP, CSS, ảnh. Trang chủ là `index.jsp`, chép ra làm mẫu khi cần tạo trang JSP mới. |
| `build.gradle` | Thêm thư viện, mỗi thư viện một dòng. |

**Bấm để chạy**

| Vị trí | Dùng để |
|---|---|
| `run.bat`, `run.sh` | Chạy dự án. Vừa sửa `build.gradle` thì tự tải thư viện rồi mới chạy. |
| `libs.bat`, `libs.sh` | Chỉ tải thư viện. Dùng khi bạn chạy dự án bằng nút Run của VS Code, IntelliJ. |

**Để nguyên**

| Vị trí | Dùng để |
|---|---|
| `lib/*.jar` | Tomcat và các thư viện, tự tải về đây. |
| `tools` | Phần bật Tomcat và tải thư viện, đã cấu hình sẵn. |
| `.vscode`, `.idea` | Cấu hình sẵn cho VS Code và IntelliJ. |

## Giải thích các thành phần

### Một request đi qua những đâu

```mermaid
sequenceDiagram
    participant B as Trình duyệt
    participant T as Tomcat (cổng 8080)
    participant S as HelloServlet
    B->>T: GET /hello?name=An
    T->>T: /hello là HelloServlet
    T->>S: doGet(request, response)
    S-->>T: ghi "Xin chào An" vào response
    T-->>B: 200 OK + HTML
```

### Từng phần làm gì

| Thành phần | Vai trò |
|---|---|
| **Tomcat** | Máy chủ web cho Java. Nghe ở cổng 8080, đọc HTTP request rồi gọi đúng servlet. |
| **Servlet** (`controller/`) | Lớp Java trả lời request. `@WebServlet("/hello")` cho biết nó phụ trách đường dẫn nào. |
| **`webapp/`** | File trình duyệt tải được: HTML, CSS, JavaScript, ảnh, và trang JSP. |
| **`webapp/WEB-INF/`** | Thư mục trình duyệt không mở trực tiếp được. Tạo khi cần để cất JSP hoặc `web.xml`. |
| **`Main.java`** | Điểm bắt đầu của chương trình, bật Tomcat bằng một dòng lệnh. |

### Thư mục `tools/java/server`

Không cần đọc để học Servlet. Dành cho ai muốn biết Tomcat được bật thế nào:

| Lớp | Việc phụ trách |
|---|---|
| `WebServer` | Cấu hình Tomcat, nạp ứng dụng, mở trình duyệt |
| `AppLoader` | Bật, nạp lại ứng dụng và báo nguyên nhân khi ứng dụng không khởi động được |
| `Ports` | Tắt lần chạy trước, tìm cổng khác khi 8080 bị chiếm |
| `PortOwner` | Cho biết chương trình nào đang chiếm cổng |
| `SourceCompiler` | Biên dịch code khi chạy bằng `run.bat`, `run.sh` |
| `FileWatcher` | Phát hiện code vừa đổi để nạp lại ứng dụng |
| `RequestLogValve` | In mỗi request ra màn hình |
| `Console` | In đúng tiếng Việt trên Windows |

### Khác gì Tomcat cài rời?

Tomcat cài rời là một chương trình riêng, ứng dụng được chép vào thư mục `webapps` của nó. Dự án này dùng **Tomcat nhúng**: Tomcat là thư viện nằm trong ứng dụng và được bật bằng hàm `main`. Spring Boot cũng làm như vậy. Cách viết servlet và JSP giống hệt nhau. Chỉ khác địa chỉ: Tomcat cài rời thêm tên ứng dụng ở đầu, ví dụ `/shop/hello`, còn ở đây là `/hello`.

## Sửa code rồi xem kết quả

| Bạn sửa | Cần làm |
|---|---|
| HTML, CSS, JSP, ảnh | Lưu, rồi nhấn F5 trên trình duyệt |
| Java, chạy bằng `run.bat` hoặc VS Code | Lưu, đợi một đến hai giây, rồi nhấn F5 |
| Java, chạy bằng IntelliJ | Build project (`Ctrl + F9`), rồi nhấn F5 |

## Thêm một servlet

Tạo `ProductServlet.java` trong thư mục `controller`:

```java
@WebServlet("/products")
public class ProductServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/html;charset=UTF-8");
        response.getWriter().println("<h1>Danh sách sản phẩm</h1>");
    }
}
```

Mở <http://localhost:8080/products>. Hai servlet không được dùng chung một đường dẫn.

## Thêm thư viện

Dự án chỉ có sẵn Tomcat, đủ để viết Servlet và JSP. Các thư viện khác bạn tự thêm khi học tới:

| Khi cần | Thêm vào `build.gradle` |
|---|---|
| JSTL: thẻ `<c:forEach>`, `<c:if>` trong JSP, phải đủ hai dòng | `implementation 'org.glassfish.web:jakarta.servlet.jsp.jstl:3.0.1'`<br>`implementation 'jakarta.servlet.jsp.jstl:jakarta.servlet.jsp.jstl-api:3.0.2'` |
| Kết nối MySQL bằng JDBC, tự tải kèm `protobuf-java` | `implementation 'com.mysql:mysql-connector-j:9.7.0'` |

Các bước, lấy ví dụ `jbcrypt` để mã hóa mật khẩu:

1. Tìm thư viện trên [mvnrepository.com](https://mvnrepository.com), chọn phiên bản, chép dòng ở thẻ Gradle vào `build.gradle`:

   ```groovy
   dependencies {
       // Thêm thư viện mới ở đây:
       implementation 'org.mindrot:jbcrypt:0.4'

       // ... các dòng có sẵn
   }
   ```

2. Lưu file rồi chạy lại dự án:

   ```
   .\run.bat
   ```

   macOS, Linux: `sh run.sh`. Thấy `build.gradle` vừa đổi, lệnh này tự tải thư viện về thư mục `lib` rồi mới chạy. Lần đầu nó tải thêm Gradle (khoảng 135 MB), các lần sau thì không.

Chạy bằng nút Run của VS Code hoặc IntelliJ thì chạy `.\libs.bat` (macOS, Linux: `sh libs.sh`) trước, rồi mới bấm Run.

Đổi phiên bản: sửa số trong `build.gradle` rồi làm lại bước 2, file cũ được thay bằng file mới. Bỏ thư viện: xóa dòng khai báo và xóa file `.jar` trong `lib`. Nhớ commit cả thư mục `lib`.

Không có mạng: chép thẳng file `.jar` vào `lib` rồi chạy lại.

## Lỗi thường gặp

| Hiện tượng | Nguyên nhân và cách sửa |
|---|---|
| `Khong tim thay JDK`, `javac: command not found` | Chưa cài JDK. Xem phần [Chuẩn bị](#chuẩn-bị-jdk-17-trở-lên) rồi chạy lại. |
| `Can JDK 17 tro len` | JDK trên máy quá cũ. Cài JDK 21, rồi trỏ `JAVA_HOME` sang bản mới nếu máy đang đặt biến này. |
| Địa chỉ là 8081 thay vì 8080 | Cổng 8080 đang bị chương trình khác dùng. Dùng địa chỉ in trên màn hình là được. Muốn quay về 8080 thì đóng chương trình có tên ghi trên màn hình rồi chạy lại. |
| `package ... does not exist` với thư viện vừa thêm | Chưa chạy lại `run.bat`. Dùng nút Run của IDE thì chạy `libs.bat` trước. |
| `Could not find ...` khi tải thư viện | Sai tên hoặc sai phiên bản trong `build.gradle`. |
| Lỗi 404 | Sai đường dẫn, hoặc chưa có servlet cho đường dẫn đó. |
| Lỗi 405 | Servlet thiếu `doGet` hoặc `doPost` tương ứng với cách gửi. |
| Lỗi 503 | Ứng dụng không khởi động được, ví dụ hai servlet trùng đường dẫn hoặc `@WebServlet` thiếu dấu `/`. Nguyên nhân ghi ngay trên trang. |
| Lỗi 500: `Unable to get JAR resource ... jakarta.tags.core` | Chưa thêm thư viện JSTL. Xem phần [Thêm thư viện](#thêm-thư-viện). |
| Lỗi 500 | Code Java ném exception. Đọc dòng `Root Cause` trên trang lỗi. |
| `package javax.servlet does not exist` | Code mẫu cũ. Tomcat 10 dùng `jakarta.servlet`. |

## Thư viện đi kèm

Các file trong `lib` được tải nguyên bản từ Maven Central. Giấy phép của mỗi thư viện thuộc về tác giả của nó.

| File | Dùng để | Giấy phép |
|---|---|---|
| `tomcat-embed-core-10.1.63.jar` | Máy chủ Tomcat và Servlet API (`jakarta.servlet`) | Apache 2.0 |
| `tomcat-embed-jasper-10.1.63.jar` | Biên dịch trang JSP | Apache 2.0 |
| `tomcat-embed-el-10.1.63.jar` | Biểu thức `${...}` trong JSP | Apache 2.0 |
| `tomcat-annotations-api-10.1.63.jar` | Các annotation Tomcat cần dùng | Apache 2.0 |
| `ecj-3.33.0.jar` | Trình biên dịch Java mà Jasper dùng cho JSP | EPL 2.0 |

Mã nguồn của dự án mẫu dùng giấy phép [MIT](LICENSE).
