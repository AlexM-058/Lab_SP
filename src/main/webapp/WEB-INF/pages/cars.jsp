<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<t:pageTamplate pageTitle="Cars">
    <h1>Cars</h1>
    <c:set var="canWriteCars" value="${pageContext.request.isUserInRole('WRITE_CARS')}" />
    <c:if test="${canWriteCars}">
    <a class="btn btn-primary btn-lg"
       href="${pageContext.request.contextPath}/AddCar">Add Car</a>
    </c:if>

    <form method="post" action="${pageContext.request.contextPath}/Cars" class="mt-3">
    <c:if test="${canWriteCars}">
        <button type="submit" class="btn btn-danger">Delete</button>
    </c:if>
    <div class="table-responsive">
        <table class="table">
            <thead>
            <tr>
                <c:if test="${canWriteCars}"><th scope="col">Select</th></c:if>
                <th scope="col">License plate</th>
                <th scope="col">Parking spot</th>
                <th scope="col">Owner</th>
                <c:if test="${canWriteCars}"><th scope="col">Actions</th></c:if>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="car" items="${cars}">
                <tr>
                    <c:if test="${canWriteCars}">
                        <td><input type="checkbox" class="form-check-input" name="car_ids" value="${car.id}" aria-label="Select car ${car.id}"></td>
                    </c:if>
                    <td><c:out value="${car.licensePlate}" /></td>
                    <td><c:out value="${car.parkingSpot}" /></td>
                    <td><c:out value="${car.ownerName}" /></td>
                    <c:if test="${canWriteCars}">
                        <td><a class="btn btn-secondary" href="${pageContext.request.contextPath}/EditCar?id=${car.id}">Edit Car</a></td>
                    </c:if>
                </tr>
            </c:forEach>
            <c:if test="${empty cars}">
                <tr>
                    <td colspan="${canWriteCars ? 5 : 3}">No cars registered.</td>
                </tr>
            </c:if>
            </tbody>
        </table>
    </div>
    </form>
    <h5>Free parking spots: ${numberOfFreeParkingSpots}</h5>
</t:pageTamplate>
