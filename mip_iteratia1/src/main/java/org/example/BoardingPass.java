package org.example;

public record BoardingPass(String idFlight,int seat,int pack,Persoana persoana,boolean priority) {
    public BoardingPass(String flightId, int seat, int pack, Persoana person) {
        this(flightId, seat, pack, person, pack > 2);}
}
