package org.example.parkinglot.ejb;

import jakarta.ejb.EJBException;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.example.parkinglot.common.CarDto;
import org.example.parkinglot.entities.Car;
import org.example.parkinglot.entities.User;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@Stateless
public class CarsBean {
    private static final Logger LOG = Logger.getLogger(CarsBean.class.getName());

    @PersistenceContext(unitName = "default")
    private EntityManager entityManager;

    public List<CarDto> findAllCars() {
        LOG.info("findAllCars");
        try {
            List<Car> cars = entityManager.createQuery(
                    "SELECT c FROM Car c JOIN FETCH c.owner ORDER BY c.id", Car.class)
                    .getResultList();
            return copyCarsToDto(cars);
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, "Could not load cars", ex);
            throw new EJBException(ex);
        }
    }

    private List<CarDto> copyCarsToDto(List<Car> cars) {
        List<CarDto> result = new ArrayList<>(cars.size());
        for (Car car : cars) {
            result.add(new CarDto(car.getId(), car.getLicensePlate(),
                    car.getParkingSpot(), car.getOwner().getUsername(), car.getOwner().getId()));
        }
        return result;
    }

    public CarDto findById(Long id) {
        if (id == null || id <= 0) return null;
        Car car = entityManager.find(Car.class, id);
        return car == null ? null : copyCarsToDto(List.of(car)).getFirst();
    }

    public void createCar(String licensePlate, String parkingSpot, Long ownerId) throws CarValidationException {
        validateFields(licensePlate, parkingSpot);
        User owner = requireOwner(ownerId);
        Car car = new Car();
        car.setLicensePlate(licensePlate.strip());
        car.setParkingSpot(parkingSpot.strip());
        car.setOwner(owner);
        owner.getCars().add(car);
        entityManager.persist(car);
    }

    public void updateCar(Long id, String licensePlate, String parkingSpot, Long ownerId) throws CarValidationException {
        validateFields(licensePlate, parkingSpot);
        Car car = requireCar(id);
        User owner = requireOwner(ownerId);
        // Car owns the foreign key. Do not remove from the old owner's
        // orphanRemoval collection: that would delete a car being reassigned.
        car.setOwner(owner);
        car.setLicensePlate(licensePlate.strip());
        car.setParkingSpot(parkingSpot.strip());
    }

    public void deleteCarsByIds(List<Long> ids) throws CarValidationException {
        if (ids == null || ids.isEmpty()) return;
        List<Car> cars = new ArrayList<>();
        for (Long id : new java.util.LinkedHashSet<>(ids)) {
            Car car = requireCar(id);
            if (car.getOwner() == null) throw new CarValidationException("Mașina nu are un proprietar valid.");
            cars.add(car);
        }
        // Validate the whole selection before making any changes.
        for (Car car : cars) {
            car.getOwner().getCars().remove(car);
            entityManager.remove(car);
        }
    }

    private Car requireCar(Long id) throws CarValidationException {
        Car car = id == null || id <= 0 ? null : entityManager.find(Car.class, id);
        if (car == null) throw new CarValidationException("Mașina nu mai există. Reveniți la lista Cars.");
        return car;
    }

    private User requireOwner(Long id) throws CarValidationException {
        User owner = id == null || id <= 0 ? null : entityManager.find(User.class, id);
        if (owner == null) throw new CarValidationException("Selectați un proprietar existent.");
        return owner;
    }

    private void validateFields(String plate, String spot) throws CarValidationException {
        if (plate == null || plate.isBlank() || spot == null || spot.isBlank()
                || plate.strip().length() > 255 || spot.strip().length() > 255) {
            throw new CarValidationException("Numărul de înmatriculare și locul de parcare sunt obligatorii (maximum 255 de caractere).");
        }
    }
}
