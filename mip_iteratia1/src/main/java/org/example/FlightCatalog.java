package org.example;

import org.example.enumClasses.Stare;
import org.example.flights.CargoFlight;
import org.example.flights.ComercialFlight;
import org.example.flights.EmergencyFlight;
import org.example.flights.Flight;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

public class FlightCatalog {

    public static List<Flight> filter(List<Flight> flights, Predicate<Flight> condition) {
        List<Flight> result = new ArrayList<>();
        for (Flight flight : flights) {
            if (condition.test(flight)) {
                result.add(flight);
            }
        }
        return result;
    }

    public static void forEach(List<Flight> flights, Consumer<Flight> action) {
        for (Flight flight : flights) {
            action.accept(flight);
        }
    }

    public static <R> List<R> map(List<Flight> flights, Function<Flight, R> mapper) {
        List<R> result = new ArrayList<>();
        for (Flight flight : flights) {
            result.add(mapper.apply(flight));
        }
        return result;
    }

    public static Predicate<Flight> destinationIs(String destination) {
        return f -> f.getDestination().equalsIgnoreCase(destination);
    }

    public static Predicate<Flight> stateIs(Stare state) {
        return f -> f.getState() == state;
    }

    public static Predicate<Flight> isCommercial() {
        return f -> f instanceof ComercialFlight;
    }

    public static Predicate<Flight> isCargo() {
        return f -> f instanceof CargoFlight;
    }

    public static Predicate<Flight> isEmergency() {
        return f -> f instanceof EmergencyFlight;
    }

    public static Predicate<Flight> departsWithin(double fromHour, double hours) {
        return f -> f.getHour() >= fromHour && f.getHour() <= fromHour + hours;
    }
}
