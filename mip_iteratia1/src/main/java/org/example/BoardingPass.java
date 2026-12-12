package org.example;

import org.example.enumClasses.Clasa;

import java.io.Serializable;

public record BoardingPass(String idFlight, int seat, int pack, Persoana persoana,
                           boolean priority, Clasa clasa, boolean assistance) implements Serializable {

    public BoardingPass(String flightId, int seat, int pack, Persoana person) {
        this(flightId, seat, pack, person, Clasa.ECONOMY, false);
    }

    public BoardingPass(String flightId, int seat, int pack, Persoana person, Clasa clasa, boolean assistance) {
        this(flightId, seat, pack, person, pack > 2, clasa, assistance);
    }
}
