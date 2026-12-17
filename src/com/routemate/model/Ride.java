package com.routemate.model;

import com.routemate.exception.NoSeatsAvailableException;

public class Ride implements Bookable {
    private int rideId;
    private int driverId;
    private String driverName;
    private String driverPhone;
    private String driverEmail;
    private int vehicleId;
    private String vehicleInfo;
    private String pickup;
    private String destination;
    private String dateTime;
    private int totalSeats;
    private int availableSeats;
    private double cost;
    private String status;

    public Ride(int rideId, int driverId, String driverName, String driverPhone, String driverEmail,
                int vehicleId, String vehicleInfo,
                String pickup, String destination, String dateTime,
                int totalSeats, int availableSeats, double cost, String status) {
        this.rideId = rideId;
        this.driverId = driverId;
        this.driverName = driverName;
        this.driverPhone = driverPhone;
        this.driverEmail = driverEmail;
        this.vehicleId = vehicleId;
        this.vehicleInfo = vehicleInfo;
        this.pickup = pickup;
        this.destination = destination;
        this.dateTime = dateTime;
        this.totalSeats = totalSeats;
        this.availableSeats = availableSeats;
        this.cost = cost;
        this.status = status;
    }

    public Ride(int rideId, int driverId, String driverName, int vehicleId, String vehicleInfo,
                String pickup, String destination, String dateTime,
                int totalSeats, int availableSeats, double cost, String status) {
        this(rideId, driverId, driverName, "", "", vehicleId, vehicleInfo,
             pickup, destination, dateTime, totalSeats, availableSeats, cost, status);
    }

    public Ride(int driverId, int vehicleId, String pickup, String destination,
                String dateTime, int totalSeats, double cost) {
        this(0, driverId, "", "", "", vehicleId, "", pickup, destination, dateTime,
             totalSeats, totalSeats, cost, "OPEN");
    }

    @Override
    public boolean hasAvailableSeats() {
        return availableSeats > 0 && "OPEN".equalsIgnoreCase(status);
    }

    @Override
    public void reserveSeat() throws NoSeatsAvailableException {
        if (!hasAvailableSeats()) {
            throw new NoSeatsAvailableException("Ride #" + rideId + " has no available seats left.");
        }
        availableSeats--;
        if (availableSeats == 0) {
            status = "FULL";
        }
    }

    @Override
    public void releaseSeat() {
        if (availableSeats < totalSeats) {
            availableSeats++;
            if ("FULL".equalsIgnoreCase(status)) {
                status = "OPEN";
            }
        }
    }

    public int getRideId() { return rideId; }
    public void setRideId(int rideId) { this.rideId = rideId; }

    public int getDriverId() { return driverId; }
    public void setDriverId(int driverId) { this.driverId = driverId; }

    public String getDriverName() { return driverName; }
    public void setDriverName(String driverName) { this.driverName = driverName; }

    public String getDriverPhone() { return driverPhone; }
    public void setDriverPhone(String driverPhone) { this.driverPhone = driverPhone; }

    public String getDriverEmail() { return driverEmail; }
    public void setDriverEmail(String driverEmail) { this.driverEmail = driverEmail; }

    public int getVehicleId() { return vehicleId; }
    public void setVehicleId(int vehicleId) { this.vehicleId = vehicleId; }

    public String getVehicleInfo() { return vehicleInfo; }
    public void setVehicleInfo(String vehicleInfo) { this.vehicleInfo = vehicleInfo; }

    public String getPickup() { return pickup; }
    public void setPickup(String pickup) { this.pickup = pickup; }

    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }

    public String getDateTime() { return dateTime; }
    public void setDateTime(String dateTime) { this.dateTime = dateTime; }

    public int getTotalSeats() { return totalSeats; }
    public void setTotalSeats(int totalSeats) { this.totalSeats = totalSeats; }

    public int getAvailableSeats() { return availableSeats; }
    public void setAvailableSeats(int availableSeats) { this.availableSeats = availableSeats; }

    public double getCost() { return cost; }
    public void setCost(double cost) { this.cost = cost; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
