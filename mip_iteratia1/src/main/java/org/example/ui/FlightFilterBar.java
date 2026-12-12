package org.example.ui;

import org.example.enumClasses.FlightType;
import org.example.enumClasses.Stare;
import org.example.flights.Flight;

import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import java.util.List;

public class FlightFilterBar extends HBox {
    public interface CriteriaFilter {
        List<Flight> filter(String destination, double hour, Stare state, FlightType type);
    }

    private final ObservableList<Flight> shownFlights = FXCollections.observableArrayList();
    private final CriteriaFilter criteriaFilter;
    private final ComboBox<String> typeBox;
    private final ComboBox<String> stateBox;
    private final TextField destinationField = new TextField();
    private final TextField hourField = new TextField();

    public FlightFilterBar(ObservableList<Flight> allFlights, CriteriaFilter criteriaFilter, boolean showType) {
        super(8);
        this.criteriaFilter = criteriaFilter;

        typeBox = new ComboBox<>(FXCollections.observableArrayList("Toate", "Comerciale", "Cargo", "Urgenta"));
        typeBox.setValue("Toate");

        ObservableList<String> states = FXCollections.observableArrayList("Toate");
        for (Stare state : Stare.values()) {
            states.add(state.name());
        }
        stateBox = new ComboBox<>(states);
        stateBox.setValue("Toate");

        destinationField.setPromptText("Destinatie");
        hourField.setPromptText("ex 14.30");
        hourField.setPrefWidth(80);

        typeBox.valueProperty().addListener((observable, previous, value) -> applyFilter());
        stateBox.valueProperty().addListener((observable, previous, value) -> applyFilter());
        destinationField.textProperty().addListener((observable, previous, value) -> applyFilter());
        hourField.textProperty().addListener((observable, previous, value) -> applyFilter());
        allFlights.addListener((ListChangeListener.Change<? extends Flight> change) -> applyFilter());

        if (showType) {
            getChildren().addAll(new Label("Tip:"), typeBox);
        }
        getChildren().addAll(new Label("Stare:"), stateBox,
                new Label("Destinatie:"), destinationField,
                new Label("Ora (urmatoarele 2 ore):"), hourField);
        setPadding(new Insets(10));

        applyFilter();
    }

    public ObservableList<Flight> getShownFlights() {
        return shownFlights;
    }

    private void applyFilter() {
        String destination = destinationField.getText().trim();

        double hour = -1;
        try {
            if (!hourField.getText().isBlank()) {
                hour = Double.parseDouble(hourField.getText().trim());
            }
        } catch (NumberFormatException e) {
            hour = -1;
        }

        Stare state = null;
        if (!stateBox.getValue().equals("Toate")) {
            state = Stare.valueOf(stateBox.getValue());
        }

        FlightType type = null;
        if (typeBox.getValue().equals("Comerciale")) {
            type = FlightType.COMERCIAL;
        } else if (typeBox.getValue().equals("Cargo")) {
            type = FlightType.CARGO;
        } else if (typeBox.getValue().equals("Urgenta")) {
            type = FlightType.URGENTA;
        }

        List<Flight> result = criteriaFilter.filter(destination, hour, state, type);

        if (!shownFlights.equals(result)) {
            shownFlights.setAll(result);
        }
    }
}
