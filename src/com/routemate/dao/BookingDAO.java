package com.routemate.dao;

import com.routemate.exception.DatabaseOperationException;
import com.routemate.exception.NoSeatsAvailableException;
import com.routemate.model.Booking;
import com.routemate.model.BookingStatus;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BookingDAO implements CrudRepository<Booking, Integer> {

    private static final String BASE_JOIN =
            "SELECT b.*, " +
            "sp.name AS passenger_name, " +
            "sp.phone AS passenger_phone, " +
            "sp.email AS passenger_email, " +
            "(r.pickup || ' -> ' || r.destination) AS route_summary, " +
            "r.date_time AS ride_dt, " +
            "sd.name AS driver_name, " +
            "sd.phone AS driver_phone, " +
            "(v.model || ' [' || v.vehicle_number || ']') AS vehicle_info " +
            "FROM bookings b " +
            "JOIN students sp ON b.passenger_id = sp.student_id " +
            "JOIN rides r ON b.ride_id = r.ride_id " +
            "JOIN students sd ON r.driver_id = sd.student_id " +
            "JOIN vehicles v ON r.vehicle_id = v.vehicle_id ";

    @Override
    public Booking save(Booking booking) {
        String sql = "INSERT INTO bookings (ride_id, passenger_id, status, booking_date) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, booking.getRideId());
            ps.setInt(2, booking.getPassengerId());
            ps.setString(3, booking.getStatus().name());
            ps.setString(4, booking.getBookingDate());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    booking.setBookingId(keys.getInt(1));
                }
            }
            return booking;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error creating booking.", e);
        }
    }

    public boolean existsActiveBooking(int rideId, int passengerId) {
        String sql = "SELECT COUNT(*) FROM bookings WHERE ride_id = ? AND passenger_id = ? AND status IN ('PENDING', 'ACCEPTED')";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, rideId);
            ps.setInt(2, passengerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error checking existing booking.", e);
        }
    }

    @Override
    public Optional<Booking> findById(Integer id) {
        String sql = BASE_JOIN + "WHERE b.booking_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error finding booking.", e);
        }
    }

    @Override
    public List<Booking> findAll() {
        List<Booking> list = new ArrayList<>();
        String sql = BASE_JOIN + "ORDER BY b.booking_id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error loading bookings.", e);
        }
    }

    public List<Booking> findByPassengerId(int passengerId) {
        List<Booking> list = new ArrayList<>();
        String sql = BASE_JOIN + "WHERE b.passenger_id = ? ORDER BY b.booking_id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, passengerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error loading passenger bookings.", e);
        }
    }

    public List<Booking> findRequestsForDriver(int driverId) {
        List<Booking> list = new ArrayList<>();
        String sql = BASE_JOIN + "WHERE r.driver_id = ? ORDER BY b.booking_id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, driverId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error loading driver requests.", e);
        }
    }

    public void acceptBookingTransaction(int bookingId) throws NoSeatsAvailableException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int rideId;
                String currentStatus;
                try (PreparedStatement ps = conn.prepareStatement("SELECT ride_id, status FROM bookings WHERE booking_id = ?")) {
                    ps.setInt(1, bookingId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalArgumentException("Booking not found.");
                        }
                        rideId = rs.getInt("ride_id");
                        currentStatus = rs.getString("status");
                    }
                }

                if (!"PENDING".equals(currentStatus)) {
                    throw new IllegalStateException("Only PENDING requests can be accepted.");
                }

                int availSeats;
                try (PreparedStatement ps = conn.prepareStatement("SELECT available_seats FROM rides WHERE ride_id = ?")) {
                    ps.setInt(1, rideId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalArgumentException("Ride not found.");
                        }
                        availSeats = rs.getInt("available_seats");
                    }
                }

                if (availSeats <= 0) {
                    throw new NoSeatsAvailableException("No seats left on Ride #" + rideId + " to accept this request.");
                }

                int newSeats = availSeats - 1;
                String newRideStatus = (newSeats == 0) ? "FULL" : "OPEN";

                try (PreparedStatement ps = conn.prepareStatement("UPDATE rides SET available_seats = ?, status = ? WHERE ride_id = ?")) {
                    ps.setInt(1, newSeats);
                    ps.setString(2, newRideStatus);
                    ps.setInt(3, rideId);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement("UPDATE bookings SET status = 'ACCEPTED' WHERE booking_id = ?")) {
                    ps.setInt(1, bookingId);
                    ps.executeUpdate();
                }

                conn.commit();
            } catch (Exception ex) {
                conn.rollback();
                if (ex instanceof NoSeatsAvailableException) {
                    throw (NoSeatsAvailableException) ex;
                }
                if (ex instanceof RuntimeException) {
                    throw (RuntimeException) ex;
                }
                throw new DatabaseOperationException("Failed accepting booking.", ex);
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Database transaction error.", e);
        }
    }

    public void updateBookingStatusTransaction(int bookingId, BookingStatus targetStatus) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int rideId;
                String prevStatus;
                try (PreparedStatement ps = conn.prepareStatement("SELECT ride_id, status FROM bookings WHERE booking_id = ?")) {
                    ps.setInt(1, bookingId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalArgumentException("Booking not found.");
                        }
                        rideId = rs.getInt("ride_id");
                        prevStatus = rs.getString("status");
                    }
                }

                if ("ACCEPTED".equals(prevStatus) && targetStatus == BookingStatus.CANCELLED) {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "UPDATE rides SET available_seats = available_seats + 1, status = 'OPEN' WHERE ride_id = ?")) {
                        ps.setInt(1, rideId);
                        ps.executeUpdate();
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement("UPDATE bookings SET status = ? WHERE booking_id = ?")) {
                    ps.setString(1, targetStatus.name());
                    ps.setInt(2, bookingId);
                    ps.executeUpdate();
                }

                conn.commit();
            } catch (Exception ex) {
                conn.rollback();
                throw new DatabaseOperationException("Failed updating booking status.", ex);
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Database transaction error.", e);
        }
    }

    @Override
    public boolean update(Booking booking) {
        updateBookingStatusTransaction(booking.getBookingId(), booking.getStatus());
        return true;
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM bookings WHERE booking_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error deleting booking.", e);
        }
    }

    private Booking mapRow(ResultSet rs) throws SQLException {
        return new Booking(
                rs.getInt("booking_id"),
                rs.getInt("ride_id"),
                rs.getInt("passenger_id"),
                rs.getString("passenger_name"),
                rs.getString("passenger_phone"),
                rs.getString("passenger_email"),
                rs.getString("route_summary"),
                rs.getString("ride_dt"),
                BookingStatus.valueOf(rs.getString("status")),
                rs.getString("booking_date"),
                rs.getString("driver_name"),
                rs.getString("driver_phone"),
                rs.getString("vehicle_info")
        );
    }
}
