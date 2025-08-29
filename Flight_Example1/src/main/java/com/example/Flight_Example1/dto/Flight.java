package com.indigi.flightfinder.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public class Flight {
    private String flightNumber;
    private String airline;
    private String source;
    private String destination;
    private LocalTime departureTime;
    private LocalTime arrivalTime;
    private double price;
    private LocalDate dateOfJourney;

    public Flight(String flightNumber, String airline, String source, String destination,
                  LocalTime departureTime, LocalTime arrivalTime, double price, LocalDate dateOfJourney) {
        this.flightNumber = flightNumber;
        this.airline = airline;
        this.source = source;
        this.destination = destination;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.price = price;
        this.dateOfJourney = dateOfJourney;
    }

    public String getFlightNumber() { return flightNumber; }
    public String getAirline() { return airline; }
    public String getSource() { return source; }
    public String getDestination() { return destination; }
    public LocalTime getDepartureTime() { return departureTime; }
    public LocalTime getArrivalTime() { return arrivalTime; }
    public double getPrice() { return price; }
    public LocalDate getDateOfJourney() { return dateOfJourney; }
}
