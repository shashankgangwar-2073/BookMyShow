package com.example;

public class PaymentService{
    public boolean processPayment(Booking booking, PaymentStrategy strategy){
        strategy.pay(booking.price);
        return true;
    }
}
