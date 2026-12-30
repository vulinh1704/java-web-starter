# Thư viện trong dự án

Các file được tải nguyên bản từ Maven Central. Giấy phép của mỗi thư viện thuộc về tác giả của nó.

| File | Dùng để | Giấy phép |
|---|---|---|
| `tomcat-embed-core-10.1.63.jar` | Máy chủ Tomcat và Servlet API (`jakarta.servlet`) | Apache 2.0 |
| `tomcat-embed-jasper-10.1.63.jar` | Biên dịch trang JSP | Apache 2.0 |
| `tomcat-embed-el-10.1.63.jar` | Biểu thức `${...}` trong JSP | Apache 2.0 |
| `tomcat-annotations-api-10.1.63.jar` | Các annotation Tomcat cần dùng | Apache 2.0 |
| `ecj-3.33.0.jar` | Trình biên dịch Java mà Jasper dùng cho JSP | EPL 2.0 |

Muốn thêm thư viện: khai báo trong [build.gradle](build.gradle), rồi chạy lại `run.bat`. Xem phần Thêm thư viện trong [README](../README.md#thêm-thư-viện).
