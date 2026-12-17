package com.routemate.model;

import com.routemate.exception.NoSeatsAvailableException;

public interface Bookable {
    boolean hasAvailableSeats();
    void reserveSeat() throws NoSeatsAvailableException;
    void releaseSeat();
}
