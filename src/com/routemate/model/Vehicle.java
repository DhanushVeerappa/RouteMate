package com.routemate.model;

public class Vehicle {
    private int vehicleId;
    private int studentId;
    private String vehicleNumber;
    private String model;
    private int capacity;

    public Vehicle(int vehicleId, int studentId, String vehicleNumber, String model, int capacity) {
        this.vehicleId = vehicleId;
        this.studentId = studentId;
        this.vehicleNumber = vehicleNumber;
        this.model = model;
        this.capacity = capacity;
    }

    public Vehicle(int studentId, String vehicleNumber, String model, int capacity) {
        this(0, studentId, vehicleNumber, model, capacity);
    }

    public int getVehicleId() { return vehicleId; }
    public void setVehicleId(int vehicleId) { this.vehicleId = vehicleId; }

    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public String getVehicleNumber() { return vehicleNumber; }
    public void setVehicleNumber(String vehicleNumber) { this.vehicleNumber = vehicleNumber; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    @Override
    public String toString() {
        return model + " [" + vehicleNumber + "] (" + capacity + " seats)";
    }
}
