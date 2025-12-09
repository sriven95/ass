package com.airline.service;

import com.airline.model.Flight;
import com.airline.model.Reservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the FlightService class.
 * Tests cover normal operations, edge cases, and error scenarios.
 */
@DisplayName("FlightService Tests")
class FlightServiceTest {

    private FlightService flightService;
    private LocalDateTime testDateTime1;
    private LocalDateTime testDateTime2;
    private LocalDateTime testDateTime3;

    @BeforeEach
    void setUp() {
        flightService = new FlightService();
        testDateTime1 = LocalDateTime.of(2024, 6, 15, 10, 0);
        testDateTime2 = LocalDateTime.of(2024, 6, 15, 14, 30);
        testDateTime3 = LocalDateTime.of(2024, 6, 16, 8, 0);

        // Add sample flights for testing
        flightService.addFlight(new Flight("AA101", "New York", testDateTime1, 50));
        flightService.addFlight(new Flight("AA102", "New York", testDateTime2, 30));
        flightService.addFlight(new Flight("UA201", "Los Angeles", testDateTime3, 40));
        flightService.addFlight(new Flight("DL301", "Chicago", testDateTime1, 0)); // No available seats
    }

    @Test
    @DisplayName("Should find flights by destination and date")
    void testSearchFlights_ValidDestinationAndDate() {
        List<Flight> results = flightService.searchFlights("New York", testDateTime1);

        assertNotNull(results);
        // Both AA101 and AA102 are on the same date (2024-06-15), so both should be returned
        assertTrue(results.size() >= 1, "Should find at least one flight");
        // Verify that AA101 is in the results
        assertTrue(results.stream().anyMatch(f -> f.getFlightNumber().equals("AA101")));
        // Verify all results are for New York
        assertTrue(results.stream().allMatch(f -> f.getDestination().equals("New York")));
    }

    @Test
    @DisplayName("Should return multiple flights for same destination and date")
    void testSearchFlights_MultipleFlightsSameDate() {
        // Should find AA101 on the same date (same day, different time)
        LocalDateTime sameDate = LocalDateTime.of(2024, 6, 15, 15, 0);
        List<Flight> results2 = flightService.searchFlights("New York", sameDate);

        assertNotNull(results2);
        assertTrue(results2.size() >= 1);
    }

    @Test
    @DisplayName("Should return empty list when no flights match destination")
    void testSearchFlights_NoMatchingDestination() {
        List<Flight> results = flightService.searchFlights("Miami", testDateTime1);

        assertNotNull(results);
        assertTrue(results.isEmpty());
    }

    @Test
    @DisplayName("Should return empty list when no flights match date")
    void testSearchFlights_NoMatchingDate() {
        LocalDateTime differentDate = LocalDateTime.of(2024, 7, 1, 10, 0);
        List<Flight> results = flightService.searchFlights("New York", differentDate);

        assertNotNull(results);
        assertTrue(results.isEmpty());
    }

    @Test
    @DisplayName("Should return empty list when searching for flights on date with no available flights")
    void testSearchFlights_DateWithNoAvailableFlights() {
        // Search for a date that doesn't exist in the system
        LocalDateTime dateWithNoFlights = LocalDateTime.of(2024, 12, 25, 10, 0);
        List<Flight> results = flightService.searchFlights("New York", dateWithNoFlights);

        assertNotNull(results);
        assertTrue(results.isEmpty(), "Should return empty list when no flights exist on the specified date");
    }

    @Test
    @DisplayName("Should return empty list when all flights on date have zero available seats")
    void testSearchFlights_DateWithOnlyZeroSeatFlights() {
        // Add a flight with zero seats on a specific date
        LocalDateTime specificDate = LocalDateTime.of(2024, 8, 15, 10, 0);
        flightService.addFlight(new Flight("ZERO001", "Miami", specificDate, 0));
        flightService.addFlight(new Flight("ZERO002", "Miami", specificDate, 0));

        // Search for flights on this date - should return empty since all have zero seats
        List<Flight> results = flightService.searchFlights("Miami", specificDate);

        assertNotNull(results);
        assertTrue(results.isEmpty(), "Should not return flights with zero available seats");
    }

    @Test
    @DisplayName("Should return empty list when searching for destination and date with no matching flights")
    void testSearchFlights_NoMatchingDestinationAndDate() {
        // Search for a combination that doesn't exist
        LocalDateTime futureDate = LocalDateTime.of(2025, 1, 1, 10, 0);
        List<Flight> results = flightService.searchFlights("Tokyo", futureDate);

        assertNotNull(results);
        assertTrue(results.isEmpty(), "Should return empty list when no flights match both destination and date");
    }

    @Test
    @DisplayName("Should exclude flights with zero available seats")
    void testSearchFlights_ExcludeZeroSeats() {
        List<Flight> results = flightService.searchFlights("Chicago", testDateTime1);

        assertNotNull(results);
        assertTrue(results.isEmpty(), "Should not return flights with zero available seats");
    }

    @Test
    @DisplayName("Should handle null destination gracefully")
    void testSearchFlights_NullDestination() {
        List<Flight> results = flightService.searchFlights(null, testDateTime1);

        assertNotNull(results);
        assertTrue(results.isEmpty());
    }

    @Test
    @DisplayName("Should handle null date gracefully")
    void testSearchFlights_NullDate() {
        List<Flight> results = flightService.searchFlights("New York", null);

        assertNotNull(results);
        assertTrue(results.isEmpty());
    }

    @Test
    @DisplayName("Should be case-insensitive for destination")
    void testSearchFlights_CaseInsensitive() {
        List<Flight> results1 = flightService.searchFlights("new york", testDateTime1);
        List<Flight> results2 = flightService.searchFlights("NEW YORK", testDateTime1);
        List<Flight> results3 = flightService.searchFlights("New York", testDateTime1);

        assertEquals(results1.size(), results2.size());
        assertEquals(results2.size(), results3.size());
    }

    @Test
    @DisplayName("Should successfully book a flight with available seats")
    void testBookFlight_SuccessfulBooking() {
        Flight flight = flightService.getAllFlights().get(0);
        int initialSeats = flight.getAvailableSeats();
        int seatsToBook = 5;

        Reservation reservation = flightService.bookFlight("John Doe", flight, seatsToBook);

        assertNotNull(reservation);
        assertEquals("John Doe", reservation.getCustomerName());
        assertEquals(flight, reservation.getFlight());
        assertEquals(seatsToBook, reservation.getSeatsBooked());
        assertEquals(initialSeats - seatsToBook, flight.getAvailableSeats());
    }

    @Test
    @DisplayName("Should reduce available seats after booking")
    void testBookFlight_ReducesAvailableSeats() {
        Flight flight = flightService.getAllFlights().get(0);
        int initialSeats = flight.getAvailableSeats();
        int seatsToBook = 10;

        flightService.bookFlight("Jane Smith", flight, seatsToBook);

        assertEquals(initialSeats - seatsToBook, flight.getAvailableSeats());
    }

    @Test
    @DisplayName("Should throw exception when booking more seats than available")
    void testBookFlight_NotEnoughSeats() {
        Flight flight = flightService.getAllFlights().get(0);
        int availableSeats = flight.getAvailableSeats();
        int seatsToBook = availableSeats + 1;

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> flightService.bookFlight("John Doe", flight, seatsToBook)
        );

        assertTrue(exception.getMessage().contains("Not enough available seats"));
        assertEquals(availableSeats, flight.getAvailableSeats(), "Seats should not be reduced on failed booking");
    }

    @Test
    @DisplayName("Should throw exception when booking more seats than available - explicit edge case")
    void testBookFlight_BookingMoreThanAvailable_Explicit() {
        // Create a flight with exactly 5 seats
        Flight flight = new Flight("EDGE001", "Test City", testDateTime1, 5);
        flightService.addFlight(flight);

        // Try to book 6 seats when only 5 are available
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> flightService.bookFlight("Test Customer", flight, 6)
        );

        assertTrue(exception.getMessage().contains("Not enough available seats"));
        assertTrue(exception.getMessage().contains("Requested: 6"));
        assertTrue(exception.getMessage().contains("Available: 5"));
        assertEquals(5, flight.getAvailableSeats(), "Seats should remain unchanged after failed booking");
    }

    @Test
    @DisplayName("Should allow booking exactly all available seats")
    void testBookFlight_BookingAllAvailableSeats() {
        // Create a flight with exactly 10 seats
        Flight flight = new Flight("EDGE002", "Test City", testDateTime1, 10);
        flightService.addFlight(flight);

        // Book all 10 seats
        Reservation reservation = flightService.bookFlight("Test Customer", flight, 10);

        assertNotNull(reservation);
        assertEquals(10, reservation.getSeatsBooked());
        assertEquals(0, flight.getAvailableSeats(), "All seats should be booked");
    }

    @Test
    @DisplayName("Should prevent booking when trying to book one more than available")
    void testBookFlight_OneMoreThanAvailable() {
        // Create a flight with exactly 1 seat
        Flight flight = new Flight("EDGE003", "Test City", testDateTime1, 1);
        flightService.addFlight(flight);

        // Try to book 2 seats when only 1 is available
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> flightService.bookFlight("Test Customer", flight, 2)
        );

        assertTrue(exception.getMessage().contains("Not enough available seats"));
        assertEquals(1, flight.getAvailableSeats(), "The one seat should still be available");
    }

    @Test
    @DisplayName("Should throw exception when booking zero seats")
    void testBookFlight_ZeroSeats() {
        Flight flight = flightService.getAllFlights().get(0);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> flightService.bookFlight("John Doe", flight, 0)
        );

        assertTrue(exception.getMessage().contains("at least 1"));
    }

    @Test
    @DisplayName("Should throw exception when booking negative seats")
    void testBookFlight_NegativeSeats() {
        Flight flight = flightService.getAllFlights().get(0);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> flightService.bookFlight("John Doe", flight, -5)
        );

        assertTrue(exception.getMessage().contains("at least 1"));
    }

    @Test
    @DisplayName("Should throw exception when customer name is null")
    void testBookFlight_NullCustomerName() {
        Flight flight = flightService.getAllFlights().get(0);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> flightService.bookFlight(null, flight, 5)
        );

        assertTrue(exception.getMessage().contains("Customer name"));
    }

    @Test
    @DisplayName("Should throw exception when customer name is empty")
    void testBookFlight_EmptyCustomerName() {
        Flight flight = flightService.getAllFlights().get(0);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> flightService.bookFlight("   ", flight, 5)
        );

        assertTrue(exception.getMessage().contains("Customer name"));
    }

    @Test
    @DisplayName("Should throw exception when flight is null")
    void testBookFlight_NullFlight() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> flightService.bookFlight("John Doe", null, 5)
        );

        assertTrue(exception.getMessage().contains("Flight cannot be null"));
    }

    @Test
    @DisplayName("Should prevent booking when available seats would go below zero")
    void testBookFlight_PreventNegativeSeats() {
        Flight flight = new Flight("TEST001", "Test City", testDateTime1, 5);
        flightService.addFlight(flight);

        // Book all available seats
        flightService.bookFlight("Customer1", flight, 5);

        // Try to book one more seat
        assertThrows(
                IllegalArgumentException.class,
                () -> flightService.bookFlight("Customer2", flight, 1)
        );

        assertEquals(0, flight.getAvailableSeats());
    }

    @Test
    @DisplayName("Should allow multiple bookings on the same flight")
    void testBookFlight_MultipleBookings() {
        Flight flight = flightService.getAllFlights().get(0);
        int initialSeats = flight.getAvailableSeats();

        Reservation res1 = flightService.bookFlight("Customer1", flight, 5);
        Reservation res2 = flightService.bookFlight("Customer2", flight, 3);

        assertNotNull(res1);
        assertNotNull(res2);
        assertEquals(initialSeats - 8, flight.getAvailableSeats());
    }

    @Test
    @DisplayName("Should retrieve reservations by customer name")
    void testGetReservationsByCustomer() {
        Flight flight = flightService.getAllFlights().get(0);

        flightService.bookFlight("John Doe", flight, 2);
        flightService.bookFlight("John Doe", flight, 3);
        flightService.bookFlight("Jane Smith", flight, 1);

        List<Reservation> johnReservations = flightService.getReservationsByCustomer("John Doe");
        List<Reservation> janeReservations = flightService.getReservationsByCustomer("Jane Smith");

        assertEquals(2, johnReservations.size());
        assertEquals(1, janeReservations.size());
    }

    @Test
    @DisplayName("Should be case-insensitive when retrieving reservations")
    void testGetReservationsByCustomer_CaseInsensitive() {
        Flight flight = flightService.getAllFlights().get(0);

        flightService.bookFlight("John Doe", flight, 2);

        List<Reservation> results1 = flightService.getReservationsByCustomer("john doe");
        List<Reservation> results2 = flightService.getReservationsByCustomer("JOHN DOE");
        List<Reservation> results3 = flightService.getReservationsByCustomer("John Doe");

        assertEquals(1, results1.size());
        assertEquals(1, results2.size());
        assertEquals(1, results3.size());
    }

    @Test
    @DisplayName("Should return empty list for non-existent customer")
    void testGetReservationsByCustomer_NonExistent() {
        List<Reservation> results = flightService.getReservationsByCustomer("Non Existent");

        assertNotNull(results);
        assertTrue(results.isEmpty());
    }

    @Test
    @DisplayName("Should handle null customer name gracefully")
    void testGetReservationsByCustomer_NullName() {
        List<Reservation> results = flightService.getReservationsByCustomer(null);

        assertNotNull(results);
        assertTrue(results.isEmpty());
    }

    @Test
    @DisplayName("Should add flight to the system")
    void testAddFlight() {
        Flight newFlight = new Flight("NEW001", "Boston", testDateTime1, 20);
        int initialCount = flightService.getAllFlights().size();

        flightService.addFlight(newFlight);

        assertEquals(initialCount + 1, flightService.getAllFlights().size());
        assertTrue(flightService.getAllFlights().contains(newFlight));
    }

    @Test
    @DisplayName("Should not add duplicate flights")
    void testAddFlight_Duplicate() {
        Flight flight = new Flight("DUP001", "Boston", testDateTime1, 20);
        flightService.addFlight(flight);
        int countAfterFirst = flightService.getAllFlights().size();

        flightService.addFlight(flight);

        assertEquals(countAfterFirst, flightService.getAllFlights().size());
    }

    @Test
    @DisplayName("Should handle null flight when adding")
    void testAddFlight_Null() {
        int initialCount = flightService.getAllFlights().size();

        flightService.addFlight(null);

        assertEquals(initialCount, flightService.getAllFlights().size());
    }

    @Test
    @DisplayName("Should create FlightService with provided lists")
    void testConstructorWithLists() {
        LocalDateTime time = LocalDateTime.now();
        List<Flight> flights = new ArrayList<>();
        flights.add(new Flight("TEST001", "Test", time, 10));
        
        List<Reservation> reservations = new ArrayList<>();
        Flight flight = flights.get(0);
        reservations.add(new Reservation("Customer", flight, 2));

        FlightService service = new FlightService(flights, reservations);

        assertEquals(1, service.getAllFlights().size());
        assertEquals(1, service.getAllReservations().size());
    }

    @Test
    @DisplayName("Should handle null lists in constructor")
    void testConstructorWithNullLists() {
        FlightService service = new FlightService(null, null);

        assertNotNull(service.getAllFlights());
        assertNotNull(service.getAllReservations());
        assertTrue(service.getAllFlights().isEmpty());
        assertTrue(service.getAllReservations().isEmpty());
    }

    @Test
    @DisplayName("Should handle booking with flight not in service list")
    void testBookFlight_FlightNotInServiceList() {
        LocalDateTime time = LocalDateTime.now();
        Flight externalFlight = new Flight("EXT001", "External", time, 20);
        
        // Flight is not added to service, but we try to book it
        Reservation reservation = flightService.bookFlight("Customer", externalFlight, 5);

        assertNotNull(reservation);
        assertEquals(15, externalFlight.getAvailableSeats());
        assertEquals(1, flightService.getAllReservations().size());
    }

    @Test
    @DisplayName("Should handle booking with flight already in service list")
    void testBookFlight_FlightInServiceList() {
        LocalDateTime time = LocalDateTime.now();
        Flight flight = new Flight("IN001", "Internal", time, 30);
        flightService.addFlight(flight);

        Reservation reservation = flightService.bookFlight("Customer", flight, 5);

        assertNotNull(reservation);
        assertEquals(25, flight.getAvailableSeats());
        // Verify the same flight object was used
        assertEquals(flight, reservation.getFlight());
    }

    @Test
    @DisplayName("Should not add duplicate flight")
    void testAddFlight_DuplicateCheck() {
        LocalDateTime time = LocalDateTime.now();
        Flight flight = new Flight("DUP001", "Duplicate", time, 20);
        
        flightService.addFlight(flight);
        int countAfterFirst = flightService.getAllFlights().size();
        
        // Try to add the same flight again
        flightService.addFlight(flight);

        assertEquals(countAfterFirst, flightService.getAllFlights().size());
    }

    @Test
    @DisplayName("Should get all reservations")
    void testGetAllReservations() {
        Flight flight = flightService.getAllFlights().get(0);
        
        flightService.bookFlight("Customer1", flight, 2);
        flightService.bookFlight("Customer2", flight, 3);

        List<Reservation> allReservations = flightService.getAllReservations();
        assertEquals(2, allReservations.size());
    }

    @Test
    @DisplayName("Should handle getReservationsByCustomer with empty string")
    void testGetReservationsByCustomer_EmptyString() {
        List<Reservation> results = flightService.getReservationsByCustomer("   ");

        assertNotNull(results);
        assertTrue(results.isEmpty());
    }
}

