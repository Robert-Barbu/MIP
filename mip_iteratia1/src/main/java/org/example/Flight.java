package org.example;

public abstract sealed class Flight permits
        ComercialFlight, CargoFlight,EmergencyFlight{
    private final String idFlight;
    private final String destination;
    private  String gate;
    private  double hour;
    private Stare state;


    public Flight(String idFlight, String destination, String gate, double hour) {
        this.idFlight = idFlight;
        this.destination = destination;
        this.gate = gate;
        this.hour = hour;
        state=Stare.PROGRAMAT;
    }

    public String getIdFlight() {
        return idFlight;
    }

    public String getDestination() {
        return destination;
    }

    public String getGate() {
        return gate;
    }

    public double getHour() {
        return hour;
    }

    public void setHour(double hour) {
        this.hour = hour;
    }

    public void setGate(String gate) {
        this.gate = gate;
    }

    public Stare getState() {
        return state;
    }

    public void setState(Stare state) {
        this.state = state;
    }
}
