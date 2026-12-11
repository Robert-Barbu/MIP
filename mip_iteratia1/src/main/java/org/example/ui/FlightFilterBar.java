package org.example.ui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import org.example.Flight;
import org.example.FlightCatalog;
import org.example.Stare;

import java.util.function.Predicate;

public class FlightFilterBar extends HBox {
    private final FilteredList<Flight> flights;
    private final ComboBox<String> typeBox;
    private final ComboBox<String> stateBox;
    private final TextField destinationField = new TextField();

    public FlightFilterBar(FilteredList<Flight> flights) {
        super(8);
        this.flights = flights;

        typeBox = new ComboBox<>(FXCollections.observableArrayList("Toate", "Comerciale", "Cargo", "Urgenta"));
        typeBox.setValue("Toate");

        ObservableList<String> states = FXCollections.observableArrayList("Toate");
        for (Stare state : Stare.values()) {
            states.add(state.name());
        }
        stateBox = new ComboBox<>(states);
        stateBox.setValue("Toate");

        destinationField.setPromptText("Destinatie");

        typeBox.valueProperty().addListener((observable, previous, value) -> applyFilter());
        stateBox.valueProperty().addListener((observable, previous, value) -> applyFilter());
        destinationField.textProperty().addListener((observable, previous, value) -> applyFilter());

        getChildren().addAll(new Label("Tip:"), typeBox, new Label("Stare:"), stateBox,
                new Label("Destinatie:"), destinationField);
        setPadding(new Insets(10));
    }

    private void applyFilter() {
        Predicate<Flight> filter = f -> true;

        String type = typeBox.getValue();
        if (type.equals("Comerciale")) {
            filter = filter.and(FlightCatalog.isCommercial());
        } else if (type.equals("Cargo")) {
            filter = filter.and(FlightCatalog.isCargo());
        } else if (type.equals("Urgenta")) {
            filter = filter.and(FlightCatalog.isEmergency());
        }

        String state = stateBox.getValue();
        if (!state.equals("Toate")) {
            filter = filter.and(FlightCatalog.stateIs(Stare.valueOf(state)));
        }

        String destination = destinationField.getText().trim();
        if (!destination.isEmpty()) {
            filter = filter.and(FlightCatalog.destinationContains(destination));
        }

        flights.setPredicate(filter);
    }
}
