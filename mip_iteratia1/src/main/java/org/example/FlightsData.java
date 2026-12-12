package org.example;

import org.example.enumClasses.Stare;
import org.example.flights.ComercialFlight;
import org.example.flights.Flight;
import org.example.repository.CrudRepository;
import org.example.repository.InMemoryRepository;

import javafx.beans.Observable;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public class FlightsData {
    private final ObservableList<Flight> m_flights = FXCollections.observableArrayList(
            flight -> new Observable[]{flight.stateProperty(), flight.gateProperty(), flight.hourProperty()});
    private final List<BoardingPass> m_tickets = new ArrayList<>();
    private CrudRepository<Flight, String> flightRepository = new InMemoryRepository<>(Flight::getIdFlight);
    private CrudRepository<Persoana, Long> personRepository = new InMemoryRepository<>(Persoana::cnp);

    public List<Flight> filterFlights(Predicate<Flight> condition) {
        return FlightCatalog.filter(m_flights, condition);
    }

    public boolean addFlight(Flight flight) {
        if (flightRepository.existsById(flight.getIdFlight())) {
            return false;
        }
        flightRepository.save(flight);
        m_flights.add(flight);
        return true;
    }

    public ObservableList<Flight> getFlights() {
        return m_flights;
    }

    public List<Flight> getFlightsCopy() {
        return Collections.unmodifiableList(m_flights);
    }

    public List<BoardingPass> getTickets() {
        return Collections.unmodifiableList(m_tickets);
    }

    public Optional<Flight> findFlight(String idFlight) {
        return flightRepository.findById(idFlight);
    }

    public Optional<Persoana> findPerson(long cnp) {
        return personRepository.findById(cnp);
    }

    public void createTicket(String flightId, int seat, int pack, Persoana person) {
        createTicket(new BoardingPass(flightId, seat, pack, person));
    }

    public String validateTicket(BoardingPass ticket) {
        if (ticket.pack() < 0) {
            return "Numarul de bagaje nu poate fi negativ";
        }
        Optional<Flight> found = flightRepository.findById(ticket.idFlight());
        if (found.isEmpty()) {
            return "Zborul introdus nu exista!";
        }
        Flight flight = found.get();
        if (flight instanceof ComercialFlight comercialFlight) {
            if (!comercialFlight.getState().allowsOperations()) {
                return "Zborul este " + comercialFlight.getState() + ", nu se mai pot cumpara bilete";
            }
            if (comercialFlight.getLocuriLibere() <= 0) {
                return "Zborul este plin";
            }
            if (ticket.seat() < 1 || ticket.seat() > comercialFlight.getMaxCapacity()) {
                return "Locul trebuie sa fie intre 1 si " + comercialFlight.getMaxCapacity();
            }
            for (BoardingPass existing : m_tickets) {
                if (existing.idFlight().equals(ticket.idFlight())) {
                    if (existing.seat() == ticket.seat()) {
                        return "Locul " + ticket.seat() + " este deja ocupat";
                    }
                    if (existing.persoana().cnp() == ticket.persoana().cnp()) {
                        return "Pasagerul are deja bilet pe acest zbor";
                    }
                }
            }
            return null;
        }
        return "Biletele se emit doar pentru zboruri comerciale";
    }

    public void createTicket(BoardingPass ticket) {
        String error = validateTicket(ticket);
        if (error != null) {
            System.out.println("[EROARE] " + error);
            return;
        }
        ComercialFlight flight = (ComercialFlight) flightRepository.findById(ticket.idFlight()).get();
        flight.addPerson(ticket.persoana());
        personRepository.save(ticket.persoana());
        m_tickets.add(ticket);
        System.out.println("[SUCCES] Pasager înregistrat cu succes pe zborul " + ticket.idFlight());
    }

    public void modifyFlightElements(String idFlight, String change, int option) {
        Optional<Flight> found = flightRepository.findById(idFlight);
        if (found.isEmpty()) {
            System.out.println("[EROARE] Zborul introdus nu exista!");
            return;
        }
        Flight flight = found.get();
        switch (option) {
            case 1 -> flight.setGate(change);
            case 2 -> flight.setHour(Double.parseDouble(change));
            case 3 -> flight.setState(Stare.valueOf(change.toUpperCase()));
        }
    }

    public void restore(List<Flight> flights, List<BoardingPass> tickets) {
        flightRepository = new InMemoryRepository<>(Flight::getIdFlight);
        personRepository = new InMemoryRepository<>(Persoana::cnp);
        m_tickets.clear();
        m_tickets.addAll(tickets);
        flights.forEach(flightRepository::save);
        tickets.forEach(ticket -> personRepository.save(ticket.persoana()));
        m_flights.setAll(flights);
    }
}
