package org.example.parkinglot.servlets;

import jakarta.inject.Inject;
import jakarta.ejb.EJBException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import org.example.parkinglot.common.CarDto;
import org.example.parkinglot.ejb.*;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/EditCar")
public class EditCar extends HttpServlet {
    @Inject
    private UsersBean usersBean;
    @Inject
    private CarsBean carsBean;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            Long id = CarForm.positiveId(request.getParameter("id"));
            CarDto car = carsBean.findById(id);
            if (car == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Mașina nu există.");
                return;
            }
            request.setAttribute("carId", car.getId());
            request.setAttribute("licensePlate", car.getLicensePlate());
            request.setAttribute("parkingSpot", car.getParkingSpot());
            request.setAttribute("ownerId", car.getOwnerId());
        } catch (IllegalArgumentException ex) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, ex.getMessage());
            return;
        }
        showForm(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        CarForm.preserve(request);
        try {
            String plate = CarForm.required(request, "license_plate");
            String spot = CarForm.required(request, "parking_spot");
            Long ownerId = CarForm.positiveId(request.getParameter("owner_id"));
            carsBean.updateCar(CarForm.positiveId(request.getParameter("id")), plate, spot, ownerId);
            response.sendRedirect(request.getContextPath() + "/Cars");
            return;
        } catch (IllegalArgumentException | CarValidationException ex) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            request.setAttribute("error", ex.getMessage());
        } catch (EJBException ex) {
            Logger.getLogger(EditCar.class.getName()).log(Level.SEVERE, "Could not save car", ex);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            request.setAttribute("error", "Mașina nu a putut fi salvată. Verificați datele și încercați din nou.");
        }
        showForm(request, response);
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("users", usersBean.findAllUsers());
        request.setAttribute("activePage", "Cars");
        request.getRequestDispatcher("/WEB-INF/pages/editCar.jsp").forward(request, response);
    }
}
