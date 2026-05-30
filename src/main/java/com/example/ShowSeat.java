package com.example;

public class ShowSeat{
    Seat seat;
    int price;
    Status status;
    User lockedByUser;
    public ShowSeat(Seat seat, int p){
        this.seat = seat;
        this.price =p;
        status = Status.AVAILABLE;
        lockedByUser = null;
    }

    public synchronized boolean lockSeat(User user){
        if(!this.status.equals(Status.AVAILABLE)){
            return false;
        }
        this.status = Status.BLOCKED;
        this.lockedByUser = user;
        return true;
    }

    public synchronized void unLockSeat(){
        this.status = Status.AVAILABLE;
        this.lockedByUser = null;
    }

    public boolean bookSeat(User user){
        if(!this.status.equals(Status.BLOCKED)){
            return false;
        }
        if(!this.lockedByUser.equals(user)){
            return false;
        }
        this.status = Status.BOOKED;
        return true;
    }

}
