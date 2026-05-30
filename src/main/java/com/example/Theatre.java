package com.example;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Theatre {
    UserService userService;
    List<Screen> screens;
    List<Show> shows;

    public Theatre(){
        userService = new UserService();
        screens= new ArrayList<>();
        shows = new ArrayList<>();
    }

    public Screen addScreen(String jwt, Map<SeatType, Integer> seatMap){
        if(!userService.authenticateAdmin(jwt)){
            return null;
        }
        Screen screen = new Screen(seatMap);
        screens.add(screen);
        return screen;
    }

    public Show addShow(String jwt, String showId, Screen screen, int st, int et, Map<SeatType, Integer> p){
        if(!userService.authenticateAdmin(jwt)){
            return null;
        }
        Show show = new Show(showId, screen, st, et, p);
        shows.add(show);
        return show;
    }
}
