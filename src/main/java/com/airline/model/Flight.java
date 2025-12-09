package com.airline.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Represents a flight in the reservation system.
 * Contains flight details including flight number, destination, departure time, and available seats.
 */
public class Flight {
    private String flightNumber;
    private String destination;
    private LocalDateTime departureTime;
    private int availableSeats;

    /**
     * Constructs a new Flight with the specified details.
     *
     * @param flightNumber   the unique flight number
     * @param destination    the destination city
     * @param departureTime  the scheduled departure time
     * @param availableSeats the number of available seats
     */
    public Flight(String flightNumber, String destination, LocalDateTime departureTime, int availableSeats) {
        this.flightNumber = flightNumber;
        this.destination = destination;
        this.departureTime = departureTime;
        this.availableSeats = availableSeats;
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public void setFlightNumber(String flightNumber) {
        this.flightNumber = flightNumber;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public LocalDateTime getDepartureTime() {
        return departureTime;
    }

    public void setDepartureTime(LocalDateTime departureTime) {
        this.departureTime = departureTime;
    }

    public int getAvailableSeats() {
        return availableSeats;
    }

    public void setAvailableSeats(int availableSeats) {
        this.availableSeats = availableSeats;
    }

    /**
     * Reduces the available seats by the specified amount.
     *
     * @param seats the number of seats to reduce
     */
    public void reduceAvailableSeats(int seats) {
        this.availableSeats -= seats;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Flight flight = (Flight) o;
        return Objects.equals(flightNumber, flight.flightNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(flightNumber);
    }

    @Override
    public String toString() {
        return "Flight{" +
                "flightNumber='" + flightNumber + '\'' +
                ", destination='" + destination + '\'' +
                ", departureTime=" + departureTime +
                ", availableSeats=" + availableSeats +
                '}';
    }
}

