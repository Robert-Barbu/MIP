package org.example.flights;

import org.example.enumClasses.Stare;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

public abstract sealed class Flight implements Serializable permits
        ComercialFlight, CargoFlight, EmergencyFlight {
    private static final long serialVersionUID = 1L;

    private final String idFlight;
    private final String destination;
    private transient StringProperty gate;
    private transient DoubleProperty hour;
    private transient ObjectProperty<Stare> state;

    public Flight(String idFlight, String destination, String gate, double hour) {
        this.idFlight = idFlight;
        this.destination = destination;
        initProperties(gate, hour, Stare.PROGRAMAT);
    }

    private void initProperties(String gate, double hour, Stare state) {
        this.gate = new SimpleStringProperty(gate);
        this.hour = new SimpleDoubleProperty(hour);
        this.state = new SimpleObjectProperty<>(state);
    }

    public String getIdFlight() {
        return idFlight;
    }

    public String getDestination() {
        return destination;
    }

    public String getAirline() {
        return idFlight.substring(0, 2).toUpperCase();
    }

    public String getGate() {
        return gate.get();
    }

    public void setGate(String gate) {
        if (!getState().allowsOperations()) {
            System.out.println("[EROARE] Poarta nu poate fi schimbata: zborul este " + getState());
            return;
        }
        this.gate.set(gate);
    }

    public StringProperty gateProperty() {
        return gate;
    }

    public double getHour() {
        return hour.get();
    }

    public void setHour(double hour) {
        this.hour.set(hour);
    }

    public DoubleProperty hourProperty() {
        return hour;
    }

    public int getMinuteOfDay() {
        int hours = (int) getHour();
        int minutes = (int) Math.round((getHour() - hours) * 100);
        return hours * 60 + minutes;
    }

    public Stare getState() {
        return state.get();
    }

    public void setState(Stare state) {
        this.state.set(state);
    }

    public ObjectProperty<Stare> stateProperty() {
        return state;
    }

    private void writeObject(ObjectOutputStream out) throws IOException {
        out.defaultWriteObject();
        out.writeObject(getGate());
        out.writeDouble(getHour());
        out.writeObject(getState());
    }

    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        String savedGate = (String) in.readObject();
        double savedHour = in.readDouble();
        Stare savedState = (Stare) in.readObject();
        initProperties(savedGate, savedHour, savedState);
    }
}
