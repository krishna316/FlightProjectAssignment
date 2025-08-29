package com.indigi.flightfinder.dto;

import java.util.List;

public class FlightRouteResponse {
    private String type; // DIRECT, ONE_STOP, MULTI_STOP
    private List<Flight> flights;
    private double totalPrice;
    private String totalDuration; // e.g., "6h 15m"

    public FlightRouteResponse(String type, List<Flight> flights, double totalPrice, String totalDuration) {
        this.type = type;
        this.flights = flights;
        this.totalPrice = totalPrice;
        this.totalDuration = totalDuration;
    }

    public String getType() { return type; }
    public List<Flight> getFlights() { return flights; }
    public double getTotalPrice() { return totalPrice; }
    public String getTotalDuration() { return totalDuration; }
}
