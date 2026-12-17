package com.routemate.model;

public class Booking {
    private int bookingId;
    private int rideId;
    private int passengerId;
    private String passengerName;
    private String passengerPhone;
    private String passengerEmail;
    private String routeSummary;
    private String rideDateTime;
    private BookingStatus status;
    private String bookingDate;

    private String driverName;
    private String driverPhone;
    private String vehicleInfo;

    public Booking(int bookingId, int rideId, int passengerId, String passengerName,
                   String routeSummary, String rideDateTime, BookingStatus status, String bookingDate) {
        this(bookingId, rideId, passengerId, passengerName, "", "", routeSummary, rideDateTime,
             status, bookingDate, "", "", "");
    }

    public Booking(int bookingId, int rideId, int passengerId, String passengerName,
                   String passengerPhone, String passengerEmail,
                   String routeSummary, String rideDateTime, BookingStatus status, String bookingDate,
                   String driverName, String driverPhone, String vehicleInfo) {
        this.bookingId = bookingId;
        this.rideId = rideId;
        this.passengerId = passengerId;
        this.passengerName = passengerName;
        this.passengerPhone = passengerPhone;
        this.passengerEmail = passengerEmail;
        this.routeSummary = routeSummary;
        this.rideDateTime = rideDateTime;
        this.status = status;
        this.bookingDate = bookingDate;
        this.driverName = driverName;
        this.driverPhone = driverPhone;
        this.vehicleInfo = vehicleInfo;
    }

    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }

    public int getRideId() { return rideId; }
    public void setRideId(int rideId) { this.rideId = rideId; }

    public int getPassengerId() { return passengerId; }
    public void setPassengerId(int passengerId) { this.passengerId = passengerId; }

    public String getPassengerName() { return passengerName; }
    public void setPassengerName(String passengerName) { this.passengerName = passengerName; }

    public String getPassengerPhone() { return passengerPhone; }
    public void setPassengerPhone(String passengerPhone) { this.passengerPhone = passengerPhone; }

    public String getPassengerEmail() { return passengerEmail; }
    public void setPassengerEmail(String passengerEmail) { this.passengerEmail = passengerEmail; }

    public String getRouteSummary() { return routeSummary; }
    public void setRouteSummary(String routeSummary) { this.routeSummary = routeSummary; }

    public String getRideDateTime() { return rideDateTime; }
    public void setRideDateTime(String rideDateTime) { this.rideDateTime = rideDateTime; }

    public BookingStatus getStatus() { return status; }
    public void setStatus(BookingStatus status) { this.status = status; }

    public String getBookingDate() { return bookingDate; }
    public void setBookingDate(String bookingDate) { this.bookingDate = bookingDate; }

    public String getDriverName() { return driverName; }
    public void setDriverName(String driverName) { this.driverName = driverName; }

    public String getDriverPhone() { return driverPhone; }
    public void setDriverPhone(String driverPhone) { this.driverPhone = driverPhone; }

    public String getVehicleInfo() { return vehicleInfo; }
    public void setVehicleInfo(String vehicleInfo) { this.vehicleInfo = vehicleInfo; }
}
