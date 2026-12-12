package org.example;

import org.example.enumClasses.FlightType;
import org.example.enumClasses.Stare;
import org.example.flights.Flight;

import java.util.List;

public interface GroundContolAplication {
    void addNewFlight (Flight flight);
    void showFlights(List<Flight> filterCriteria);
    void modifyFlight();
    public List<Flight> filterCriteria(String destination, double Hour, Stare state, FlightType type);
}
