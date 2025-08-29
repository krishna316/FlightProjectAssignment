package com.indigi.flightfinder.service;

import com.indigi.flightfinder.dto.Flight;
import com.indigi.flightfinder.dto.FlightRouteResponse;
import com.indigi.flightfinder.dto.FlightSearchRequest;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class FlightSearchService {

    private final List<Flight> flights = new ArrayList<>();

    public FlightSearchService() {
        // Seed realistic in-memory flights for a sample date
        LocalDate day = LocalDate.of(2025, 9, 2);

        flights.add(new Flight("6E101", "IndiGo", "PUNE", "DEL", LocalTime.of(8, 0), LocalTime.of(10, 0), 4500, day));
        flights.add(new Flight("AI202", "Air India", "DEL", "CCU", LocalTime.of(12, 0), LocalTime.of(14, 30), 5500, day));
        flights.add(new Flight("6E303", "IndiGo", "PUNE", "CCU", LocalTime.of(7, 30), LocalTime.of(10, 30), 7000, day));
        flights.add(new Flight("UK404", "Vistara", "PUNE", "HYD", LocalTime.of(9, 0), LocalTime.of(10, 30), 3000, day));
        flights.add(new Flight("6E505", "IndiGo", "HYD", "CCU", LocalTime.of(12, 0), LocalTime.of(14, 30), 4800, day));
        flights.add(new Flight("SG111", "SpiceJet", "DEL", "BLR", LocalTime.of(12, 30), LocalTime.of(14, 45), 4200, day));
        flights.add(new Flight("SG222", "SpiceJet", "BLR", "CCU", LocalTime.of(16, 0), LocalTime.of(18, 45), 5300, day));
        flights.add(new Flight("G8123", "GoFirst", "PUNE", "BOM", LocalTime.of(6, 15), LocalTime.of(7, 15), 2200, day));
        flights.add(new Flight("G8456", "GoFirst", "BOM", "CCU", LocalTime.of(9, 0), LocalTime.of(11, 45), 6200, day));
        flights.add(new Flight("AI909", "Air India", "DEL", "BOM", LocalTime.of(11, 30), LocalTime.of(13, 15), 3900, day));
        flights.add(new Flight("AI910", "Air India", "BOM", "CCU", LocalTime.of(15, 0), LocalTime.of(17, 45), 6100, day));
    }

    public List<FlightRouteResponse> findFlights(FlightSearchRequest req) {
        String src = req.getSource().toUpperCase(Locale.ROOT);
        String dst = req.getDestination().toUpperCase(Locale.ROOT);
        LocalDate doj = req.getDateOfJourney();

        int maxStops = Optional.ofNullable(req.getMaxStops()).orElse(2);
        int minLayMins = Optional.ofNullable(req.getMinLayoverMinutes()).orElse(45);
        int maxLayHours = Optional.ofNullable(req.getMaxLayoverHours()).orElse(6);
        String sortBy = Optional.ofNullable(req.getSortBy()).orElse("PRICE").toUpperCase(Locale.ROOT);
        Set<String> allowAirlines = req.getIncludeAirlines() == null ? null :
                req.getIncludeAirlines().stream().map(a -> a.toUpperCase(Locale.ROOT)).collect(Collectors.toSet());

        // Filter by date and optional airline allow-list
        List<Flight> dayFlights = flights.stream()
                .filter(f -> f.getDateOfJourney().equals(doj))
                .filter(f -> allowAirlines == null || allowAirlines.contains(f.getAirline().toUpperCase(Locale.ROOT)))
                .toList();

        // Index by source for fast expansion
        Map<String, List<Flight>> bySource = dayFlights.stream()
                .collect(Collectors.groupingBy(f -> f.getSource().toUpperCase(Locale.ROOT)));

        List<List<Flight>> paths = new ArrayList<>();
        Deque<Flight> stack = new ArrayDeque<>();

        // Seed with flights that depart from src
        for (Flight f : bySource.getOrDefault(src, Collections.emptyList())) {
            if (canStartFrom(f, src)) {
                dfs(f, dst, maxStops, minLayMins, maxLayHours, bySource, stack, paths);
            }
        }

        // Transform to responses
        List<FlightRouteResponse> responses = paths.stream()
                .map(route -> {
                    double price = route.stream().mapToDouble(Flight::getPrice).sum();
                    String type = switch (route.size()) {
                        case 1 -> "DIRECT";
                        case 2 -> "ONE_STOP";
                        default -> "MULTI_STOP";
                    };
                    String duration = formatDuration(route.get(0).getDepartureTime(),
                            route.get(route.size() - 1).getArrivalTime());
                    return new FlightRouteResponse(type, route, price, duration);
                })
                .collect(Collectors.toList());

        // Sorting
        if ("DURATION".equals(sortBy)) {
            responses.sort(Comparator.comparingLong(r -> parseMinutes(r.getTotalDuration())));
        } else { // PRICE default
            responses.sort(Comparator.comparingDouble(FlightRouteResponse::getTotalPrice));
        }

        return responses;
    }

    private void dfs(Flight current, String dst, int maxStops, int minLayMins, int maxLayHours,
                     Map<String, List<Flight>> bySource, Deque<Flight> stack, List<List<Flight>> out) {

        // Prevent cycles: avoid revisiting an airport already in stack path
        if (stack.stream().anyMatch(f -> f.getSource().equalsIgnoreCase(current.getDestination()))) {
            return;
        }

        stack.addLast(current);

        // If we reached destination, record
        if (current.getDestination().equalsIgnoreCase(dst)) {
            out.add(new ArrayList<>(stack));
            stack.removeLast();
            return;
        }

        // Stops used so far = flights - 1
        int usedStops = stack.size() - 1;
        if (usedStops > maxStops) {
            stack.removeLast();
            return;
        }

        // Expand to next legs from current destination
        List<Flight> nextOptions = bySource.getOrDefault(current.getDestination().toUpperCase(Locale.ROOT),
                Collections.emptyList());

        for (Flight next : nextOptions) {
            if (isLayoverValid(current.getArrivalTime(), next.getDepartureTime(), minLayMins, maxLayHours)) {
                dfs(next, dst, maxStops, minLayMins, maxLayHours, bySource, stack, out);
            }
        }

        stack.removeLast();
    }

    private boolean canStartFrom(Flight f, String src) {
        return f.getSource().equalsIgnoreCase(src);
    }

    private boolean isLayoverValid(LocalTime arrive, LocalTime depart, int minMins, int maxHours) {
        if (!depart.isAfter(arrive)) return false;
        long mins = Duration.between(arrive, depart).toMinutes();
        return mins >= minMins && mins <= maxHours * 60L;
    }

    private String formatDuration(LocalTime start, LocalTime end) {
        long mins = Duration.between(start, end).toMinutes();
        long h = mins / 60;
        long m = mins % 60;
        return h + "h " + m + "m";
    }

    private long parseMinutes(String duration) {
        // "6h 15m" -> 375
        String[] parts = duration.replace("m","").split("h ");
        long h = Long.parseLong(parts[0]);
        long m = Long.parseLong(parts[1].trim());
        return h * 60 + m;
    }
}
