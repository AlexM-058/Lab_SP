package org.example.parkinglot.servlets;

import jakarta.persistence.EntityManager;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.parkinglot.common.UserDto;
import org.example.parkinglot.ejb.CarValidationException;
import org.example.parkinglot.ejb.CarsBean;
import org.example.parkinglot.ejb.UsersBean;
import org.example.parkinglot.entities.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** Exercises servlet/EJB behavior without connecting to the user's database. */
class CarCrudTest {
    private final CarsBean bean = new CarsBean();
    private final User owner = user(1L, "admin");
    private final User otherOwner = user(2L, "other");
    private final Map<Long, org.example.parkinglot.entities.Car> cars = new HashMap<>();
    private final List<Object> removed = new ArrayList<>();
    private final Map<String, String> parameters = new HashMap<>();
    private final Map<String, Object> attributes = new HashMap<>();
    private int status = 200;
    private String redirect;
    private String forward;
    private String[] selected;
    private HttpServletRequest request;
    private HttpServletResponse response;

    @BeforeEach
    void setup() throws Exception {
        EntityManager em = proxy(EntityManager.class, (method, args) -> {
            return switch (method) {
                case "find" -> args[0] == User.class
                        ? (Long.valueOf(1).equals(args[1]) ? owner : Long.valueOf(2).equals(args[1]) ? otherOwner : null)
                        : cars.get(args[1]);
                case "persist" -> {
                    var car = (org.example.parkinglot.entities.Car) args[0];
                    car.setId(100L);
                    cars.put(car.getId(), car);
                    yield null;
                }
                case "remove" -> {
                    removed.add(args[0]);
                    yield null;
                }
                default -> throw new UnsupportedOperationException(method);
            };
        });
        inject(bean, "entityManager", em);
        request = proxy(HttpServletRequest.class, (method, args) -> switch (method) {
            case "getParameter" -> parameters.get(args[0]);
            case "getParameterValues" -> selected;
            case "getContextPath" -> "/parking";
            case "setCharacterEncoding" -> null;
            case "setAttribute" -> { attributes.put((String) args[0], args[1]); yield null; }
            case "getRequestDispatcher" -> {
                forward = (String) args[0];
                yield proxy(RequestDispatcher.class, (name, values) -> null);
            }
            default -> throw new UnsupportedOperationException(method);
        });
        response = proxy(HttpServletResponse.class, (method, args) -> switch (method) {
            case "sendRedirect" -> { redirect = (String) args[0]; yield null; }
            case "setStatus", "sendError" -> { status = (int) args[0]; yield null; }
            default -> throw new UnsupportedOperationException(method);
        });
    }

    @Test
    void addGetLoadsOwnerIdsAndNames() throws Exception {
        addServlet().doGet(request, response);
        assertEquals("/WEB-INF/pages/addCar.jsp", forward);
        var users = (List<?>) attributes.get("users");
        UserDto dto = (UserDto) users.getFirst();
        assertEquals(owner.getId(), dto.getId());
        assertEquals("admin", dto.getUsername());
    }

    @Test
    void addPostCreatesCarAndRedirects() throws Exception {
        fillForm();
        addServlet().doPost(request, response);
        var car = cars.get(100L);
        assertEquals("LAB5TEST", car.getLicensePlate());
        assertEquals("TEST-5", car.getParkingSpot());
        assertSame(owner, car.getOwner());
        assertTrue(owner.getCars().contains(car));
        assertEquals("/parking/Cars", redirect);
    }

    @Test
    void invalidOwnerRedisplaysFormWithoutNumericElFailure() throws Exception {
        fillForm();
        parameters.put("owner_id", "invalid");
        addServlet().doPost(request, response);
        assertEquals(400, status);
        assertNotNull(attributes.get("error"));
        assertEquals(" LAB5TEST ", attributes.get("licensePlate"));
        assertEquals(" TEST-5 ", attributes.get("parkingSpot"));
        assertNull(attributes.get("ownerId"));
        assertTrue(cars.isEmpty());
    }

    @Test
    void blankPlatePreservesValidOwner() throws Exception {
        fillForm();
        parameters.put("license_plate", "  ");
        addServlet().doPost(request, response);
        assertEquals(400, status);
        assertEquals(1L, attributes.get("ownerId"));
        assertTrue(cars.isEmpty());
    }

    @Test
    void editGetLoadsCurrentValuesAndOwner() throws Exception {
        createTestCar();
        parameters.put("id", "100");
        editServlet().doGet(request, response);
        assertEquals("/WEB-INF/pages/editCar.jsp", forward);
        assertEquals(100L, attributes.get("carId"));
        assertEquals("LAB5TEST", attributes.get("licensePlate"));
        assertEquals(1L, attributes.get("ownerId"));
        assertNotNull(attributes.get("users"));
    }

    @Test
    void missingAndMalformedEditIdsAreRejected() throws Exception {
        parameters.put("id", "999");
        editServlet().doGet(request, response);
        assertEquals(404, status);
        parameters.put("id", "bad");
        editServlet().doGet(request, response);
        assertEquals(400, status);
    }

    @Test
    void editPostUpdatesFieldsAndReassignsOwnerWithoutDeletingCar() throws Exception {
        createTestCar();
        fillForm();
        parameters.put("id", "100");
        parameters.put("license_plate", "LAB5EDIT");
        parameters.put("owner_id", "2");
        editServlet().doPost(request, response);
        assertEquals("LAB5EDIT", cars.get(100L).getLicensePlate());
        assertSame(otherOwner, cars.get(100L).getOwner());
        assertTrue(removed.isEmpty());
        assertEquals("/parking/Cars", redirect);
    }

    @Test
    void invalidEditPreservesHiddenIdAndExistingData() throws Exception {
        createTestCar();
        fillForm();
        parameters.put("id", "100");
        parameters.put("parking_spot", "");
        editServlet().doPost(request, response);
        assertEquals(400, status);
        assertEquals("100", attributes.get("carId"));
        assertEquals("TEST-5", cars.get(100L).getParkingSpot());
        assertNull(redirect);
    }

    @Test
    void ejbRejectsMissingOwnerCarAndOversizedFieldsBeforeMutation() throws Exception {
        createTestCar();
        assertThrows(CarValidationException.class, () -> bean.createCar("PLATE", "SPOT", 999L));
        assertThrows(CarValidationException.class, () -> bean.updateCar(999L, "PLATE", "SPOT", 1L));
        assertThrows(CarValidationException.class, () -> bean.updateCar(100L, "PLATE", "SPOT", 999L));
        assertThrows(CarValidationException.class, () -> bean.createCar("a".repeat(256), "SPOT", 1L));
        assertEquals("LAB5TEST", cars.get(100L).getLicensePlate());
        assertNull(bean.findById(null));
        assertNull(bean.findById(-1L));
        assertNull(bean.findById(999L));
    }

    @Test
    void deleteWithoutSelectionRedirectsWithoutChanges() throws Exception {
        new Cars().doPost(request, response);
        assertEquals("/parking/Cars", redirect);
        assertTrue(removed.isEmpty());
    }

    @Test
    void deletePostRemovesSelectedCarsAndOwnerReferences() throws Exception {
        createTestCar();
        var second = new org.example.parkinglot.entities.Car();
        second.setId(101L);
        second.setOwner(owner);
        owner.getCars().add(second);
        cars.put(101L, second);
        selected = new String[]{"100", "101", "100"};
        Cars servlet = new Cars();
        inject(servlet, "carsBean", bean);
        servlet.doPost(request, response);
        assertEquals(2, removed.size());
        assertTrue(owner.getCars().isEmpty());
        assertEquals("/parking/Cars", redirect);
    }

    @Test
    void deleteValidatesWholeSelectionBeforeRemovingAnything() throws Exception {
        createTestCar();
        assertThrows(CarValidationException.class, () -> bean.deleteCarsByIds(List.of(100L, 999L)));
        assertTrue(removed.isEmpty());
        assertEquals(1, owner.getCars().size());
        cars.get(100L).setOwner(null);
        assertThrows(CarValidationException.class, () -> bean.deleteCarsByIds(List.of(100L)));
        assertTrue(removed.isEmpty());
    }

    @Test
    void rejectsInvalidIdsAndWhitespaceFields() {
        for (String value : new String[]{null, "", "abc", "0", "-1", "9223372036854775808"}) {
            assertThrows(IllegalArgumentException.class, () -> CarForm.positiveId(value));
        }
        parameters.put("license_plate", " \t ");
        assertThrows(IllegalArgumentException.class, () -> CarForm.required(request, "license_plate"));
    }

    private void fillForm() {
        parameters.put("license_plate", " LAB5TEST ");
        parameters.put("parking_spot", " TEST-5 ");
        parameters.put("owner_id", "1");
    }

    private void createTestCar() throws CarValidationException {
        bean.createCar("LAB5TEST", "TEST-5", 1L);
    }

    private UsersBean usersBean() {
        return new UsersBean() {
            @Override public List<UserDto> findAllUsers() {
                return List.of(new UserDto(owner.getId(), owner.getUsername(), "admin@admin.com"));
            }
        };
    }

    private AddCar addServlet() throws Exception {
        AddCar servlet = new AddCar();
        inject(servlet, "carsBean", bean);
        inject(servlet, "usersBean", usersBean());
        return servlet;
    }

    private EditCar editServlet() throws Exception {
        EditCar servlet = new EditCar();
        inject(servlet, "carsBean", bean);
        inject(servlet, "usersBean", usersBean());
        return servlet;
    }

    private static User user(Long id, String username) {
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        return user;
    }

    private static void inject(Object target, String name, Object value) throws Exception {
        var field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        field.set(target, value);
    }

    @FunctionalInterface
    private interface Invocation { Object call(String method, Object[] args) throws Throwable; }

    private static <T> T proxy(Class<T> type, Invocation invocation) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type},
                (target, method, args) -> invocation.call(method.getName(), args)));
    }
}
