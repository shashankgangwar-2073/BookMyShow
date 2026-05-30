package com.example;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Screen {
    List<Seat> seatLayout;

    public Screen(Map<SeatType, Integer> seatMap){
        seatLayout = new ArrayList<>();
        int seatId =0;
        for(Map.Entry<SeatType, Integer> entry : seatMap.entrySet()){
            for(int i=0;i< entry.getValue();i++){
                Seat s = new Seat(seatId,entry.getKey());
                seatLayout.add(s);
                seatId++;
            }
        }
    }
}
