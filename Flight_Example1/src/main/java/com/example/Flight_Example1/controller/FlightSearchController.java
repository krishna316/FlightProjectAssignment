package com.indigi.flightfinder.controller;

import com.indigi.flightfinder.dto.FlightRouteResponse;
import com.indigi.flightfinder.dto.FlightSearchRequest;
import com.indigi.flightfinder.service.FlightSearchService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/flights")
public class FlightSearchController {

    private final FlightSearchService flightSearchService;

    public FlightSearchController(FlightSearchService flightSearchService) {
        this.flightSearchService = flightSearchService;
    }

    @PostMapping("/search")
    public List<FlightRouteResponse> searchFlights(@RequestBody FlightSearchRequest request) {
        return flightSearchService.findFlights(request);
    }
}
