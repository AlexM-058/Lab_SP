<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<t:pageTamplate pageTitle="Edit Car">
    <h1>Edit Car</h1>
    <c:if test="${not empty error}">
        <div class="alert alert-danger" role="alert"><c:out value="${error}" /></div>
    </c:if>
    <form method="post" action="${pageContext.request.contextPath}/EditCar" class="needs-validation" novalidate>
        <input type="hidden" name="id" value="${fn:escapeXml(carId)}">
        <div class="mb-3">
            <label for="license_plate" class="form-label">License plate</label>
            <input type="text" class="form-control" id="license_plate" name="license_plate"
                   value="${fn:escapeXml(licensePlate)}" maxlength="255" pattern=".*\S.*" required>
            <div class="invalid-feedback">Introduceți numărul de înmatriculare.</div>
        </div>
        <div class="mb-3">
            <label for="parking_spot" class="form-label">Parking spot</label>
            <input type="text" class="form-control" id="parking_spot" name="parking_spot"
                   value="${fn:escapeXml(parkingSpot)}" maxlength="255" pattern=".*\S.*" required>
            <div class="invalid-feedback">Introduceți locul de parcare.</div>
        </div>
        <div class="mb-3">
            <label for="owner_id" class="form-label">Owner</label>
            <select class="form-select" id="owner_id" name="owner_id" required>
                <option value="">Choose...</option>
                <c:forEach var="user" items="${users}">
                    <option value="${user.id}" ${ownerId eq user.id ? 'selected' : ''}><c:out value="${user.username}" /></option>
                </c:forEach>
            </select>
            <div class="invalid-feedback">Selectați un proprietar.</div>
        </div>
        <button type="submit" class="btn btn-primary">Save</button>
        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/Cars">Cancel</a>
    </form>
</t:pageTamplate>
