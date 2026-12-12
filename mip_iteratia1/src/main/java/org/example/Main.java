package org.example;

import org.example.enumClasses.Clasa;
import org.example.enumClasses.Stare;
import org.example.flights.CargoFlight;
import org.example.flights.ComercialFlight;
import org.example.flights.EmergencyFlight;
import org.example.flights.Flight;
import org.example.io.StorageService;
import org.example.repository.CrudRepository;
import org.example.repository.InMemoryRepository;
import org.example.service.BoardingGateService;
import org.example.service.analytics.AirportAnalyticsService;
import org.example.service.simulation.FlightSimulationEngine;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;

public class Main {
    static void main() throws Exception {
        FlightsData centralData = new FlightsData();

        GroundContolAplication groundApp = new GroundControlImpl(centralData);
        PublicDisplayApplication publicApp = new PublicDisplayImpl(centralData);

        SampleData.load(centralData);
        groundApp.showFlights(groundApp.filterCriteria("", 15.3, null, null));

        Persoana marian = new Persoana(123443213, "Poescu", "Marian", "roman");
        publicApp.createTicket("ro125ro653", 23, 2, marian);
        publicApp.createTicket("ro12553", 23, 2, marian);
        publicApp.showFlightsBoard(publicApp.filterCriteria("", 15.3, null, null));

        demoDomainRules();
        demoFunctionalCatalog(centralData);
        demoTaxRules();
        demoRepositories(centralData);
        demoBoardingQueue();
        demoSimulationAndStorage(centralData);
    }

    private static void demoDomainRules() {
        System.out.println("\n--- REGULI DE DOMENIU ---");
        FlightsData data = new FlightsData();
        ComercialFlight small = new ComercialFlight("ro900", "viena", "C1", 10.00, 1);
        data.addFlight(small);

        data.createTicket("ro900", 1, 1, person(11, "Primul"));
        data.createTicket("ro900", 2, 1, person(12, "AlDoilea"));

        small.setState(Stare.ANULAT);
        data.createTicket("ro900", 3, 1, person(13, "Al3lea"));
        small.setGate("Z1");
        System.out.println("Poarta ramane: " + small.getGate());

        try {
            small.getPersoane().add(person(14, "Intrus"));
        } catch (UnsupportedOperationException e) {
            System.out.println("Lista pasagerilor nu poate fi modificata din exterior");
        }
    }

    private static void demoFunctionalCatalog(FlightsData data) {
        System.out.println("\n--- CATALOG FUNCTIONAL ---");
        data.findFlight("ro451").ifPresent(flight -> flight.setState(Stare.IMBARCARE));
        List<Flight> flights = data.getFlights();

        Predicate<Flight> toMiami = FlightCatalog.destinationIs("miami");
        Predicate<Flight> boarding = FlightCatalog.stateIs(Stare.IMBARCARE);
        Predicate<Flight> emergency = FlightCatalog.isEmergency();
        Predicate<Flight> commercial = FlightCatalog.isCommercial();

        List<Flight> boardingToMiamiOrEmergency = FlightCatalog.filter(flights, toMiami.and(boarding).or(emergency));
        List<Flight> commercialNotToMiami = FlightCatalog.filter(flights, commercial.and(toMiami.negate()));

        FlightCatalog.forEach(boardingToMiamiOrEmergency, flight ->
                System.out.println(flight.getIdFlight() + " -> " + flight.getDestination() + " [" + flight.getState() + "]"));
        System.out.println(FlightCatalog.map(commercialNotToMiami, Flight::getIdFlight));
    }

    private static void demoTaxRules() {
        System.out.println("\n--- TAXE SI PRIORITATI ---");
        AirportTaxService taxService = new AirportTaxService();
        Persoana traveler = person(21, "Taxa");
        BoardingPass fourBags = new BoardingPass("ro1", 5, 4, traveler);
        BoardingPass oneBag = new BoardingPass("ro1", 6, 1, traveler);

        ComercialFlight normal = new ComercialFlight("ro1", "viena", "A1", 10.0, 100);
        ComercialFlight delayed = new ComercialFlight("ro2", "viena", "A2", 10.0, 100);
        delayed.setState(Stare.INTARZIERE);
        delayed.setTimpIntarziere(90);
        CargoFlight lightCargo = new CargoFlight("ro3", "iami", "A3", 11.0, 100, 50, 50);
        CargoFlight heavyCargo = new CargoFlight("ro4", "iami", "A4", 11.0, 100, 50, 90);
        EmergencyFlight emergencyFlight = new EmergencyFlight("em2", "viena", "A5", 9.0, "medical", 5);

        for (Flight flight : List.of(normal, delayed, lightCargo, heavyCargo, emergencyFlight)) {
            System.out.println(flight.getIdFlight() + " | taxa: " + taxService.calculateFee(flight, fourBags)
                    + " | prioritate: " + taxService.calculatePriority(flight, fourBags));
        }
        System.out.println("Bilet fara optiuni, zbor comercial: " + taxService.calculatePriority(normal, oneBag));
    }

    private static void demoRepositories(FlightsData data) {
        System.out.println("\n--- REPOZITORII ---");
        CrudRepository<Flight, String> flights = new InMemoryRepository<>(Flight::getIdFlight);
        CrudRepository<Persoana, Long> passengers = new InMemoryRepository<>(Persoana::cnp);

        data.getFlights().forEach(flights::save);
        passengers.save(new Persoana(1000001, "Popescu", "Ion", "roman"));

        System.out.println("Destinatie ro1223: " + flights.findById("ro1223").map(Flight::getDestination).orElse("negasit"));
        System.out.println("Exista xx999: " + flights.existsById("xx999"));
        System.out.println("Pasager 1000001: " + passengers.findById(1000001L).map(Persoana::nume).orElse("negasit"));
        flights.deleteById("ro13");
        System.out.println("Zboruri ramase: " + flights.findAll().size());
    }

    private static void demoBoardingQueue() {
        System.out.println("\n--- COADA DE IMBARCARE ---");
        List<BoardingPass> passes = new ArrayList<>(List.of(
                new BoardingPass("ro1223", 31, 1, person(1, "Economy"), Clasa.ECONOMY, false),
                new BoardingPass("ro1223", 12, 3, person(2, "BagajPrioritar"), Clasa.ECONOMY, false),
                new BoardingPass("ro1223", 2, 1, person(3, "Business"), Clasa.BUSINESS, false),
                new BoardingPass("ro1223", 40, 1, person(4, "Asistenta"), Clasa.ECONOMY, true),
                new BoardingPass("ro1223", 25, 4, person(5, "BagajPrioritar2"), Clasa.ECONOMY, false),
                new BoardingPass("ro1223", 1, 1, person(6, "First"), Clasa.FIRST, false),
                new BoardingPass("ro1223", 33, 2, person(7, "Economy2"), Clasa.ECONOMY, false)));
        Collections.shuffle(passes);

        BoardingGateService gate = new BoardingGateService();
        passes.forEach(gate::addToQueue);

        while (!gate.isEmpty()) {
            gate.boardNext().ifPresent(pass -> System.out.println(
                    pass.persoana().nume() + " | loc " + pass.seat() + " | " + pass.clasa()
                            + " | bagaj prioritar: " + pass.priority() + " | asistenta: " + pass.assistance()));
        }
    }

    private static Persoana person(long cnp, String name) {
        return new Persoana(cnp, name, "Test", "roman");
    }

    private static void demoSimulationAndStorage(FlightsData data) throws Exception {
        System.out.println("\n--- SIMULARE ---");
        FlightSimulationEngine engine = new FlightSimulationEngine(data, 690);
        for (int i = 0; i < 12; i++) {
            engine.tick();
        }
        System.out.println("Ceas simulat: " + engine.clockTextProperty().get());
        for (Flight flight : data.getFlights()) {
            System.out.println(flight.getIdFlight() + " -> " + flight.getState());
        }

        AirportAnalyticsService analytics = new AirportAnalyticsService(data);
        System.out.println("\n--- RAPORT ---");
        System.out.println(analytics.buildReport());

        StorageService storage = new StorageService(data);
        Path snapshot = Path.of("aerosync_snapshot.dat");
        storage.saveSnapshot(snapshot);

        Flight first = data.getFlights().get(0);
        System.out.println("Stare salvata: " + first.getState());
        first.setState(Stare.ANULAT);
        System.out.println("Stare modificata: " + data.getFlights().get(0).getState());

        storage.loadSnapshot(snapshot);
        System.out.println("Stare restaurata: " + data.getFlights().get(0).getState());

        Path csv = Path.of("aerosync_flights.csv");
        storage.exportCsv(csv);
        Files.readAllLines(csv).forEach(System.out::println);
    }
}
