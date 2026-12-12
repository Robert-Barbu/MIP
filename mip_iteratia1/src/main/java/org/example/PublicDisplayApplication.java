package org.example;

import org.example.enumClasses.FlightType;
import org.example.enumClasses.Stare;
import org.example.flights.Flight;

import java.util.List;

public interface PublicDisplayApplication {
    void showFlightsBoard(List<Flight> filteredFlights);
    List<Flight> filterCriteria(String destination, double Hour, Stare state, FlightType type);
    public void createTicket(String flightId, int seat, int pack, Persoana person);
}
