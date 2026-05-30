package com.example;

public class WalletPaymentStrategy implements PaymentStrategy{
    @Override
    public void pay(int amount){
        System.out.println("Successfuly paid rs "+amount+" using Wallet");
    }
}
