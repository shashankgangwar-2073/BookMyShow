package com.example;

import java.util.List;
import java.util.UUID;

public class Booking {
    String id;
    User user;
    Show show;
    int price;
    List<ShowSeat> seats;
    BookingStatus status;
    public Booking(User user, Show show, List<ShowSeat> seats){
        this.id = UUID.randomUUID().toString();
        this.user = user;
        this.show = show;
        this.seats = seats;
        this.status = BookingStatus.CREATED;
        int p=0;
        for(ShowSeat seat : seats){
            p+= seat.price;
        }
        this.price = p;
    }

}
