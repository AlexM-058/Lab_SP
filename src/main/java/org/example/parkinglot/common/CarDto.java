package org.example.parkinglot.common;

public class CarDto {
    private final Long id;
    private final String licensePlate;
    private final String parkingSpot;
    private final String ownerName;
    private final Long ownerId;

    public CarDto(Long id, String licensePlate, String parkingSpot, String ownerName) {
        this(id, licensePlate, parkingSpot, ownerName, null);
    }

    public CarDto(Long id, String licensePlate, String parkingSpot, String ownerName, Long ownerId) {
        this.id = id;
        this.licensePlate = licensePlate;
        this.parkingSpot = parkingSpot;
        this.ownerName = ownerName;
        this.ownerId = ownerId;
    }

    public Long getOwnerId() { return ownerId; }

    public Long getId() {
        return id;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public String getParkingSpot() {
        return parkingSpot;
    }

    public String getOwnerName() {
        return ownerName;
    }
}
