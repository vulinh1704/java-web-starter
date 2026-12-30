<%@ page contentType="text/html;charset=UTF-8" %>
<%-- Đã thêm thư viện JSTL thì chép dòng dưới ra ngoài ghi chú này để dùng các thẻ c:
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
--%>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Shop Java</title>
  <link rel="icon" href="/images/logo.svg">
  <link rel="stylesheet" href="/css/style.css">
</head>
<body>
  <main>
    <h1>Máy chủ<br>chạy rồi!</h1>

    <form action="hello" method="get">
      <label for="name">Tên bạn là gì? Java sẽ chào bạn.</label>
      <input id="name" name="name" placeholder="An" autocomplete="off" required>
      <button>Gửi</button>
    </form>

    <p>Trang này nằm ở <code>webapp/index.jsp</code>. Sửa thử một chữ, lưu lại rồi nhấn F5.</p>
  </main>

  <img src="/images/coffee.svg" alt="Ly cà phê in số 200, mã HTTP báo thành công">
</body>
</html>
