package com.example;

import java.util.HashMap;
import java.util.Map;

public class Show {
    String showId;
    Screen screen;
    int startTime;
    int endTime;
    Map<Integer, ShowSeat> seatsMap;
    public Show(String showId, Screen screen, int st, int et, Map<SeatType, Integer> p){
        this.showId = showId;
        this.screen = screen;
        this.startTime = st;
        this.endTime = et;
        seatsMap = new HashMap<>();
        for(Seat seat: screen.seatLayout) {
            seatsMap.put(seat.seatId, new ShowSeat(seat, p.get(seat.type)));
        }
    }

}
