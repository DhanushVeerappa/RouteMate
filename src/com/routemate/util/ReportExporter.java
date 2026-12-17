package com.routemate.util;

import com.routemate.model.Booking;
import com.routemate.model.Ride;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public final class ReportExporter {

    private ReportExporter() {}

    public static File exportRidesToCsv(List<Ride> rides, File destinationFile) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(destinationFile))) {
            writer.write("Ride ID,Driver,Vehicle,Pickup,Destination,Date & Time,Available Seats,Total Seats,Cost (INR),Status");
            writer.newLine();
            for (Ride r : rides) {
                writer.write(String.format("%d,\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",%d,%d,%.2f,%s",
                        r.getRideId(),
                        escapeCsv(r.getDriverName()),
                        escapeCsv(r.getVehicleInfo()),
                        escapeCsv(r.getPickup()),
                        escapeCsv(r.getDestination()),
                        escapeCsv(r.getDateTime()),
                        r.getAvailableSeats(),
                        r.getTotalSeats(),
                        r.getCost(),
                        r.getStatus()));
                writer.newLine();
            }
        }
        return destinationFile;
    }

    public static File exportBookingsToTxt(List<Booking> bookings, File destinationFile) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(destinationFile))) {
            writer.write("============================================================");
            writer.newLine();
            writer.write("          ROUTEMATE - BOOKING & TRIP SUMMARY REPORT         ");
            writer.newLine();
            writer.write("Generated: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
            writer.newLine();
            writer.write("============================================================");
            writer.newLine();
            for (Booking b : bookings) {
                writer.write(String.format("Booking #%d | Ride #%d | Driver: %s (%s) | Passenger: %s | Route: %s | Date: %s | Status: %s",
                        b.getBookingId(), b.getRideId(), b.getDriverName(), b.getDriverPhone(),
                        b.getPassengerName(), b.getRouteSummary(), b.getRideDateTime(), b.getStatus()));
                writer.newLine();
            }
        }
        return destinationFile;
    }

    private static String escapeCsv(String input) {
        return input == null ? "" : input.replace("\"", "\"\"");
    }
}
