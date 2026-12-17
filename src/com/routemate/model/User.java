package com.routemate.model;

public abstract class User {
    public static final String COLLEGE_DOMAIN = "@bmsce.ac.in";

    private int id;
    private String name;
    private String email;
    private String passwordHash;
    private String phone;
    private final UserRole role;

    protected User(int id, String name, String email, String passwordHash, String phone, UserRole role) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;
        this.phone = phone;
        this.role = role;
    }

    public abstract String getDashboardTitle();
    public abstract String getPermissionsSummary();

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public UserRole getRole() { return role; }

    @Override
    public String toString() {
        return name + " (" + email + ")";
    }
}
