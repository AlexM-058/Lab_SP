package org.example.parkinglot.ejb;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.example.parkinglot.common.CarDto;
import org.example.parkinglot.entities.Car;
import org.example.parkinglot.entities.User;
import java.util.ArrayList;
import java.util.List;

@Stateless
public class CarsBean {
    @PersistenceContext(unitName = "default")
     private EntityManager entityManager;

    public List<CarDto> findAllCars() {
        List<Car> cars = entityManager.createQuery(
                "SELECT c FROM Car c JOIN FETCH c.owner ORDER BY c.id", Car.class)
                .getResultList();
        List<CarDto> result = new ArrayList<>();
        for (Car car : cars) {
            result.add(toDto(car));
        }
        return result;
    }

    public CarDto findById(Long id) {
        Car car = entityManager.find(Car.class, id);
        return car == null ? null : toDto(car);
    }

    private CarDto toDto(Car car) {
        return new CarDto(car.getId(), car.getLicensePlate(), car.getParkingSpot(),
                car.getOwner().getUsername(), car.getOwner().getId());
    }

    public void createCar(String licensePlate, String parkingSpot, Long ownerId) {
        User owner = entityManager.find(User.class, ownerId);
        Car car = new Car();
        car.setLicensePlate(licensePlate);
        car.setParkingSpot(parkingSpot);
        car.setOwner(owner);
        owner.getCars().add(car);
        entityManager.persist(car);
    }

    public void updateCar(Long id, String licensePlate, String parkingSpot, Long ownerId) {
        Car car = entityManager.find(Car.class, id);
        User owner = entityManager.find(User.class, ownerId);
        car.setLicensePlate(licensePlate);
        car.setParkingSpot(parkingSpot);
         car.setOwner(owner);
    }

    public void deleteCarsByIds(List<Long> ids) {
        for (Long id : ids) {
            Car car = entityManager.find(Car.class, id);
            if (car != null) {
                car.getOwner().getCars().remove(car);
                entityManager.remove(car);
            }
        }
    }
}
