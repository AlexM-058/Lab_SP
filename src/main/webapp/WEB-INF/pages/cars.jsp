<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<t:pageTamplate pageTitle="Cars">
    <h1>Cars</h1>
    <a class="btn btn-primary btn-lg"
       href="${pageContext.request.contextPath}/AddCar">Add Car</a>

    <c:if test="${not empty error}">
        <div class="alert alert-danger" role="alert"><c:out value="${error}" /></div>
    </c:if>
    <form method="post" action="${pageContext.request.contextPath}/Cars" class="mt-3">
    <button type="submit" class="btn btn-danger">Delete</button>
    <div class="table-responsive">
        <table class="table">
            <thead>
            <tr>
                <th scope="col">Select</th>
                <th scope="col">License plate</th>
                <th scope="col">Parking spot</th>
                <th scope="col">Owner</th>
                <th scope="col">Actions</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="car" items="${cars}">
                <tr>
                    <td><input type="checkbox" class="form-check-input" name="car_ids" value="${car.id}" aria-label="Select car ${car.id}"></td>
                    <td><c:out value="${car.licensePlate}" /></td>
                    <td><c:out value="${car.parkingSpot}" /></td>
                    <td><c:out value="${car.ownerName}" /></td>
                    <td><a class="btn btn-secondary" href="${pageContext.request.contextPath}/EditCar?id=${car.id}">Edit Car</a></td>
                </tr>
            </c:forEach>
            <c:if test="${empty cars}">
                <tr>
                    <td colspan="5">No cars registered.</td>
                </tr>
            </c:if>
            </tbody>
        </table>
    </div>
    </form>
    <h5>Free parking spots: ${numberOfFreeParkingSpots}</h5>
</t:pageTamplate>
