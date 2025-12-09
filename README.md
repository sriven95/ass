# Flight Reservation System

A Java-based flight reservation system that allows users to search for available flights, book flights, and manage their reservations. This application demonstrates object-oriented programming principles, proper code organization, and comprehensive unit testing.

## Features

- **Flight Search**: Search for available flights by destination and date
- **Flight Booking**: Book flights with seat availability validation
- **Reservation Management**: View all reservations for a customer
- **Data Validation**: Prevents overbooking and handles edge cases
- **Console Interface**: User-friendly command-line interface

## Project Structure

```
flight-reservation-system/
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/
│   │           └── airline/
│   │               ├── FlightReservationApp.java    # Main application entry point
│   │               ├── model/
│   │               │   ├── Flight.java              # Flight entity
│   │               │   └── Reservation.java         # Reservation entity
│   │               └── service/
│   │                   └── FlightService.java      # Business logic service
│   └── test/
│       └── java/
│           └── com/
│               └── airline/
│                   ├── model/
│                   │   ├── FlightTest.java
│                   │   └── ReservationTest.java
│                   └── service/
│                       └── FlightServiceTest.java   # Comprehensive service tests
├── pom.xml                                          # Maven configuration
└── README.md                                        # This file
```

## Prerequisites

- **Java JDK 11** or higher
- **Maven 3.6+** (for building and running tests)

## How to Run

### 1. Compile the Project

```bash
mvn clean compile
```

### 2. Run the Application

```bash
mvn exec:java -Dexec.mainClass="com.airline.FlightReservationApp"
```

Alternatively, if you have the compiled classes:

```bash
java -cp target/classes com.airline.FlightReservationApp
```

### 3. Run Unit Tests

```bash
mvn test
```

To see test coverage and detailed output:

```bash
mvn test -Dtest=FlightServiceTest
```

## Usage

When you run the application, you'll see a menu with the following options:

1. **Search for flights**: Enter a destination and date to find available flights
2. **Book a flight**: Enter your name, flight number, and number of seats to book
3. **View my reservations**: Enter your name to see all your reservations
4. **Exit**: Close the application

### Example Session

```
========================================
   Flight Reservation System
========================================

Please select an option:
1. Search for flights
2. Book a flight
3. View my reservations
4. Exit
Enter your choice: 1

--- Search for Flights ---
Enter destination: New York
Enter date (yyyy-MM-dd): 2024-06-16

Available flights:
------------------------------------------------------------
Flight No.   Destination     Departure Time        Available Seats
------------------------------------------------------------
AA101        New York        2024-06-16 10:00      50
AA102        New York        2024-06-16 14:30      30
------------------------------------------------------------
```

## Design Decisions

### 1. **Object-Oriented Design**
   - Separated concerns into model classes (`Flight`, `Reservation`) and service classes (`FlightService`)
   - Used encapsulation with private fields and public getters/setters
   - Implemented proper `equals()` and `hashCode()` methods for entity comparison

### 2. **Service Layer Pattern**
   - `FlightService` acts as a service layer managing business logic
   - In-memory data storage using `ArrayList` for simplicity
   - Thread-safe considerations: The current implementation is not thread-safe, which is acceptable for a single-user console application

### 3. **Input Validation**
   - Comprehensive validation in `bookFlight()` method:
     - Null checks for customer name and flight
     - Seat count validation (must be positive)
     - Available seat validation (prevents overbooking)
   - Case-insensitive search for better user experience

### 4. **Error Handling**
   - Uses `IllegalArgumentException` for invalid inputs
   - Provides clear, descriptive error messages
   - Graceful handling of null inputs in search methods

### 5. **Date Handling**
   - Uses `LocalDateTime` for precise departure times
   - Date-only comparison for search (ignores time component)
   - User-friendly date input format (yyyy-MM-dd)

### 6. **Testing Strategy**
   - Comprehensive unit tests covering:
     - Normal operations
     - Edge cases (zero seats, negative seats, null inputs)
     - Boundary conditions (exact seat availability)
     - Case-insensitive operations
   - Tests use descriptive names with `@DisplayName` annotations
   - Tests are isolated and independent

## Real-Life Considerations

### 1. **Overbooking Prevention**
   - The system strictly prevents booking more seats than available
   - Available seats are checked before booking and reduced atomically
   - This prevents the common airline problem of overbooking

### 2. **Data Persistence**
   - Currently uses in-memory storage (as per requirements)
   - In a production system, this would be replaced with:
     - Database persistence (e.g., PostgreSQL, MySQL)
     - Transaction management for concurrent bookings
     - Data backup and recovery mechanisms

### 3. **Concurrency**
   - Current implementation is not thread-safe
   - Production system would need:
     - Synchronization mechanisms (locks, transactions)
     - Database-level concurrency control
     - Optimistic or pessimistic locking strategies

### 4. **Scalability**
   - In-memory storage limits scalability
   - Production system would need:
     - Distributed caching (Redis, Hazelcast)
     - Database indexing for fast searches
     - Pagination for large result sets

### 5. **User Experience**
   - Console interface is simple but functional
   - Production system would include:
     - Web-based UI or mobile app
     - Input validation with immediate feedback
     - Search filters (price, airline, duration)
     - Reservation modification and cancellation

### 6. **Business Rules**
   - Additional features for production:
     - Seat selection (aisle, window, middle)
     - Multiple passenger booking
     - Payment processing
     - Email confirmations
     - Cancellation policies
     - Frequent flyer programs

## Testing

The project includes comprehensive unit tests with the following coverage:

- **FlightService**: 20+ test cases covering all methods and edge cases
- **Flight Model**: Tests for creation, setters/getters, and utility methods
- **Reservation Model**: Tests for creation and data integrity

### Test Execution

All tests can be run with:

```bash
mvn test
```

Individual test classes can be run with:

```bash
mvn test -Dtest=FlightServiceTest
mvn test -Dtest=FlightTest
mvn test -Dtest=ReservationTest
```

## Code Quality

- **Java Best Practices**: Follows Java naming conventions and coding standards
- **Documentation**: Comprehensive JavaDoc comments for public methods
- **Error Handling**: Proper exception handling with meaningful messages
- **Code Organization**: Clear package structure separating models and services
- **Maintainability**: Clean, readable code with single responsibility principle

## Future Enhancements

Potential improvements for a production system:

1. **Database Integration**: Replace in-memory storage with persistent database
2. **REST API**: Expose services via REST endpoints
3. **Authentication**: User authentication and authorization
4. **Payment Integration**: Payment gateway integration
5. **Notification System**: Email/SMS confirmations
6. **Admin Panel**: Flight management interface
7. **Reporting**: Booking analytics and reports
8. **Multi-tenancy**: Support for multiple airlines

## License

This project is created for educational and evaluation purposes.

## Author

Developed as part of a Java Engineering exercise demonstrating:
- Object-oriented programming principles
- Service layer architecture
- Unit testing best practices
- Code organization and maintainability

