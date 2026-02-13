package com.smartbus.passengerapp;

public class BusModel {
    private String busNumber;
    private String routeName;
    private int availableSeats; // <--- This holds the calculated number

    public BusModel(String busNumber, String routeName, int availableSeats) {
        this.busNumber = busNumber;
        this.routeName = routeName;
        this.availableSeats = availableSeats;
    }

    public String getBusNumber() { return busNumber; }
    public String getRouteName() { return routeName; }
    public int getAvailableSeats() { return availableSeats; }
}