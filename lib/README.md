# Thư viện trong dự án

Các file được tải nguyên bản từ Maven Central. Giấy phép của mỗi thư viện thuộc về tác giả của nó.

| File | Dùng để | Giấy phép |
|---|---|---|
| `tomcat-embed-core-10.1.63.jar` | Máy chủ Tomcat và Servlet API (`jakarta.servlet`) | Apache 2.0 |
| `tomcat-embed-jasper-10.1.63.jar` | Biên dịch trang JSP | Apache 2.0 |
| `tomcat-embed-el-10.1.63.jar` | Biểu thức `${...}` trong JSP | Apache 2.0 |
| `tomcat-annotations-api-10.1.63.jar` | Các annotation Tomcat cần dùng | Apache 2.0 |
| `ecj-3.33.0.jar` | Trình biên dịch Java mà Jasper dùng cho JSP | EPL 2.0 |
| `jakarta.servlet.jsp.jstl-api-3.0.2.jar` | Khai báo của JSTL | EPL 2.0 hoặc GPL 2 kèm Classpath Exception |
| `jakarta.servlet.jsp.jstl-3.0.1.jar` | Phần chạy của JSTL (`<c:forEach>`, `<c:out>`) | EPL 2.0 hoặc GPL 2 kèm Classpath Exception |
| `mysql-connector-j-9.7.0.jar` | Kết nối Java với MySQL qua JDBC ([mã nguồn](https://github.com/mysql/mysql-connector-j)) | GPL 2 kèm Universal FOSS Exception |

Muốn thêm thư viện: khai báo trong [build.gradle](build.gradle), chạy `libs.bat` ở thư mục gốc rồi chạy lại dự án. Xem phần Thêm thư viện trong [README](../README.md#thêm-thư-viện).
