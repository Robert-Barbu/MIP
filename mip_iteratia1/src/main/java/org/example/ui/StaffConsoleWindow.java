package org.example.ui;

import org.example.FlightsData;
import org.example.GroundContolAplication;
import org.example.GroundControlImpl;
import org.example.enumClasses.Stare;
import org.example.flights.CargoFlight;
import org.example.flights.ComercialFlight;
import org.example.flights.EmergencyFlight;
import org.example.flights.Flight;
import org.example.io.StorageService;
import org.example.service.analytics.AirportAnalyticsService;
import org.example.service.simulation.FlightSimulationEngine;

import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.io.IOException;
import java.nio.file.Path;

public class StaffConsoleWindow {
    private final FlightsData data;
    private final FlightSimulationEngine engine;
    private final StorageService storage;
    private final AirportAnalyticsService analytics;

    private final FlightFilterBar filterBar;
    private final TableView<Flight> table;

    private final ComboBox<String> addTypeBox = new ComboBox<>(
            FXCollections.observableArrayList("Comercial", "Cargo", "Urgenta"));
    private final TextField idField = new TextField();
    private final TextField destinationField = new TextField();
    private final TextField newGateField = new TextField();
    private final TextField hourField = new TextField();
    private final Label extra1Label = new Label();
    private final Label extra2Label = new Label();
    private final Label extra3Label = new Label();
    private final TextField extra1Field = new TextField();
    private final TextField extra2Field = new TextField();
    private final TextField extra3Field = new TextField();

    private final TextField editGateField = new TextField();
    private final ComboBox<Stare> stateBox = new ComboBox<>(FXCollections.observableArrayList(Stare.values()));
    private final Label statusLabel = new Label();
    private final TextArea reportArea = new TextArea();

    public StaffConsoleWindow(FlightsData data, FlightSimulationEngine engine) {
        this.data = data;
        this.engine = engine;
        this.storage = new StorageService(data);
        this.analytics = new AirportAnalyticsService(data);

        GroundContolAplication groundApp = new GroundControlImpl(data);
        this.filterBar = new FlightFilterBar(data.getFlights(), groundApp::filterCriteria, true);
        this.table = FlightTable.create(filterBar.getShownFlights());
    }

    public void show(Stage stage) {
        linkSelectionToEditForm();

        BorderPane root = new BorderPane();
        root.setTop(filterBar);
        root.setCenter(table);
        root.setRight(createSidePanel());
        root.setBottom(createBottomPanel());

        stage.setTitle("AeroSync - Consola Personalului");
        stage.setScene(new Scene(root, 1200, 700));
        stage.show();
    }

    private void linkSelectionToEditForm() {
        table.getSelectionModel().selectedItemProperty().addListener((observable, previous, selected) -> {
            if (previous != null) {
                stateBox.valueProperty().unbindBidirectional(previous.stateProperty());
            }
            if (selected == null) {
                editGateField.clear();
                stateBox.setValue(null);
                return;
            }
            editGateField.setText(selected.getGate());
            stateBox.valueProperty().bindBidirectional(selected.stateProperty());
        });
    }

    private VBox createSidePanel() {
        BooleanBinding noSelection = table.getSelectionModel().selectedItemProperty().isNull();

        GridPane newFlightForm = new GridPane();
        newFlightForm.setHgap(8);
        newFlightForm.setVgap(8);
        addRow(newFlightForm, 0, new Label("Tip zbor"), addTypeBox);
        addRow(newFlightForm, 1, new Label("Id zbor"), idField);
        addRow(newFlightForm, 2, new Label("Destinatie"), destinationField);
        addRow(newFlightForm, 3, new Label("Poarta"), newGateField);
        addRow(newFlightForm, 4, new Label("Ora (ex 14.30)"), hourField);
        addRow(newFlightForm, 5, extra1Label, extra1Field);
        addRow(newFlightForm, 6, extra2Label, extra2Field);
        addRow(newFlightForm, 7, extra3Label, extra3Field);

        addTypeBox.valueProperty().addListener((observable, previous, type) -> updateExtraFields(type));
        addTypeBox.setValue("Comercial");

        Button addButton = new Button("Adauga zbor");
        addButton.disableProperty().bind(
                idField.textProperty().isEmpty()
                        .or(destinationField.textProperty().isEmpty())
                        .or(newGateField.textProperty().isEmpty())
                        .or(hourField.textProperty().isEmpty())
                        .or(extra1Field.textProperty().isEmpty()));
        addButton.setOnAction(event -> addFlight());

        GridPane editForm = new GridPane();
        editForm.setHgap(8);
        editForm.setVgap(8);
        addRow(editForm, 0, new Label("Poarta"), editGateField);
        addRow(editForm, 1, new Label("Stare"), stateBox);
        editGateField.disableProperty().bind(noSelection);
        stateBox.disableProperty().bind(noSelection);

        Button gateButton = new Button("Schimba poarta");
        gateButton.disableProperty().bind(noSelection.or(editGateField.textProperty().isEmpty()));
        gateButton.setOnAction(event -> changeGate());

        Button cancelButton = new Button("Anuleaza zborul selectat");
        cancelButton.disableProperty().bind(noSelection);
        cancelButton.setOnAction(event -> table.getSelectionModel().getSelectedItem().setState(Stare.ANULAT));

        VBox panel = new VBox(10,
                new Label("Zbor nou"), newFlightForm, addButton,
                new Separator(),
                new Label("Zbor selectat"), editForm, gateButton, cancelButton);
        panel.setPadding(new Insets(12));
        panel.setPrefWidth(320);
        return panel;
    }

    private VBox createBottomPanel() {
        Label clockLabel = new Label();
        clockLabel.textProperty().bind(Bindings.concat("Ceas simulat: ", engine.clockTextProperty()));

        Button startButton = new Button("Porneste simularea");
        startButton.disableProperty().bind(engine.runningProperty());
        startButton.setOnAction(event -> engine.start());

        Button stopButton = new Button("Opreste simularea");
        stopButton.disableProperty().bind(engine.runningProperty().not());
        stopButton.setOnAction(event -> engine.stop());

        Button saveButton = new Button("Salvare stare");
        saveButton.setOnAction(event -> saveSnapshot());

        Button restoreButton = new Button("Restaurare stare");
        restoreButton.setOnAction(event -> restoreSnapshot());

        Button csvButton = new Button("Export CSV");
        csvButton.setOnAction(event -> exportCsv());

        Button reportButton = new Button("Raport statistic");
        reportButton.setOnAction(event -> reportArea.setText(analytics.buildReport()));

        reportArea.setEditable(false);
        reportArea.setPrefRowCount(5);

        HBox buttons = new HBox(8, clockLabel, startButton, stopButton, saveButton, restoreButton, csvButton, reportButton);
        VBox panel = new VBox(8, buttons, statusLabel, reportArea);
        panel.setPadding(new Insets(10));
        return panel;
    }

    private void addRow(GridPane grid, int row, Label label, Control field) {
        grid.add(label, 0, row);
        grid.add(field, 1, row);
    }

    private void updateExtraFields(String type) {
        if (type.equals("Comercial")) {
            setExtra(extra1Label, extra1Field, "Capacitate");
            setExtra(extra2Label, extra2Field, null);
            setExtra(extra3Label, extra3Field, null);
        } else if (type.equals("Cargo")) {
            setExtra(extra1Label, extra1Field, "Greutate maxima");
            setExtra(extra2Label, extra2Field, "Volum");
            setExtra(extra3Label, extra3Field, "Incarcare curenta");
        } else {
            setExtra(extra1Label, extra1Field, "Motiv");
            setExtra(extra2Label, extra2Field, "Grad prioritate");
            setExtra(extra3Label, extra3Field, null);
        }
    }

    private void setExtra(Label label, TextField field, String text) {
        boolean visible = text != null;
        label.setVisible(visible);
        label.setManaged(visible);
        field.setVisible(visible);
        field.setManaged(visible);
        if (visible) {
            label.setText(text);
        }
        field.clear();
    }

    private void addFlight() {
        try {
            String id = idField.getText().trim();
            String destination = destinationField.getText().trim();
            String gate = newGateField.getText().trim();
            double hour = Double.parseDouble(hourField.getText().trim());
            String type = addTypeBox.getValue();

            Flight flight;
            if (type.equals("Comercial")) {
                int capacity = Integer.parseInt(extra1Field.getText().trim());
                flight = new ComercialFlight(id, destination, gate, hour, capacity);
            } else if (type.equals("Cargo")) {
                double maxWeight = Double.parseDouble(extra1Field.getText().trim());
                double volume = Double.parseDouble(extra2Field.getText().trim());
                double currentCapacity = Double.parseDouble(extra3Field.getText().trim());
                flight = new CargoFlight(id, destination, gate, hour, maxWeight, volume, currentCapacity);
            } else {
                int grade = Integer.parseInt(extra2Field.getText().trim());
                flight = new EmergencyFlight(id, destination, gate, hour, extra1Field.getText().trim(), grade);
            }

            if (data.addFlight(flight)) {
                statusLabel.setText("Zbor adaugat: " + id);
                idField.clear();
                destinationField.clear();
                newGateField.clear();
                hourField.clear();
                extra1Field.clear();
                extra2Field.clear();
                extra3Field.clear();
            } else {
                statusLabel.setText("Exista deja un zbor cu id-ul " + id);
            }
        } catch (NumberFormatException e) {
            statusLabel.setText("Completeaza campurile numerice cu numere");
        }
    }

    private void changeGate() {
        Flight flight = table.getSelectionModel().getSelectedItem();
        String newGate = editGateField.getText().trim();
        flight.setGate(newGate);
        if (flight.getGate().equals(newGate)) {
            statusLabel.setText("Poarta schimbata la " + newGate);
        } else {
            statusLabel.setText("Poarta nu poate fi schimbata: zborul este " + flight.getState());
        }
    }

    private void saveSnapshot() {
        try {
            storage.saveSnapshot(Path.of("aerosync_snapshot.dat"));
            statusLabel.setText("Stare salvata in aerosync_snapshot.dat");
        } catch (IOException e) {
            statusLabel.setText("Eroare la salvare: " + e.getMessage());
        }
    }

    private void restoreSnapshot() {
        try {
            storage.loadSnapshot(Path.of("aerosync_snapshot.dat"));
            statusLabel.setText("Stare restaurata din aerosync_snapshot.dat");
        } catch (IOException | ClassNotFoundException e) {
            statusLabel.setText("Eroare la restaurare: " + e.getMessage());
        }
    }

    private void exportCsv() {
        try {
            storage.exportCsv(Path.of("aerosync_flights.csv"));
            statusLabel.setText("Raport exportat in aerosync_flights.csv");
        } catch (IOException e) {
            statusLabel.setText("Eroare la export: " + e.getMessage());
        }
    }
}
