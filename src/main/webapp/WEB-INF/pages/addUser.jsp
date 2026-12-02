<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<t:pageTamplate pageTitle="Add User">
    <h1>Add User</h1>
    <c:if test="${userCreated}">
        <div class="alert alert-success" role="status">User created successfully.</div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alert alert-danger" role="alert"><c:out value="${error}" /></div>
    </c:if>
    <form method="post" action="${pageContext.request.contextPath}/AddUser" class="needs-validation" novalidate>
        <div class="mb-3">
            <label for="username" class="form-label">Username</label>
            <input type="text" class="form-control" id="username" name="username" value="<c:out value='${username}'/>" maxlength="255" autocomplete="off" required>
        </div>
        <div class="mb-3">
            <label for="email" class="form-label">Email</label>
            <input type="email" class="form-control" id="email" name="email" value="<c:out value='${email}'/>" maxlength="255" required>
        </div>
        <div class="mb-3">
            <label for="password" class="form-label">Password</label>
            <input type="password" class="form-control" id="password" name="password" autocomplete="new-password" required>
        </div>
        <div class="mb-3">
            <label for="user_groups" class="form-label">User groups</label>
            <select class="form-select" id="user_groups" name="user_groups" multiple size="4">
                <c:forEach var="group" items="${userGroups}">
                    <option value="${group}" ${not empty selectedGroups and selectedGroups.contains(group) ? 'selected' : ''}><c:out value="${group}" /></option>
                </c:forEach>
            </select>
            <div class="form-text">Select zero or more groups.</div>
        </div>
        <button type="submit" class="btn btn-primary">Save</button>
        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/">Cancel</a>
    </form>
</t:pageTamplate>
