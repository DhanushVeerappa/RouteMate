package com.routemate.model;

public class Student extends User {
    private boolean hasRegisteredVehicle;

    public Student(int id, String name, String email, String passwordHash, String phone) {
        super(id, name, email, passwordHash, phone, UserRole.STUDENT);
    }

    public Student(String name, String email, String passwordHash, String phone) {
        this(0, name, email, passwordHash, phone);
    }

    public boolean isHasRegisteredVehicle() { return hasRegisteredVehicle; }
    public void setHasRegisteredVehicle(boolean hasRegisteredVehicle) {
        this.hasRegisteredVehicle = hasRegisteredVehicle;
    }

    @Override
    public String getDashboardTitle() {
        return "RouteMate - " + getName();
    }

    @Override
    public String getPermissionsSummary() {
        return "Book rides as Passenger, register vehicles & post rides as Driver, and submit reviews/reports.";
    }
}
