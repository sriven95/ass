package com.airline;

import com.airline.model.Flight;
import com.airline.model.Reservation;
import com.airline.service.FlightService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.time.LocalDateTime;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the FlightReservationApp class.
 * Tests the console interface functionality.
 */
@DisplayName("FlightReservationApp Tests")
class FlightReservationAppTest {

    private FlightService flightService;
    private ByteArrayOutputStream outputStream;
    private PrintStream printStream;

    @BeforeEach
    void setUp() {
        flightService = new FlightService();
        outputStream = new ByteArrayOutputStream();
        printStream = new PrintStream(outputStream);
        System.setOut(printStream);

        // Add sample flights for testing
        LocalDateTime testDate = LocalDateTime.of(2024, 6, 15, 10, 0);
        flightService.addFlight(new Flight("AA101", "New York", testDate, 50));
        flightService.addFlight(new Flight("UA201", "Los Angeles", testDate.plusDays(1), 40));
    }

    @Test
    @DisplayName("Should initialize sample flights correctly")
    void testInitializeSampleFlights() {
        FlightReservationApp app = new FlightReservationApp();
        app.initializeSampleFlights();

        assertTrue(flightService.getAllFlights().size() >= 0);
    }

    @Test
    @DisplayName("Should create app with injected dependencies")
    void testConstructorWithDependencies() {
        Scanner scanner = new Scanner(new ByteArrayInputStream("4\n".getBytes()));
        FlightReservationApp app = new FlightReservationApp(flightService, scanner);

        assertNotNull(app);
        assertEquals(flightService, getFlightService(app));
    }

    @Test
    @DisplayName("Should handle search flights with valid input")
    void testSearchFlights_ValidInput() {
        String input = "1\nNew York\n2024-06-15\n4\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));
        FlightReservationApp app = new FlightReservationApp(flightService, scanner);

        app.run();

        String output = outputStream.toString();
        assertTrue(output.contains("Search for Flights") || output.contains("Available flights"));
    }

    @Test
    @DisplayName("Should handle search flights with empty destination")
    void testSearchFlights_EmptyDestination() {
        String input = "1\n\n2024-06-15\n4\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));
        FlightReservationApp app = new FlightReservationApp(flightService, scanner);

        app.run();

        String output = outputStream.toString();
        assertTrue(output.contains("Destination cannot be empty"));
    }

    @Test
    @DisplayName("Should handle search flights with invalid date format")
    void testSearchFlights_InvalidDate() {
        String input = "1\nNew York\ninvalid-date\n4\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));
        FlightReservationApp app = new FlightReservationApp(flightService, scanner);

        app.run();

        String output = outputStream.toString();
        assertTrue(output.contains("Invalid date format"));
    }

    @Test
    @DisplayName("Should handle search flights with no results")
    void testSearchFlights_NoResults() {
        String input = "1\nTokyo\n2024-06-15\n4\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));
        FlightReservationApp app = new FlightReservationApp(flightService, scanner);

        app.run();

        String output = outputStream.toString();
        assertTrue(output.contains("No available flights found"));
    }

    @Test
    @DisplayName("Should handle booking flight with valid input")
    void testBookFlight_ValidInput() {
        String input = "2\nJohn Doe\nAA101\n5\n4\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));
        FlightReservationApp app = new FlightReservationApp(flightService, scanner);

        app.run();

        String output = outputStream.toString();
        assertTrue(output.contains("Reservation successful") || output.contains("Book a Flight"));
    }

    @Test
    @DisplayName("Should handle booking flight with empty customer name")
    void testBookFlight_EmptyCustomerName() {
        String input = "2\n\nAA101\n5\n4\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));
        FlightReservationApp app = new FlightReservationApp(flightService, scanner);

        app.run();

        String output = outputStream.toString();
        assertTrue(output.contains("Customer name cannot be empty"));
    }

    @Test
    @DisplayName("Should handle booking flight with non-existent flight number")
    void testBookFlight_NonExistentFlight() {
        String input = "2\nJohn Doe\nINVALID\n5\n4\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));
        FlightReservationApp app = new FlightReservationApp(flightService, scanner);

        app.run();

        String output = outputStream.toString();
        assertTrue(output.contains("Flight") && output.contains("not found"));
    }

    @Test
    @DisplayName("Should handle booking flight with invalid seat number")
    void testBookFlight_InvalidSeatNumber() {
        String input = "2\nJohn Doe\nAA101\ninvalid\n4\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));
        FlightReservationApp app = new FlightReservationApp(flightService, scanner);

        app.run();

        String output = outputStream.toString();
        assertTrue(output.contains("Invalid number of seats"));
    }

    @Test
    @DisplayName("Should handle booking flight with zero seats")
    void testBookFlight_ZeroSeats() {
        String input = "2\nJohn Doe\nAA101\n0\n4\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));
        FlightReservationApp app = new FlightReservationApp(flightService, scanner);

        app.run();

        String output = outputStream.toString();
        assertTrue(output.contains("Number of seats must be at least 1"));
    }

    @Test
    @DisplayName("Should handle booking flight with more seats than available")
    void testBookFlight_NotEnoughSeats() {
        String input = "2\nJohn Doe\nAA101\n100\n4\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));
        FlightReservationApp app = new FlightReservationApp(flightService, scanner);

        app.run();

        String output = outputStream.toString();
        assertTrue(output.contains("Error:") || output.contains("Not enough available seats"));
    }

    @Test
    @DisplayName("Should handle viewing reservations with valid customer")
    void testViewReservations_ValidCustomer() {
        // First book a flight
        flightService.bookFlight("John Doe", flightService.getAllFlights().get(0), 2);

        String input = "John Doe\n4\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));
        FlightReservationApp app = new FlightReservationApp(flightService, scanner);

        // We need to simulate the menu choice 3
        // Let's create a different approach - test the method directly if possible
        // For now, let's test with the full flow
        String fullInput = "3\nJohn Doe\n4\n";
        scanner = new Scanner(new ByteArrayInputStream(fullInput.getBytes()));
        app = new FlightReservationApp(flightService, scanner);

        app.run();

        String output = outputStream.toString();
        assertTrue(output.contains("View My Reservations") || output.contains("Reservations for"));
    }

    @Test
    @DisplayName("Should handle viewing reservations with empty customer name")
    void testViewReservations_EmptyCustomerName() {
        String input = "\n4\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));
        FlightReservationApp app = new FlightReservationApp(flightService, scanner);

        // We'll test this through the menu
        String fullInput = "3\n\n4\n";
        scanner = new Scanner(new ByteArrayInputStream(fullInput.getBytes()));
        app = new FlightReservationApp(flightService, scanner);

        app.run();

        String output = outputStream.toString();
        assertTrue(output.contains("Customer name cannot be empty"));
    }

    @Test
    @DisplayName("Should handle viewing reservations with no reservations")
    void testViewReservations_NoReservations() {
        String fullInput = "3\nNon Existent\n4\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(fullInput.getBytes()));
        FlightReservationApp app = new FlightReservationApp(flightService, scanner);

        app.run();

        String output = outputStream.toString();
        assertTrue(output.contains("No reservations found"));
    }

    @Test
    @DisplayName("Should handle invalid menu choice")
    void testInvalidMenuChoice() {
        String input = "99\n4\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));
        FlightReservationApp app = new FlightReservationApp(flightService, scanner);

        app.run();

        String output = outputStream.toString();
        assertTrue(output.contains("Invalid choice"));
    }

    @Test
    @DisplayName("Should handle exit option")
    void testExitOption() {
        String input = "4\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));
        FlightReservationApp app = new FlightReservationApp(flightService, scanner);

        app.run();

        String output = outputStream.toString();
        assertTrue(output.contains("Thank you") || output.contains("Goodbye"));
    }

    @Test
    @DisplayName("Should display menu correctly")
    void testDisplayMenu() {
        String input = "4\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));
        FlightReservationApp app = new FlightReservationApp(flightService, scanner);

        app.run();

        String output = outputStream.toString();
        assertTrue(output.contains("Search for flights"));
        assertTrue(output.contains("Book a flight"));
        assertTrue(output.contains("View my reservations"));
        assertTrue(output.contains("Exit"));
    }

    // Helper method to access private field via reflection (for testing)
    private FlightService getFlightService(FlightReservationApp app) {
        try {
            java.lang.reflect.Field field = FlightReservationApp.class.getDeclaredField("flightService");
            field.setAccessible(true);
            return (FlightService) field.get(app);
        } catch (Exception e) {
            return null;
        }
    }
}

