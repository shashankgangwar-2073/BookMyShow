package com.example;

import java.util.ArrayList;
import java.util.List;

public class BookingService {
    PaymentService paymentService;
    SeatLockingService seatLockingService;
    List<Booking> bookings;
    public BookingService(){
        paymentService = new PaymentService();
        seatLockingService = new SeatLockingService();
        bookings = new ArrayList<>();
    }

    public Booking createBooking(User user, Show show, List<Integer> seatIds){
        boolean lockSeats = seatLockingService.lockSeats(user,show,seatIds);

        if(!lockSeats){
            System.out.println("Seats already locked");
            throw new RuntimeException("Unable to lock seats");
        }

        List<ShowSeat> bookedSeats = new ArrayList<>();
        for(Integer seatId : seatIds){
            ShowSeat seat = show.seatsMap.get(seatId);
            bookedSeats.add(seat);
        }

        Booking booking = new Booking(user, show, bookedSeats);
        bookings.add(booking);
        user.bookingList.add(booking);
        return booking;
    }

    public boolean confirmBooking(Booking booking, PaymentStrategy paymentStrategy){
        boolean payment = paymentService.processPayment(booking, paymentStrategy);

        if(!payment){
            System.out.println("Payment failed");
            booking.status = BookingStatus.FAILED;
            seatLockingService.rollback(booking.seats);
            return false;
        }
        boolean bookingSuccess = true;
        for(ShowSeat seat : booking.seats){
            if(!seat.bookSeat(booking.user)){
                bookingSuccess = false;
                break;
            }
        }
        if(!bookingSuccess){
            System.out.println("Booking failed");
            booking.status = BookingStatus.FAILED;
            seatLockingService.rollback(booking.seats);
            return false;
        }
        booking.status = BookingStatus.SUCCESS;
        System.out.println("Booking Successful");
        return true;
    }

    public void cancelBooking(Booking booking){
        seatLockingService.rollback(booking.seats);
        booking.status = BookingStatus.CANCELLED;
        System.out.println("Booking Cancelled");
    }
}
