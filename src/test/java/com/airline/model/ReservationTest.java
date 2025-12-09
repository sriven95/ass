package com.airline.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Reservation class.
 */
@DisplayName("Reservation Model Tests")
class ReservationTest {

    @Test
    @DisplayName("Should create reservation with all attributes")
    void testReservationCreation() {
        LocalDateTime departureTime = LocalDateTime.of(2024, 6, 15, 10, 0);
        Flight flight = new Flight("AA101", "New York", departureTime, 50);
        Reservation reservation = new Reservation("John Doe", flight, 3);

        assertEquals("John Doe", reservation.getCustomerName());
        assertEquals(flight, reservation.getFlight());
        assertEquals(3, reservation.getSeatsBooked());
    }

    @Test
    @DisplayName("Should set and get all properties correctly")
    void testSettersAndGetters() {
        Flight flight1 = new Flight("AA101", "New York", LocalDateTime.now(), 50);
        Flight flight2 = new Flight("UA201", "Los Angeles", LocalDateTime.now(), 40);
        Reservation reservation = new Reservation("John Doe", flight1, 3);

        reservation.setCustomerName("Jane Smith");
        reservation.setFlight(flight2);
        reservation.setSeatsBooked(5);

        assertEquals("Jane Smith", reservation.getCustomerName());
        assertEquals(flight2, reservation.getFlight());
        assertEquals(5, reservation.getSeatsBooked());
    }

    @Test
    @DisplayName("Should implement equals correctly")
    void testEquals() {
        LocalDateTime time = LocalDateTime.now();
        Flight flight = new Flight("AA101", "New York", time, 50);
        Reservation reservation1 = new Reservation("John Doe", flight, 3);
        Reservation reservation2 = new Reservation("John Doe", flight, 3);
        Reservation reservation3 = new Reservation("Jane Smith", flight, 3);

        assertEquals(reservation1, reservation2);
        assertNotEquals(reservation1, reservation3);
    }

    @Test
    @DisplayName("Should return true when comparing reservation to itself")
    void testEquals_SameObject() {
        Flight flight = new Flight("AA101", "New York", LocalDateTime.now(), 50);
        Reservation reservation = new Reservation("John Doe", flight, 3);
        assertEquals(reservation, reservation);
    }

    @Test
    @DisplayName("Should return false when comparing reservation to null")
    void testEquals_Null() {
        Flight flight = new Flight("AA101", "New York", LocalDateTime.now(), 50);
        Reservation reservation = new Reservation("John Doe", flight, 3);
        assertNotEquals(reservation, null);
        assertFalse(reservation.equals(null));
    }

    @Test
    @DisplayName("Should return false when comparing reservation to different class")
    void testEquals_DifferentClass() {
        Flight flight = new Flight("AA101", "New York", LocalDateTime.now(), 50);
        Reservation reservation = new Reservation("John Doe", flight, 3);
        assertNotEquals(reservation, "Not a Reservation");
        assertFalse(reservation.equals("Not a Reservation"));
    }

    @Test
    @DisplayName("Should handle equals with different seats booked")
    void testEquals_DifferentSeats() {
        LocalDateTime time = LocalDateTime.now();
        Flight flight = new Flight("AA101", "New York", time, 50);
        Reservation reservation1 = new Reservation("John Doe", flight, 3);
        Reservation reservation2 = new Reservation("John Doe", flight, 5);

        assertNotEquals(reservation1, reservation2);
    }

    @Test
    @DisplayName("Should handle equals with different flights")
    void testEquals_DifferentFlights() {
        LocalDateTime time = LocalDateTime.now();
        Flight flight1 = new Flight("AA101", "New York", time, 50);
        Flight flight2 = new Flight("UA201", "Los Angeles", time, 40);
        Reservation reservation1 = new Reservation("John Doe", flight1, 3);
        Reservation reservation2 = new Reservation("John Doe", flight2, 3);

        assertNotEquals(reservation1, reservation2);
    }

    @Test
    @DisplayName("Should implement hashCode correctly")
    void testHashCode() {
        LocalDateTime time = LocalDateTime.now();
        Flight flight = new Flight("AA101", "New York", time, 50);
        Reservation reservation1 = new Reservation("John Doe", flight, 3);
        Reservation reservation2 = new Reservation("John Doe", flight, 3);

        assertEquals(reservation1.hashCode(), reservation2.hashCode());
    }

    @Test
    @DisplayName("Should return meaningful string representation")
    void testToString() {
        LocalDateTime time = LocalDateTime.of(2024, 6, 15, 10, 0);
        Flight flight = new Flight("AA101", "New York", time, 50);
        Reservation reservation = new Reservation("John Doe", flight, 3);
        String toString = reservation.toString();

        assertTrue(toString.contains("John Doe"));
        assertTrue(toString.contains("AA101"));
        assertTrue(toString.contains("New York"));
        assertTrue(toString.contains("3"));
    }
}

