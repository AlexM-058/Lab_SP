package org.example.parkinglot.servlets;

import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.annotation.HttpConstraint;
import jakarta.servlet.annotation.ServletSecurity;
import jakarta.servlet.http.*;
import org.example.parkinglot.common.CarDto;
import org.example.parkinglot.ejb.CarsBean;
import org.example.parkinglot.ejb.UsersBean;
import java.io.IOException;

@WebServlet("/EditCar")
@ServletSecurity(@HttpConstraint(rolesAllowed = "WRITE_CARS"))
public class EditCar extends HttpServlet {
    @Inject
    private UsersBean usersBean;
    @Inject
    private CarsBean carsBean;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long id = Long.valueOf(request.getParameter("id"));
        CarDto car = carsBean.findById(id);
        if (car == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        request.setAttribute("car", car);
        request.setAttribute("users", usersBean.findAllUsers());
        request.setAttribute("activePage", "Cars");
        request.getRequestDispatcher("/WEB-INF/pages/editCar.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        request.setCharacterEncoding("UTF-8");
        Long id = Long.valueOf(request.getParameter("id"));
        String plate = request.getParameter("license_plate");
        String spot = request.getParameter("parking_spot");
        Long ownerId = Long.valueOf(request.getParameter("owner_id"));
        carsBean.updateCar(id, plate, spot, ownerId);
        response.sendRedirect(request.getContextPath() + "/Cars");
    }
}
