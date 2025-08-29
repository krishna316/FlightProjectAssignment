package com.indigi.flightfinder.dto;

import java.time.LocalDate;
import java.util.List;

public class FlightSearchRequest {
    private String source;
    private String destination;
    private LocalDate dateOfJourney;

    // Options
    private Integer maxStops;          // default 2
    private Integer minLayoverMinutes; // default 45
    private Integer maxLayoverHours;   // default 6
    private String sortBy;             // PRICE | DURATION (default PRICE)
    private List<String> includeAirlines; // optional allow-list (e.g., ["IndiGo","Vistara"])

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }

    public LocalDate getDateOfJourney() { return dateOfJourney; }
    public void setDateOfJourney(LocalDate dateOfJourney) { this.dateOfJourney = dateOfJourney; }

    public Integer getMaxStops() { return maxStops; }
    public void setMaxStops(Integer maxStops) { this.maxStops = maxStops; }

    public Integer getMinLayoverMinutes() { return minLayoverMinutes; }
    public void setMinLayoverMinutes(Integer minLayoverMinutes) { this.minLayoverMinutes = minLayoverMinutes; }

    public Integer getMaxLayoverHours() { return maxLayoverHours; }
    public void setMaxLayoverHours(Integer maxLayoverHours) { this.maxLayoverHours = maxLayoverHours; }

    public String getSortBy() { return sortBy; }
    public void setSortBy(String sortBy) { this.sortBy = sortBy; }

    public List<String> getIncludeAirlines() { return includeAirlines; }
    public void setIncludeAirlines(List<String> includeAirlines) { this.includeAirlines = includeAirlines; }
}
