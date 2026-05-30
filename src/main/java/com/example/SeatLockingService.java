package com.example;

import java.util.ArrayList;
import java.util.List;

public class SeatLockingService{
    public boolean lockSeats(User user, Show show, List<Integer> seatIds){
        List<ShowSeat> lockedSeats = new ArrayList<>();
        for(Integer seatId : seatIds){
            ShowSeat seat = show.seatsMap.get(seatId);
            if(seat == null){
                System.out.println("Aborting booking: invalid seatId");
                rollback(lockedSeats);
                return false;
            }
            if(seat.lockSeat(user)){
                lockedSeats.add(seat);
            } else {
                rollback(lockedSeats);
                return false;
            }
        }
        return true;
    }

    public void rollback(List<ShowSeat> lockedSeats){
        for(ShowSeat seat: lockedSeats){
            seat.unLockSeat();
        }
    }
}
