package com.example;

public class UpiPaymentStrategy implements PaymentStrategy{
    @Override
    public void pay(int amount){
        System.out.println("Successfuly paid rs "+amount+" using UPI");
    }
}
