package org.example.parkinglot.servlets;

import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import org.example.parkinglot.ejb.CarsBean;
import org.example.parkinglot.ejb.CarValidationException;
import jakarta.ejb.EJBException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet(name = "Cars", value = "/Cars")
public class Cars extends HttpServlet {
    @Inject
    private CarsBean carsBean;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String[] selected = request.getParameterValues("car_ids");
        if (selected == null || selected.length == 0) {
            response.sendRedirect(request.getContextPath() + "/Cars");
            return;
        }
        try {
            List<Long> ids = new ArrayList<>();
            for (String value : selected) ids.add(CarForm.positiveId(value));
            carsBean.deleteCarsByIds(ids);
            response.sendRedirect(request.getContextPath() + "/Cars");
            return;
        } catch (IllegalArgumentException | CarValidationException ex) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            request.setAttribute("error", ex.getMessage());
        } catch (EJBException ex) {
            Logger.getLogger(Cars.class.getName()).log(Level.SEVERE, "Could not delete cars", ex);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            request.setAttribute("error", "Mașinile nu au putut fi șterse. Încercați din nou.");
        }
        doGet(request, response);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("cars", carsBean.findAllCars());
        request.setAttribute("numberOfFreeParkingSpots", 10);
        request.setAttribute("activePage", "Cars");
        request.getRequestDispatcher("/WEB-INF/pages/cars.jsp").forward(request, response);
    }
}
