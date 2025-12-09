package com.airline.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Flight class.
 */
@DisplayName("Flight Model Tests")
class FlightTest {

    @Test
    @DisplayName("Should create flight with all attributes")
    void testFlightCreation() {
        LocalDateTime departureTime = LocalDateTime.of(2024, 6, 15, 10, 0);
        Flight flight = new Flight("AA101", "New York", departureTime, 50);

        assertEquals("AA101", flight.getFlightNumber());
        assertEquals("New York", flight.getDestination());
        assertEquals(departureTime, flight.getDepartureTime());
        assertEquals(50, flight.getAvailableSeats());
    }

    @Test
    @DisplayName("Should reduce available seats correctly")
    void testReduceAvailableSeats() {
        Flight flight = new Flight("AA101", "New York", LocalDateTime.now(), 50);

        flight.reduceAvailableSeats(10);

        assertEquals(40, flight.getAvailableSeats());
    }

    @Test
    @DisplayName("Should set and get all properties correctly")
    void testSettersAndGetters() {
        Flight flight = new Flight("AA101", "New York", LocalDateTime.now(), 50);

        flight.setFlightNumber("UA201");
        flight.setDestination("Los Angeles");
        LocalDateTime newTime = LocalDateTime.of(2024, 7, 1, 12, 0);
        flight.setDepartureTime(newTime);
        flight.setAvailableSeats(30);

        assertEquals("UA201", flight.getFlightNumber());
        assertEquals("Los Angeles", flight.getDestination());
        assertEquals(newTime, flight.getDepartureTime());
        assertEquals(30, flight.getAvailableSeats());
    }

    @Test
    @DisplayName("Should implement equals correctly based on flight number")
    void testEquals() {
        LocalDateTime time = LocalDateTime.now();
        Flight flight1 = new Flight("AA101", "New York", time, 50);
        Flight flight2 = new Flight("AA101", "Los Angeles", time, 30);
        Flight flight3 = new Flight("UA201", "New York", time, 50);

        assertEquals(flight1, flight2); // Same flight number
        assertNotEquals(flight1, flight3); // Different flight number
    }

    @Test
    @DisplayName("Should return true when comparing flight to itself")
    void testEquals_SameObject() {
        Flight flight = new Flight("AA101", "New York", LocalDateTime.now(), 50);
        assertEquals(flight, flight);
    }

    @Test
    @DisplayName("Should return false when comparing flight to null")
    void testEquals_Null() {
        Flight flight = new Flight("AA101", "New York", LocalDateTime.now(), 50);
        assertNotEquals(flight, null);
        assertFalse(flight.equals(null));
    }

    @Test
    @DisplayName("Should return false when comparing flight to different class")
    void testEquals_DifferentClass() {
        Flight flight = new Flight("AA101", "New York", LocalDateTime.now(), 50);
        assertNotEquals(flight, "Not a Flight");
        assertFalse(flight.equals("Not a Flight"));
    }

    @Test
    @DisplayName("Should handle equals with null flight number")
    void testEquals_NullFlightNumber() {
        Flight flight1 = new Flight(null, "New York", LocalDateTime.now(), 50);
        Flight flight2 = new Flight(null, "Los Angeles", LocalDateTime.now(), 30);
        Flight flight3 = new Flight("AA101", "New York", LocalDateTime.now(), 50);

        assertEquals(flight1, flight2); // Both have null flight numbers
        assertNotEquals(flight1, flight3); // One null, one not
    }

    @Test
    @DisplayName("Should implement hashCode correctly")
    void testHashCode() {
        LocalDateTime time = LocalDateTime.now();
        Flight flight1 = new Flight("AA101", "New York", time, 50);
        Flight flight2 = new Flight("AA101", "Los Angeles", time, 30);

        assertEquals(flight1.hashCode(), flight2.hashCode());
    }

    @Test
    @DisplayName("Should return meaningful string representation")
    void testToString() {
        LocalDateTime time = LocalDateTime.of(2024, 6, 15, 10, 0);
        Flight flight = new Flight("AA101", "New York", time, 50);
        String toString = flight.toString();

        assertTrue(toString.contains("AA101"));
        assertTrue(toString.contains("New York"));
        assertTrue(toString.contains("50"));
    }
}

