package org.example.parkinglot.servlets;

import jakarta.ejb.EJBException;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.HttpConstraint;
import jakarta.servlet.annotation.ServletSecurity;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import org.example.parkinglot.common.UserGroups;
import org.example.parkinglot.ejb.UserValidationException;
import org.example.parkinglot.ejb.UsersBean;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@WebServlet("/AddUser")
@ServletSecurity(@HttpConstraint(rolesAllowed = "WRITE_USERS"))
public class AddUser extends HttpServlet {
    @Inject
    private UsersBean usersBean;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null) {
            request.setAttribute("userCreated", session.getAttribute("userCreated"));
            session.removeAttribute("userCreated");
        }
        showForm(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String username = request.getParameter("username");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String[] selected = request.getParameterValues("user_groups");
        List<String> groups = selected == null ? List.of() : Arrays.asList(selected);
        try {
            usersBean.createUser(username, email, password, groups);
            request.getSession().setAttribute("userCreated", true);
            response.sendRedirect(request.getContextPath()
                    + (request.isUserInRole("READ_USERS") ? "/Users" : "/AddUser"));
            return;
        } catch (UserValidationException ex) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            request.setAttribute("error", ex.getMessage());
        } catch (EJBException ex) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            request.setAttribute("error", "The user could not be created. Please try again.");
        }
        request.setAttribute("username", username);
        request.setAttribute("email", email);
        request.setAttribute("selectedGroups", groups);
        showForm(request, response);
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setHeader("Cache-Control", "no-store");
        request.setAttribute("userGroups", UserGroups.ALL);
        request.setAttribute("activePage", "Users");
        request.getRequestDispatcher("/WEB-INF/pages/addUser.jsp").forward(request, response);
    }
}
