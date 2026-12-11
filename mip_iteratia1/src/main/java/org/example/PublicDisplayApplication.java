package org.example;

import java.util.List;

public interface PublicDisplayApplication {
    void showFlightsBoard(List<Flight> filteredFlights);
    List<Flight> filterCriteria(String destination, double Hour, Stare state );
    public void createTicket(String flightId, int seat, int pack, Persoana person);
}
