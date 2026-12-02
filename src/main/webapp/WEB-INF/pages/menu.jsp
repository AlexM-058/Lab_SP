<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<header data-bs-theme="dark">
    <nav class="navbar navbar-expand-md navbar-dark fixed-top bg-dark">
        <div class="container-fluid">
            <a class="navbar-brand" href="${pageContext.request.contextPath}">Parking Lot</a>
            <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarCollapse" aria-controls="navbarCollapse" aria-expanded="false" aria-label="Toggle navigation">
                <span class="navbar-toggler-icon"></span>
            </button>
            <div class="collapse navbar-collapse" id="navbarCollapse">
                <ul class="navbar-nav me-auto mb-2 mb-md-0">
                    <li class="nav-item">
                        <a class="nav-link ${pageContext.request.requestURI.substring(pageContext.request.requestURI.lastIndexOf("/"))
eq '/about.jsp' ? ' active' : ''}" aria-current="page" href="${pageContext.request.contextPath}/about.jsp">About</a>
                    </li>
                    <c:if test="${pageContext.request.isUserInRole('READ_CARS')}">
                    <li class="nav-item">
                        <a class="nav-link ${activePage eq 'Cars' ? 'active' : ''}"${activePage eq 'Cars' ? ' aria-current="page"' : ''}
                           href="${pageContext.request.contextPath}/Cars">Cars</a>
                    </li>
                    </c:if>
                    <c:if test="${pageContext.request.isUserInRole('READ_USERS')}">
                    <li class="nav-item">
                        <a class="nav-link ${activePage eq 'Users' ? 'active' : ''}"${activePage eq 'Users' ? ' aria-current="page"' : ''}
                           href="${pageContext.request.contextPath}/Users">Users</a>
                    </li>
                    </c:if>
                    <c:if test="${pageContext.request.isUserInRole('WRITE_USERS') and not pageContext.request.isUserInRole('READ_USERS')}">
                    <li class="nav-item">
                        <a class="nav-link" href="${pageContext.request.contextPath}/AddUser">Add User</a>
                    </li>
                    </c:if>
                </ul>
                <ul class="navbar-nav">
                    <c:choose>
                        <c:when test="${empty pageContext.request.userPrincipal}">
                            <li class="nav-item">
                                <a class="nav-link" href="${pageContext.request.contextPath}/Authenticate">Login</a>
                            </li>
                        </c:when>
                        <c:otherwise>
                            <li class="nav-item">
                                <a class="nav-link" href="${pageContext.request.contextPath}/Logout">Logout</a>
                            </li>
                        </c:otherwise>
                    </c:choose>
                </ul>
            </div>
        </div>
    </nav>
</header>
