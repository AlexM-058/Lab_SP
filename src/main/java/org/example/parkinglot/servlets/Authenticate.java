package org.example.parkinglot.servlets;

import jakarta.servlet.annotation.HttpConstraint;
import jakarta.servlet.annotation.ServletSecurity;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/Authenticate")
@ServletSecurity(@HttpConstraint(rolesAllowed = "**"))
public class Authenticate extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // The special ** role accepts any authenticated account, including one with no groups.
        response.sendRedirect(request.getContextPath() + "/");
    }
}
