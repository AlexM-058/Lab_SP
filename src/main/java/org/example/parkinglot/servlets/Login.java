package org.example.parkinglot.servlets;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet({"/Login", "/LoginError"})
public class Login extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // GlassFish forwards a failed j_security_check POST to the error servlet.
        doGet(request, response);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        boolean failed = "/LoginError".equals(request.getServletPath());
        // A direct visit must first give the FORM authenticator a saved request.
        if (!failed && request.getDispatcherType() == DispatcherType.REQUEST) {
            response.sendRedirect(request.getContextPath() + "/Authenticate");
            return;
        }
        response.setHeader("Cache-Control", "no-store");
        request.setAttribute("loginFailed", failed);
        request.getRequestDispatcher("/WEB-INF/pages/login.jsp").forward(request, response);
    }
}
