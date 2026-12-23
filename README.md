# Java Web Starter

Dự án mẫu để học Java web (Servlet, JSP, JDBC). Tomcat và mọi thư viện cần dùng đã nằm sẵn trong dự án: **chỉ cần có JDK là chạy được**, không phải cài Tomcat, Maven hay plugin.

## Chạy dự án

**Cần có:** JDK 17 trở lên, khuyên dùng [JDK 21](https://adoptium.net).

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

3. Trình duyệt tự mở <http://localhost:8080/shop/>.

## Cấu trúc dự án

```
java-web-starter
├─ src/main/java/com/codegym/shop
│  ├─ Main.java                    bật máy chủ
│  ├─ controller/HelloServlet.java servlet mẫu
│  └─ server/                      phần bật Tomcat, không cần sửa
├─ src/main/webapp
│  ├─ index.html                   trang chủ
│  ├─ css/  images/                file giao diện
├─ lib/                            Tomcat và các thư viện (.jar)
├─ run.bat, run.sh                 chạy không cần IDE
└─ .vscode/, .idea/                cấu hình sẵn cho VS Code và IntelliJ
```

Bạn chỉ làm việc ở hai nơi: **`controller`** (viết Java) và **`webapp`** (viết giao diện).

## Giải thích các thành phần

### Một request đi qua những đâu

```mermaid
sequenceDiagram
    participant B as Trình duyệt
    participant T as Tomcat (cổng 8080)
    participant S as HelloServlet
    B->>T: GET /shop/hello?name=An
    T->>T: /shop là ứng dụng này, /hello là HelloServlet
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
| **`/shop`** | Tên ứng dụng trên địa chỉ (context path), khai báo trong `Main.java`. |
| **`Main.java`** | Điểm bắt đầu của chương trình, bật Tomcat bằng một dòng lệnh. |

### Thư mục `server/`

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

Tomcat cài rời là một chương trình riêng, ứng dụng được chép vào thư mục `webapps` của nó. Dự án này dùng **Tomcat nhúng**: Tomcat là thư viện nằm trong ứng dụng và được bật bằng hàm `main`. Spring Boot cũng làm như vậy. Cách viết servlet và JSP giống hệt nhau.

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

Mở <http://localhost:8080/shop/products>. Hai servlet không được dùng chung một đường dẫn.

## Lỗi thường gặp

| Hiện tượng | Nguyên nhân và cách sửa |
|---|---|
| `Khong tim thay JDK` | Chưa cài JDK. Cài JDK 21 rồi chạy lại. |
| Địa chỉ là 8081 thay vì 8080 | Cổng 8080 đang bị chương trình khác dùng. Dùng địa chỉ in trên màn hình là được. Muốn quay về 8080 thì đóng chương trình có tên ghi trên màn hình rồi chạy lại. |
| Lỗi 404 | Sai đường dẫn, thiếu `/shop`, hoặc chưa có servlet cho đường dẫn đó. |
| Lỗi 405 | Servlet thiếu `doGet` hoặc `doPost` tương ứng với cách gửi. |
| Lỗi 503 | Ứng dụng không khởi động được, ví dụ hai servlet trùng đường dẫn hoặc `@WebServlet` thiếu dấu `/`. Nguyên nhân ghi ngay trên trang. |
| Lỗi 500 | Code Java ném exception. Đọc dòng `Root Cause` trên trang lỗi. |
| `package javax.servlet does not exist` | Code mẫu cũ. Tomcat 10 dùng `jakarta.servlet`. |

## Thư viện đi kèm

Danh sách, phiên bản và giấy phép nằm trong [lib/README.md](lib/README.md). Mã nguồn của dự án mẫu dùng giấy phép [MIT](LICENSE).
