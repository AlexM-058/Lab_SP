<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<t:pageTamplate pageTitle="Login">
    <h1>Login</h1>
    <c:if test="${loginFailed}">
        <div class="alert alert-danger" role="alert">Login failed. Check your username and password.</div>
    </c:if>
    <form method="post" action="${pageContext.request.contextPath}/j_security_check">
        <div class="mb-3">
            <label for="j_username" class="form-label">Username</label>
            <input type="text" class="form-control" id="j_username" name="j_username" autocomplete="username" required>
        </div>
        <div class="mb-3">
            <label for="j_password" class="form-label">Password</label>
            <input type="password" class="form-control" id="j_password" name="j_password" autocomplete="current-password" required>
        </div>
        <button type="submit" class="btn btn-primary">Login</button>
    </form>
</t:pageTamplate>
