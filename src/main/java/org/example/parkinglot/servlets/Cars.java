package org.example.parkinglot.servlets;

import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.annotation.HttpConstraint;
import jakarta.servlet.annotation.HttpMethodConstraint;
import jakarta.servlet.annotation.ServletSecurity;
import jakarta.servlet.http.*;
import org.example.parkinglot.common.CarDto;
import org.example.parkinglot.ejb.CarsBean;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/Cars")
@ServletSecurity(value = @HttpConstraint(rolesAllowed = "READ_CARS"),
        httpMethodConstraints = @HttpMethodConstraint(value = "POST", rolesAllowed = "WRITE_CARS"))
public class Cars extends HttpServlet {
    @Inject
    private CarsBean carsBean;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<CarDto> cars = carsBean.findAllCars();
        request.setAttribute("cars", cars);
        request.setAttribute("numberOfFreeParkingSpots", Math.max(0, 10 - cars.size()));
        request.setAttribute("activePage", "Cars");
        request.getRequestDispatcher("/WEB-INF/pages/cars.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String[] selected = request.getParameterValues("car_ids");
        if (selected != null) {
            List<Long> ids = new ArrayList<>();
            for (String id : selected) {
                ids.add(Long.valueOf(id));
            }
            carsBean.deleteCarsByIds(ids);
        }
        response.sendRedirect(request.getContextPath() + "/Cars");
    }
}
