package com.routemate.service;

import com.routemate.dao.BookingDAO;
import com.routemate.dao.FeedbackDAO;
import com.routemate.dao.RideDAO;
import com.routemate.exception.InvalidInputException;
import com.routemate.exception.NoSeatsAvailableException;
import com.routemate.exception.UnauthorizedActionException;
import com.routemate.model.*;
import com.routemate.util.ValidationUtil;

import java.time.LocalDate;
import java.util.List;

public class BookingService {
    private final BookingDAO bookingDAO = new BookingDAO();
    private final RideDAO rideDAO = new RideDAO();
    private final FeedbackDAO feedbackDAO = new FeedbackDAO();

    public Booking requestSeat(int rideId, int passengerId)
            throws NoSeatsAvailableException, UnauthorizedActionException, InvalidInputException {
        Ride ride = rideDAO.findById(rideId)
                .orElseThrow(() -> new InvalidInputException("Selected ride no longer exists."));

        if (ride.getDriverId() == passengerId) {
            throw new UnauthorizedActionException("You cannot book a seat on your own ride.");
        }
        if (!ride.hasAvailableSeats()) {
            throw new NoSeatsAvailableException("Sorry, no seats are available on this ride.");
        }
        if (bookingDAO.existsActiveBooking(rideId, passengerId)) {
            throw new InvalidInputException("You already have a pending or accepted booking for this ride.");
        }

        Booking booking = new Booking(
                0, rideId, passengerId, "", "", "",
                BookingStatus.PENDING, LocalDate.now().toString()
        );
        return bookingDAO.save(booking);
    }

    public void acceptBooking(int bookingId) throws NoSeatsAvailableException {
        bookingDAO.acceptBookingTransaction(bookingId);
    }

    public void rejectBooking(int bookingId) {
        bookingDAO.updateBookingStatusTransaction(bookingId, BookingStatus.REJECTED);
    }

    public void cancelBooking(int bookingId) {
        bookingDAO.updateBookingStatusTransaction(bookingId, BookingStatus.CANCELLED);
    }

    public List<Booking> getPassengerBookings(int passengerId) {
        return bookingDAO.findByPassengerId(passengerId);
    }

    public List<Booking> getDriverRequests(int driverId) {
        return bookingDAO.findRequestsForDriver(driverId);
    }

    public List<Booking> getAllBookings() {
        return bookingDAO.findAll();
    }

    public void submitReview(int bookingId, int rating, String comments) throws InvalidInputException {
        if (rating < 1 || rating > 5) {
            throw new InvalidInputException("Rating must be between 1 and 5.");
        }
        feedbackDAO.saveReview(new Review(bookingId, rating, comments == null ? "" : comments.trim()));
    }

    public void submitReport(int reporterId, int reportedUserId, String reason) throws InvalidInputException {
        if (reporterId == reportedUserId) {
            throw new InvalidInputException("You cannot report yourself.");
        }
        ValidationUtil.requireNonEmpty(reason, "Report reason");
        feedbackDAO.saveReport(reporterId, reportedUserId, reason.trim());
    }

    public List<Report> getAllReports() {
        return feedbackDAO.findAllReports();
    }

    public void resolveReport(int reportId) {
        feedbackDAO.resolveReport(reportId);
    }
}
