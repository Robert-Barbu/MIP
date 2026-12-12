package org.example.io;

import org.example.BoardingPass;
import org.example.FlightsData;
import org.example.flights.ComercialFlight;
import org.example.flights.Flight;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class StorageService {
    private final FlightsData data;

    public StorageService(FlightsData data) {
        this.data = data;
    }

    public void saveSnapshot(Path file) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(file))) {
            out.writeInt(data.getFlights().size());
            for (Flight flight : data.getFlights()) {
                out.writeObject(flight);
            }
            out.writeInt(data.getTickets().size());
            for (BoardingPass ticket : data.getTickets()) {
                out.writeObject(ticket);
            }
        }
    }

    public void loadSnapshot(Path file) throws IOException, ClassNotFoundException {
        List<Flight> flights = new ArrayList<>();
        List<BoardingPass> tickets = new ArrayList<>();
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(file))) {
            int flightCount = in.readInt();
            for (int i = 0; i < flightCount; i++) {
                flights.add((Flight) in.readObject());
            }
            int ticketCount = in.readInt();
            for (int i = 0; i < ticketCount; i++) {
                tickets.add((BoardingPass) in.readObject());
            }
        }
        data.restore(flights, tickets);
    }

    public void exportCsv(Path file) throws IOException {
        List<String> lines = data.getFlights().stream()
                .map(f -> toCsvLine(f))
                .collect(Collectors.toList());
        try (BufferedWriter writer = Files.newBufferedWriter(file)) {
            writer.write("id,companie,destinatie,poarta,ora,stare,intarziere_minute,pasageri");
            writer.newLine();
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        }
    }

    private String toCsvLine(Flight flight) {
        int delay = 0;
        int passengers = 0;
        if (flight instanceof ComercialFlight commercial) {
            delay = commercial.getTimpIntarziere();
            passengers = commercial.getPersoane().size();
        }
        return flight.getIdFlight() + "," + flight.getAirline() + "," + flight.getDestination() + ","
                + flight.getGate() + "," + flight.getHour() + "," + flight.getState() + ","
                + delay + "," + passengers;
    }
}
