package org.example.service.analytics;

import org.example.ComercialFlight;
import org.example.Flight;
import org.example.FlightsData;
import org.example.Stare;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class AirportAnalyticsService {
    private final FlightsData data;

    public AirportAnalyticsService(FlightsData data) {
        this.data = data;
    }

    private Stream<ComercialFlight> comercialFlights() {
        return data.getFlights().stream()
                .filter(f -> f instanceof ComercialFlight)
                .map(f -> (ComercialFlight) f);
    }

    public Map<String, Double> averageDelayPerAirline() {
        return comercialFlights().collect(
                Collectors.groupingBy(f -> f.getAirline(),
                        Collectors.averagingInt(f -> f.getTimpIntarziere())));
    }

    public int totalPassengersOnActiveFlights() {
        return comercialFlights()
                .filter(f -> f.getState().allowsOperations())
                .collect(Collectors.summingInt(f -> f.getPersoane().size()));
    }

    public Map<Stare, Long> flightsByState() {
        return data.getFlights().stream()
                .collect(Collectors.groupingBy(f -> f.getState(), Collectors.counting()));
    }

    public List<String> topDestinations(int limit) {
        Map<String, Long> counts = data.getFlights().stream()
                .filter(f -> f.getState() == Stare.PROGRAMAT)
                .collect(Collectors.groupingBy(f -> f.getDestination(), Collectors.counting()));
        return counts.entrySet().stream()
                .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                .limit(limit)
                .map(entry -> entry.getKey() + " (" + entry.getValue() + ")")
                .collect(Collectors.toList());
    }

    public String buildReport() {
        String report = "Zboruri pe stari: " + flightsByState() + "\n";
        report += "Intarziere medie pe companie: " + averageDelayPerAirline() + "\n";
        report += "Pasageri pe zboruri comerciale active: " + totalPassengersOnActiveFlights() + "\n";
        report += "Top 3 destinatii programate: " + topDestinations(3) + "\n";
        return report;
    }
}
