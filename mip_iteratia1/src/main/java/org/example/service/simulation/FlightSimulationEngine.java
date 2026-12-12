package org.example.service.simulation;

import javafx.application.Platform;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import org.example.flights.ComercialFlight;
import org.example.flights.Flight;
import org.example.FlightsData;
import org.example.enumClasses.Stare;

import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class FlightSimulationEngine {
    private final FlightsData data;
    private final Random random = new Random();
    private final StringProperty clockText = new SimpleStringProperty();
    private final BooleanProperty running = new SimpleBooleanProperty(false);
    private ScheduledExecutorService scheduler;
    private int clock;

    public FlightSimulationEngine(FlightsData data, int startMinute) {
        this.data = data;
        this.clock = startMinute;
        clockText.set(formatClock());
    }

    public StringProperty clockTextProperty() {
        return clockText;
    }

    public BooleanProperty runningProperty() {
        return running;
    }

    public void start() {
        if (scheduler != null) {
            return;
        }
        scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(() -> Platform.runLater(() -> tick()), 1, 1, TimeUnit.SECONDS);
        running.set(true);
    }

    public void stop() {
        if (scheduler == null) {
            return;
        }
        scheduler.shutdownNow();
        scheduler = null;
        running.set(false);
    }

    public void tick() {
        clock = clock + 5;
        clockText.set(formatClock());
        for (Flight flight : data.getFlights()) {
            update(flight);
        }
    }

    private void update(Flight flight) {
        if (!flight.getState().allowsOperations()) {
            return;
        }
        int delay = 0;
        if (flight instanceof ComercialFlight commercial) {
            delay = commercial.getTimpIntarziere();
            if (flight.getState() == Stare.PROGRAMAT && random.nextInt(20) == 0) {
                commercial.setTimpIntarziere(delay + 90);
                commercial.setState(Stare.INTARZIERE);
                return;
            }
        }
        int departure = flight.getMinuteOfDay() + delay;
        if (clock >= departure) {
            flight.setState(Stare.DECOLAT);
        } else if (clock >= departure - 40) {
            flight.setState(Stare.IMBARCARE);
        }
    }

    private String formatClock() {
        return String.format("%02d:%02d", (clock / 60) % 24, clock % 60);
    }
}
