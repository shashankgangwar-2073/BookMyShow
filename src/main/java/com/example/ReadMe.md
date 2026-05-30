# BookMyShow (BMS) - Movie Ticket Booking System

This project is a simplified version of a Movie Ticket Booking System (like BookMyShow), demonstrating core functionalities using basic Java concurrency and Object-Oriented principles.

## Complete Flow

1. **User Authentication & Management**
   - Users can sign up and are managed by the `UserService`.
   - `UserService` handles JWT-like token generation and authentication.
   - Admin users have special privileges to add screens and shows.

2. **Theatre & Show Management**
   - The `Theatre` class manages multiple `Screen`s and `Show`s.
   - An admin uses their token to create a `Screen` containing multiple `Seat`s of various types (Silver, Gold, Recliner).
   - An admin adds a `Show` to a `Screen`. A show maintains a map of `ShowSeat`s, which adds state (Available, Blocked, Booked) and dynamic pricing to physical `Seat`s.

3. **Booking & Concurrency Control**
   - Users initiate a booking by selecting a list of seat IDs for a specific show.
   - `BookingService` calls the `SeatLockingService` to temporarily block/lock the seats for the user.
   - The `SeatLockingService` ensures thread-safe locking using synchronization on the `ShowSeat` object, avoiding race conditions if multiple users attempt to book the exact same seat simultaneously.
   - If seat locking is successful, a `Booking` is created in the `CREATED` state.

4. **Payment & Confirmation**
   - The user proceeds to pay via a specific `PaymentStrategy` (UPI, Wallet, etc.).
   - `PaymentService` processes the payment.
   - Upon successful payment, `BookingService` confirms the booking, changing the seat statuses to `BOOKED`.
   - If payment fails, or if an error occurs, the locked seats are rolled back to the `AVAILABLE` state.

---

## Block Diagram (Class Architecture)

```mermaid
classDiagram
    class Main {
        +main(args)
    }
    class User {
        +UUID userId
        +String username
        +boolean isAdmin
        +List~Booking~ bookingList
    }
    class UserService {
        +signup()
        +login()
        +authenticateAndGetUser()
        +authenticateAdmin()
    }
    class Theatre {
        +List~Screen~ screens
        +List~Show~ shows
        +addScreen()
        +addShow()
    }
    class Screen {
        +List~Seat~ seatLayout
    }
    class Show {
        +String showId
        +int startTime
        +int endTime
        +Map~Integer, ShowSeat~ seatsMap
    }
    class Seat {
        +int seatId
        +SeatType type
    }
    class ShowSeat {
        +Seat seat
        +int price
        +Status status
        +User lockedByUser
        +lockSeat()
        +unLockSeat()
        +bookSeat()
    }
    class Booking {
        +String id
        +User user
        +Show show
        +int price
        +List~ShowSeat~ seats
        +BookingStatus status
    }
    class BookingService {
        +createBooking()
        +confirmBooking()
        +cancelBooking()
    }
    class SeatLockingService {
        +lockSeats()
        +rollback()
    }
    class PaymentService {
        +processPayment()
    }
    class PaymentStrategy {
        <<interface>>
        +pay(amount)
    }

    Main --> UserService
    Main --> Theatre
    Main --> BookingService
    Theatre --> Screen
    Theatre --> Show
    Screen "1" *-- "many" Seat
    Show "1" *-- "many" ShowSeat
    ShowSeat --> Seat
    Booking "1" o-- "many" ShowSeat
    BookingService --> SeatLockingService
    BookingService --> PaymentService
    PaymentService --> PaymentStrategy
```

---

## Sequence Diagram (Booking Flow)

The following sequence diagram outlines the process of creating and confirming a booking:

```mermaid
sequenceDiagram
    actor User
    participant BookingService
    participant SeatLockingService
    participant ShowSeat
    participant PaymentService
    participant PaymentStrategy
    
    User->>BookingService: createBooking(user, show, seatIds)
    activate BookingService
    BookingService->>SeatLockingService: lockSeats(user, show, seatIds)
    activate SeatLockingService
    
    loop For each Seat
        SeatLockingService->>ShowSeat: lockSeat(user)
        activate ShowSeat
        ShowSeat-->>SeatLockingService: return success
        deactivate ShowSeat
    end
    
    SeatLockingService-->>BookingService: return true (seats locked)
    deactivate SeatLockingService
    BookingService->>BookingService: create Booking object
    BookingService-->>User: return Booking (Status: CREATED)
    deactivate BookingService
    
    User->>BookingService: confirmBooking(booking, paymentStrategy)
    activate BookingService
    BookingService->>PaymentService: processPayment(booking, paymentStrategy)
    activate PaymentService
    PaymentService->>PaymentStrategy: pay(amount)
    activate PaymentStrategy
    PaymentStrategy-->>PaymentService: payment success
    deactivate PaymentStrategy
    PaymentService-->>BookingService: return true
    deactivate PaymentService
    
    loop For each Seat
        BookingService->>ShowSeat: bookSeat(user)
        activate ShowSeat
        ShowSeat-->>BookingService: return success
        deactivate ShowSeat
    end
    
    BookingService->>BookingService: update Booking status to SUCCESS
    BookingService-->>User: return true (Booking Confirmed)
    deactivate BookingService
```

## Running the Application

To test the multi-threading and concurrency control logic:
1. Open `Main.java`.
2. Run the `main` method.
3. The `ExecutorService` submits two conflicting booking tasks simultaneously to demonstrate lock acquisition logic.
