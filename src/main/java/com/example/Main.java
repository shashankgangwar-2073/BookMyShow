package com.example;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        UserService userService = new UserService();

        String jwt1 = userService.signup("Shashank1","password",true);
        User user1 = userService.authenticateAndGetUser(jwt1);

        String jwt2 = userService.signup("Shashank2","password",false);
        User user2 = userService.authenticateAndGetUser(jwt2);


        Theatre theatre = new Theatre();

        Map<SeatType, Integer> map = new HashMap<>();
        map.put(SeatType.SILVER, 10);
        map.put(SeatType.GOLD, 10);
        map.put(SeatType.RECLINER, 10);
        Screen screen = theatre.addScreen(jwt1,map);

        if(screen == null){
            System.out.println("Screen not created");
            return;
        }

        Map<SeatType, Integer> priceMap = new HashMap<>();
        priceMap.put(SeatType.SILVER, 100);
        priceMap.put(SeatType.GOLD, 120);
        priceMap.put(SeatType.RECLINER, 130);
        Show show = theatre.addShow(jwt1, "show1", screen, 0, 10, priceMap);
        if(show == null){
            System.out.println("Show not created");
            return;
        }

        List<Integer> seatsToBook1 = new ArrayList<>(List.of(1,5,7,9));
        List<Integer> seatsToBook2 = new ArrayList<>(List.of(1, 2,4,6));
        BookingService service = new BookingService();

        Runnable task1 = () -> {
            Booking booking = service.createBooking(user1, show, seatsToBook1);
            PaymentStrategy paymentStrategy = new UpiPaymentStrategy();
            service.confirmBooking(booking,paymentStrategy);
            System.out.println(booking.user.username);
        };

        Runnable task2 = () -> {
            Booking booking = service.createBooking(user2, show, seatsToBook2);
            PaymentStrategy paymentStrategy = new WalletPaymentStrategy();
            service.confirmBooking(booking,paymentStrategy);
            System.out.println(booking.user.username);
        };

        ExecutorService executorService = Executors.newFixedThreadPool(2);
        executorService.submit(task1);
        executorService.submit(task2);
        executorService.shutdown();
    }
}
