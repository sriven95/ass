package com.airline.service;

import com.airline.model.Flight;
import com.airline.model.Reservation;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service class for managing flights and reservations.
 * Provides functionality to search for flights and book reservations.
 */
public class FlightService {
    private List<Flight> flights;
    private List<Reservation> reservations;

    /**
     * Constructs a new FlightService with empty lists for flights and reservations.
     */
    public FlightService() {
        this.flights = new ArrayList<>();
        this.reservations = new ArrayList<>();
    }

    /**
     * Constructs a new FlightService with the specified lists.
     *
     * @param flights       the list of available flights
     * @param reservations  the list of existing reservations
     */
    public FlightService(List<Flight> flights, List<Reservation> reservations) {
        this.flights = flights != null ? new ArrayList<>(flights) : new ArrayList<>();
        this.reservations = reservations != null ? new ArrayList<>(reservations) : new ArrayList<>();
    }

    /**
     * Searches for available flights to a given destination on a specified date.
     * Only returns flights that have available seats.
     *
     * @param destination the destination city to search for
     * @param date        the date to search for flights (time is ignored, only date is considered)
     * @return a list of available flights matching the criteria
     */
    public List<Flight> searchFlights(String destination, LocalDateTime date) {
        if (destination == null || date == null) {
            return new ArrayList<>();
        }

        LocalDate searchDate = date.toLocalDate();

        return flights.stream()
                .filter(flight -> flight.getDestination().equalsIgnoreCase(destination))
                .filter(flight -> flight.getDepartureTime().toLocalDate().equals(searchDate))
                .filter(flight -> flight.getAvailableSeats() > 0)
                .collect(Collectors.toList());
    }

    /**
     * Books a flight reservation for a customer.
     * The booking will only proceed if there are enough available seats.
     *
     * @param customerName the name of the customer making the reservation
     * @param flight       the flight to book
     * @param seats        the number of seats to book
     * @return the created Reservation object, or null if booking failed
     * @throws IllegalArgumentException if the flight is null, seats is less than 1,
     *                                  or if there are not enough available seats
     */
    public Reservation bookFlight(String customerName, Flight flight, int seats) {
        if (customerName == null || customerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name cannot be null or empty");
        }
        if (flight == null) {
            throw new IllegalArgumentException("Flight cannot be null");
        }
        if (seats < 1) {
            throw new IllegalArgumentException("Number of seats must be at least 1");
        }

        // Find the flight in our list to ensure we're working with the actual flight object
        Flight actualFlight = flights.stream()
                .filter(f -> f.equals(flight))
                .findFirst()
                .orElse(flight);

        // Check if there are enough available seats
        if (actualFlight.getAvailableSeats() < seats) {
            throw new IllegalArgumentException(
                    String.format("Not enough available seats. Requested: %d, Available: %d",
                            seats, actualFlight.getAvailableSeats()));
        }

        // Create the reservation
        Reservation reservation = new Reservation(customerName, actualFlight, seats);

        // Reduce available seats
        actualFlight.reduceAvailableSeats(seats);

        // Add reservation to the list
        reservations.add(reservation);

        return reservation;
    }

    /**
     * Gets all reservations for a specific customer.
     *
     * @param customerName the name of the customer
     * @return a list of reservations for the customer
     */
    public List<Reservation> getReservationsByCustomer(String customerName) {
        if (customerName == null || customerName.trim().isEmpty()) {
            return new ArrayList<>();
        }

        return reservations.stream()
                .filter(reservation -> reservation.getCustomerName().equalsIgnoreCase(customerName))
                .collect(Collectors.toList());
    }

    /**
     * Gets all flights in the system.
     *
     * @return a list of all flights
     */
    public List<Flight> getAllFlights() {
        return new ArrayList<>(flights);
    }

    /**
     * Gets all reservations in the system.
     *
     * @return a list of all reservations
     */
    public List<Reservation> getAllReservations() {
        return new ArrayList<>(reservations);
    }

    /**
     * Adds a flight to the system.
     *
     * @param flight the flight to add
     */
    public void addFlight(Flight flight) {
        if (flight != null && !flights.contains(flight)) {
            flights.add(flight);
        }
    }
}

