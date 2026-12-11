package org.example;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;


public class FlightsData {
    private final List<Flight> m_flights = new ArrayList<>();
    private final List<BoardingPass> m_tickets = new ArrayList<>();

    public List<Flight> filterFlights(Predicate<Flight> condition) {
        return m_flights.stream()
                .filter(condition) 
                .collect(Collectors.toList());
    }

    void addFlight(Flight flight) {
        m_flights.add(flight);
    }

    public List<Flight> getFlights() {
        return m_flights;
    }
    public List<Flight> getFlightsCopy(){
        return Collections.unmodifiableList(m_flights);
    }

    public Void createTicket(String flightId, int seat, int pack, Persoana person) {
        for (var flight : m_flights) {
            if (flight.getIdFlight().equals(flightId)) {
                if (flight instanceof ComercialFlight comercialFlight) {
                    if(comercialFlight.canAddPassenger()){
                        comercialFlight.addPerson(person);
                        System.out.println("[SUCCES] Pasager înregistrat cu succes pe zborul " + flightId);
                        m_tickets.add(new BoardingPass(flightId, seat, pack, person));
                        return null;
                    }
                }
            }
        }
        System.out.println("[EROARE] Zborul introdus nu exista!");
        return null;
    }

    public void modifyFlightElements(String idFlight,String change,int option){
        for (var flight : m_flights)
            if (flight.getIdFlight().equals(idFlight)) {
                switch(option){
                    case 1 -> flight.setGate(change);
                    case 2 -> flight.setHour(Double.parseDouble(change));
                    case 3 -> flight.setState(Stare.valueOf(change.toUpperCase()));
                }
                return;
            }
        System.out.println("[EROARE] Zborul introdus nu exista!");
    }

}

