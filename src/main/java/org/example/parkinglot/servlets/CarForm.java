package org.example.parkinglot.servlets;

import jakarta.servlet.http.HttpServletRequest;

final class CarForm {
    private CarForm() {}

    static Long positiveId(String value) {
        try {
            long id = Long.parseLong(value == null ? "" : value.strip());
            if (id > 0) return id;
        } catch (NumberFormatException ignored) { }
        throw new IllegalArgumentException("ID-ul trebuie să fie un număr întreg pozitiv.");
    }

    static String required(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        if (value == null || value.isBlank() || value.strip().length() > 255) {
            throw new IllegalArgumentException("Completați numărul de înmatriculare și locul de parcare (maximum 255 de caractere).");
        }
        return value.strip();
    }

    static void preserve(HttpServletRequest request) {
        request.setAttribute("licensePlate", request.getParameter("license_plate"));
        request.setAttribute("parkingSpot", request.getParameter("parking_spot"));
        // JSP compares this value with a Long. Never pass an untrusted string
        // into that numeric comparison when redisplaying an invalid form.
        Long ownerId = null;
        try {
            ownerId = positiveId(request.getParameter("owner_id"));
        } catch (IllegalArgumentException ignored) { }
        request.setAttribute("ownerId", ownerId);
        request.setAttribute("carId", request.getParameter("id"));
    }
}
