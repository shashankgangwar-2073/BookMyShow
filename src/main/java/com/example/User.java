package com.example;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class User {
    UUID userId;
    String username;
    String encryptedPassword;
    List<Booking> bookingList;
    boolean isAdmin;

    public User(String username, String encryptedPassword, boolean isAdmin){
        userId = UUID.randomUUID();
        this.username = username;
        this.encryptedPassword = encryptedPassword;
        this.isAdmin = isAdmin;
        bookingList = new ArrayList<>();
    }
}
