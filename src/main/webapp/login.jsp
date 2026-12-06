<%@ page contentType="text/html; charset=UTF-8" %>
<!DOCTYPE html>
<html>
<head><title>家計簿　ログイン</title></head>
<body>
  <h1>家計簿</h1>
  <% if (request.getAttribute("error") != null) { %>
    <p style="color:red;"><%= request.getAttribute("error") %></p>
  <% } %>
  <form method="post" action="login">
    <label>名前:
      <select name="username">
        <option value="なつみ">なつみ</option>
        <option value="さとし">さとし</option>
      </select>
    </label><br>
    <label>パスワード: <input type="password" name="password"></label><br>
    <button type="submit">ログイン</button>
  </form>
</body>
</html>