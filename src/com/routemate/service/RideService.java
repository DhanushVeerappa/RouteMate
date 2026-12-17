package com.routemate.service;

import com.routemate.dao.RideDAO;
import com.routemate.dao.VehicleDAO;
import com.routemate.exception.InvalidInputException;
import com.routemate.model.Ride;
import com.routemate.model.Searchable;
import com.routemate.model.Vehicle;
import com.routemate.util.ValidationUtil;

import java.util.List;

public class RideService implements Searchable<Ride> {
    private final VehicleDAO vehicleDAO = new VehicleDAO();
    private final RideDAO rideDAO = new RideDAO();

    public Vehicle addVehicle(int studentId, String vehicleNumber, String model, int capacity) throws InvalidInputException {
        ValidationUtil.requireNonEmpty(vehicleNumber, "Vehicle Number");
        ValidationUtil.requireNonEmpty(model, "Vehicle Model");
        if (capacity < 1 || capacity > 8) {
            throw new InvalidInputException("Vehicle passenger capacity must be between 1 and 8.");
        }
        Vehicle v = new Vehicle(studentId, vehicleNumber.trim().toUpperCase(), model.trim(), capacity);
        return vehicleDAO.save(v);
    }

    public List<Vehicle> getStudentVehicles(int studentId) {
        return vehicleDAO.findByStudentId(studentId);
    }

    public Ride postRide(int driverId, Vehicle vehicle, String pickup, String destination,
                         String dateTime, int seats, double cost) throws InvalidInputException {
        if (vehicle == null) {
            throw new InvalidInputException("Please add a vehicle in Profile first.");
        }
        ValidationUtil.requireNonEmpty(pickup, "Pickup location");
        ValidationUtil.requireNonEmpty(destination, "Destination");
        ValidationUtil.requireNonEmpty(dateTime, "Date & Time");

        if (seats < 1 || seats > vehicle.getCapacity()) {
            throw new InvalidInputException("Available seats must be between 1 and vehicle capacity (" + vehicle.getCapacity() + ").");
        }
        if (cost < 0) {
            throw new InvalidInputException("Cost cannot be negative.");
        }

        Ride ride = new Ride(driverId, vehicle.getVehicleId(), pickup.trim(), destination.trim(), dateTime.trim(), seats, cost);
        return rideDAO.save(ride);
    }

    @Override
    public List<Ride> search(String keyword) {
        return rideDAO.searchRides(keyword, keyword, null);
    }

    public List<Ride> searchRides(String pickup, String destination, Double maxCost) {
        return rideDAO.searchRides(pickup, destination, maxCost);
    }

    public List<Ride> searchRides() {
        return rideDAO.searchRides(null, null, null);
    }

    public List<Ride> getAllRides() {
        return rideDAO.findAll();
    }

    public List<Ride> getDriverRides(int driverId) {
        return rideDAO.findByDriverId(driverId);
    }

    public void deleteRide(int rideId) {
        rideDAO.deleteById(rideId);
    }
}
