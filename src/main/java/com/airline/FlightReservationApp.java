package com.airline;

import com.airline.model.Flight;
import com.airline.model.Reservation;
import com.airline.service.FlightService;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

/**
 * Main application class providing a console-based interface
 * for the Flight Reservation System.
 */
public class FlightReservationApp {
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private FlightService flightService;
    private Scanner scanner;

    public FlightReservationApp() {
        this(new FlightService(), new Scanner(System.in));
        initializeSampleFlights();
    }

    /**
     * Constructor for testing purposes - allows injection of dependencies.
     *
     * @param flightService the flight service to use
     * @param scanner the scanner to use for input
     */
    public FlightReservationApp(FlightService flightService, Scanner scanner) {
        this.flightService = flightService;
        this.scanner = scanner;
    }

    /**
     * Initializes the system with sample flight data for demonstration purposes.
     */
    void initializeSampleFlights() {
        LocalDateTime now = LocalDateTime.now();
        
        flightService.addFlight(new Flight("AA101", "New York", now.plusDays(1).withHour(10).withMinute(0), 50));
        flightService.addFlight(new Flight("AA102", "New York", now.plusDays(1).withHour(14).withMinute(30), 30));
        flightService.addFlight(new Flight("UA201", "Los Angeles", now.plusDays(2).withHour(8).withMinute(0), 40));
        flightService.addFlight(new Flight("UA202", "Los Angeles", now.plusDays(2).withHour(16).withMinute(0), 25));
        flightService.addFlight(new Flight("DL301", "Chicago", now.plusDays(1).withHour(12).withMinute(0), 35));
        flightService.addFlight(new Flight("SW401", "Miami", now.plusDays(3).withHour(9).withMinute(30), 60));
    }

    /**
     * Main entry point of the application.
     */
    public static void main(String[] args) {
        FlightReservationApp app = new FlightReservationApp();
        app.run();
    }

    /**
     * Main application loop that displays the menu and handles user input.
     */
    public void run() {
        System.out.println("========================================");
        System.out.println("   Flight Reservation System");
        System.out.println("========================================");
        System.out.println();

        boolean running = true;
        while (running) {
            displayMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    searchFlights();
                    break;
                case "2":
                    bookFlight();
                    break;
                case "3":
                    viewReservations();
                    break;
                case "4":
                    running = false;
                    System.out.println("Thank you for using the Flight Reservation System. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
            System.out.println();
        }

        scanner.close();
    }

    /**
     * Displays the main menu options.
     */
    private void displayMenu() {
        System.out.println("Please select an option:");
        System.out.println("1. Search for flights");
        System.out.println("2. Book a flight");
        System.out.println("3. View my reservations");
        System.out.println("4. Exit");
        System.out.print("Enter your choice: ");
    }

    /**
     * Handles the flight search functionality.
     */
    private void searchFlights() {
        System.out.println("\n--- Search for Flights ---");
        System.out.print("Enter destination: ");
        String destination = scanner.nextLine().trim();

        if (destination.isEmpty()) {
            System.out.println("Error: Destination cannot be empty.");
            return;
        }

        System.out.print("Enter date (yyyy-MM-dd): ");
        String dateInput = scanner.nextLine().trim();

        LocalDateTime searchDate;
        try {
            searchDate = LocalDateTime.parse(dateInput + " 00:00", DATE_TIME_FORMATTER);
        } catch (DateTimeParseException e) {
            System.out.println("Error: Invalid date format. Please use yyyy-MM-dd format.");
            return;
        }

        List<Flight> flights = flightService.searchFlights(destination, searchDate);

        if (flights.isEmpty()) {
            System.out.println("\nNo available flights found for " + destination + " on " + dateInput);
        } else {
            System.out.println("\nAvailable flights:");
            System.out.println("------------------------------------------------------------");
            System.out.printf("%-12s %-15s %-20s %-15s%n", "Flight No.", "Destination", "Departure Time", "Available Seats");
            System.out.println("------------------------------------------------------------");
            for (Flight flight : flights) {
                System.out.printf("%-12s %-15s %-20s %-15d%n",
                        flight.getFlightNumber(),
                        flight.getDestination(),
                        flight.getDepartureTime().format(DATE_TIME_FORMATTER),
                        flight.getAvailableSeats());
            }
            System.out.println("------------------------------------------------------------");
        }
    }

    /**
     * Handles the flight booking functionality.
     */
    private void bookFlight() {
        System.out.println("\n--- Book a Flight ---");
        System.out.print("Enter your name: ");
        String customerName = scanner.nextLine().trim();

        if (customerName.isEmpty()) {
            System.out.println("Error: Customer name cannot be empty.");
            return;
        }

        System.out.print("Enter flight number: ");
        String flightNumber = scanner.nextLine().trim();

        // Find the flight
        Flight selectedFlight = flightService.getAllFlights().stream()
                .filter(f -> f.getFlightNumber().equalsIgnoreCase(flightNumber))
                .findFirst()
                .orElse(null);

        if (selectedFlight == null) {
            System.out.println("Error: Flight " + flightNumber + " not found.");
            return;
        }

        System.out.print("Enter number of seats: ");
        String seatsInput = scanner.nextLine().trim();

        int seats;
        try {
            seats = Integer.parseInt(seatsInput);
            if (seats < 1) {
                System.out.println("Error: Number of seats must be at least 1.");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid number of seats.");
            return;
        }

        try {
            Reservation reservation = flightService.bookFlight(customerName, selectedFlight, seats);
            System.out.println("\n✓ Reservation successful!");
            System.out.println("Reservation Details:");
            System.out.println("  Customer: " + reservation.getCustomerName());
            System.out.println("  Flight: " + reservation.getFlight().getFlightNumber());
            System.out.println("  Destination: " + reservation.getFlight().getDestination());
            System.out.println("  Departure: " + reservation.getFlight().getDepartureTime().format(DATE_TIME_FORMATTER));
            System.out.println("  Seats: " + reservation.getSeatsBooked());
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    /**
     * Handles viewing reservations for a customer.
     */
    private void viewReservations() {
        System.out.println("\n--- View My Reservations ---");
        System.out.print("Enter your name: ");
        String customerName = scanner.nextLine().trim();

        if (customerName.isEmpty()) {
            System.out.println("Error: Customer name cannot be empty.");
            return;
        }

        List<Reservation> reservations = flightService.getReservationsByCustomer(customerName);

        if (reservations.isEmpty()) {
            System.out.println("\nNo reservations found for " + customerName);
        } else {
            System.out.println("\nReservations for " + customerName + ":");
            System.out.println("------------------------------------------------------------");
            System.out.printf("%-12s %-15s %-20s %-10s%n", "Flight No.", "Destination", "Departure Time", "Seats");
            System.out.println("------------------------------------------------------------");
            for (Reservation reservation : reservations) {
                Flight flight = reservation.getFlight();
                System.out.printf("%-12s %-15s %-20s %-10d%n",
                        flight.getFlightNumber(),
                        flight.getDestination(),
                        flight.getDepartureTime().format(DATE_TIME_FORMATTER),
                        reservation.getSeatsBooked());
            }
            System.out.println("------------------------------------------------------------");
            System.out.println("Total reservations: " + reservations.size());
        }
    }
}

