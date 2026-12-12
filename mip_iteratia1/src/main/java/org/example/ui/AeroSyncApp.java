package org.example.ui;

import org.example.FlightsData;
import org.example.SampleData;
import org.example.service.simulation.FlightSimulationEngine;

import javafx.application.Application;
import javafx.stage.Stage;

public class AeroSyncApp extends Application {
    private FlightSimulationEngine engine;

    @Override
    public void start(Stage staffStage) {
        FlightsData data = new FlightsData();
        SampleData.load(data);
        engine = new FlightSimulationEngine(data, 690);

        new StaffConsoleWindow(data, engine).show(staffStage);
        new PassengerHubWindow(data).show(new Stage());
    }

    @Override
    public void stop() {
        engine.stop();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
