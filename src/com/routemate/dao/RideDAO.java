package com.routemate.dao;

import com.routemate.exception.DatabaseOperationException;
import com.routemate.model.Ride;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RideDAO implements CrudRepository<Ride, Integer> {

    private static final String BASE_JOIN_QUERY =
            "SELECT r.*, s.name AS driver_name, s.phone AS driver_phone, s.email AS driver_email, " +
            "(v.model || ' [' || v.vehicle_number || ']') AS vehicle_info " +
            "FROM rides r " +
            "JOIN students s ON r.driver_id = s.student_id " +
            "JOIN vehicles v ON r.vehicle_id = v.vehicle_id ";

    @Override
    public Ride save(Ride ride) {
        String sql = "INSERT INTO rides (driver_id, vehicle_id, pickup, destination, date_time, total_seats, available_seats, cost, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, ride.getDriverId());
            ps.setInt(2, ride.getVehicleId());
            ps.setString(3, ride.getPickup());
            ps.setString(4, ride.getDestination());
            ps.setString(5, ride.getDateTime());
            ps.setInt(6, ride.getTotalSeats());
            ps.setInt(7, ride.getAvailableSeats());
            ps.setDouble(8, ride.getCost());
            ps.setString(9, ride.getStatus());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    ride.setRideId(keys.getInt(1));
                }
            }
            return ride;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error posting ride: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Ride> findById(Integer id) {
        String sql = BASE_JOIN_QUERY + "WHERE r.ride_id = ?";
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
            throw new DatabaseOperationException("Error finding ride.", e);
        }
    }

    @Override
    public List<Ride> findAll() {
        List<Ride> list = new ArrayList<>();
        String sql = BASE_JOIN_QUERY + "ORDER BY r.ride_id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error loading rides.", e);
        }
    }

    public List<Ride> findByDriverId(int driverId) {
        List<Ride> list = new ArrayList<>();
        String sql = BASE_JOIN_QUERY + "WHERE r.driver_id = ? ORDER BY r.ride_id DESC";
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
            throw new DatabaseOperationException("Error loading driver rides.", e);
        }
    }

    public List<Ride> searchRides(String pickup, String destination, Double maxCost) {
        List<Ride> list = new ArrayList<>();
        StringBuilder sb = new StringBuilder(BASE_JOIN_QUERY + "WHERE r.status = 'OPEN' AND r.available_seats > 0 ");
        if (pickup != null && !pickup.trim().isEmpty()) {
            sb.append("AND LOWER(r.pickup) LIKE ? ");
        }
        if (destination != null && !destination.trim().isEmpty()) {
            sb.append("AND LOWER(r.destination) LIKE ? ");
        }
        if (maxCost != null) {
            sb.append("AND r.cost <= ? ");
        }
        sb.append("ORDER BY r.ride_id DESC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sb.toString())) {
            int idx = 1;
            if (pickup != null && !pickup.trim().isEmpty()) {
                ps.setString(idx++, "%" + pickup.trim().toLowerCase() + "%");
            }
            if (destination != null && !destination.trim().isEmpty()) {
                ps.setString(idx++, "%" + destination.trim().toLowerCase() + "%");
            }
            if (maxCost != null) {
                ps.setDouble(idx++, maxCost);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error searching rides.", e);
        }
    }

    @Override
    public boolean update(Ride ride) {
        String sql = "UPDATE rides SET available_seats = ?, status = ? WHERE ride_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ride.getAvailableSeats());
            ps.setString(2, ride.getStatus());
            ps.setInt(3, ride.getRideId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error updating ride.", e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM rides WHERE ride_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error deleting ride.", e);
        }
    }

    private Ride mapRow(ResultSet rs) throws SQLException {
        return new Ride(
                rs.getInt("ride_id"),
                rs.getInt("driver_id"),
                rs.getString("driver_name"),
                rs.getString("driver_phone"),
                rs.getString("driver_email"),
                rs.getInt("vehicle_id"),
                rs.getString("vehicle_info"),
                rs.getString("pickup"),
                rs.getString("destination"),
                rs.getString("date_time"),
                rs.getInt("total_seats"),
                rs.getInt("available_seats"),
                rs.getDouble("cost"),
                rs.getString("status")
        );
    }
}
