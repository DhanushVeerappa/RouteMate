package com.routemate.model;

public class Admin extends User {

    public Admin(int id, String name, String email, String passwordHash, String phone) {
        super(id, name, email, passwordHash, phone, UserRole.ADMIN);
    }

    @Override
    public String getDashboardTitle() {
        return "RouteMate Admin - " + getName();
    }

    @Override
    public String getPermissionsSummary() {
        return "Monitor users, rides, bookings, resolve safety reports, and export CSV/TXT summaries.";
    }
}
