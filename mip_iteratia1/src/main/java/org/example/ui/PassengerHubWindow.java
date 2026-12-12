package org.example.ui;

import org.example.AirportTaxService;
import org.example.BoardingPass;
import org.example.FlightsData;
import org.example.Persoana;
import org.example.PublicDisplayApplication;
import org.example.PublicDisplayImpl;
import org.example.enumClasses.Clasa;
import org.example.flights.ComercialFlight;
import org.example.flights.Flight;

import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class PassengerHubWindow {
    private final FlightsData data;
    private final AirportTaxService taxService = new AirportTaxService();
    private final TableView<Flight> table;
    private final FlightFilterBar filterBar;

    private final Label flightLabel = new Label();
    private final Label destinationLabel = new Label();
    private final Label hourLabel = new Label();
    private final Label gateLabel = new Label();
    private final Label stateLabel = new Label();
    private final Label delayLabel = new Label();
    private final Label seatsLabel = new Label();

    private final TextField cnpField = new TextField();
    private final TextField lastNameField = new TextField();
    private final TextField firstNameField = new TextField();
    private final TextField citizenshipField = new TextField();
    private final TextField seatField = new TextField();
    private final TextField bagsField = new TextField();
    private final ComboBox<Clasa> classBox = new ComboBox<>(FXCollections.observableArrayList(Clasa.values()));
    private final CheckBox assistanceBox = new CheckBox("Asistenta speciala");
    private final Label statusLabel = new Label();

    public PassengerHubWindow(FlightsData data) {
        this.data = data;
        PublicDisplayApplication publicApp = new PublicDisplayImpl(data);
        this.filterBar = new FlightFilterBar(data.getFlights(), publicApp::filterCriteria, false);
        this.table = FlightTable.create(filterBar.getShownFlights());
    }

    public void show(Stage stage) {
        table.getSelectionModel().selectedItemProperty()
                .addListener((observable, previous, selected) -> showDetails(selected));
        clearDetails();

        VBox sidePanel = new VBox(10, new Label("Detalii zbor"), flightLabel, destinationLabel,
                hourLabel, gateLabel, stateLabel, delayLabel, seatsLabel,
                new Separator(), new Label("Cumpara bilet"), createPurchaseForm(), createBuyButton(), statusLabel);
        sidePanel.setPadding(new Insets(12));
        sidePanel.setPrefWidth(320);
        statusLabel.setWrapText(true);

        BorderPane root = new BorderPane();
        root.setTop(filterBar);
        root.setCenter(table);
        root.setRight(sidePanel);

        stage.setTitle("AeroSync - Panou Pasageri");
        stage.setScene(new Scene(root, 1050, 720));
        stage.show();
    }

    private GridPane createPurchaseForm() {
        classBox.setValue(Clasa.ECONOMY);

        GridPane form = new GridPane();
        form.setHgap(8);
        form.setVgap(8);
        addRow(form, 0, "CNP", cnpField);
        addRow(form, 1, "Nume", lastNameField);
        addRow(form, 2, "Prenume", firstNameField);
        addRow(form, 3, "Cetatenie", citizenshipField);
        addRow(form, 4, "Loc", seatField);
        addRow(form, 5, "Nr. bagaje", bagsField);
        addRow(form, 6, "Clasa", classBox);
        form.add(assistanceBox, 1, 7);
        return form;
    }

    private Button createBuyButton() {
        Button buyButton = new Button("Cumpara bilet");
        buyButton.disableProperty().bind(
                table.getSelectionModel().selectedItemProperty().isNull()
                        .or(cnpField.textProperty().isEmpty())
                        .or(lastNameField.textProperty().isEmpty())
                        .or(firstNameField.textProperty().isEmpty())
                        .or(citizenshipField.textProperty().isEmpty())
                        .or(seatField.textProperty().isEmpty())
                        .or(bagsField.textProperty().isEmpty()));
        buyButton.setOnAction(event -> buyTicket());
        return buyButton;
    }

    private void addRow(GridPane grid, int row, String labelText, Control field) {
        grid.add(new Label(labelText), 0, row);
        grid.add(field, 1, row);
    }

    private void buyTicket() {
        Flight flight = table.getSelectionModel().getSelectedItem();
        try {
            long cnp = Long.parseLong(cnpField.getText().trim());
            int seat = Integer.parseInt(seatField.getText().trim());
            int bags = Integer.parseInt(bagsField.getText().trim());
            Persoana person = new Persoana(cnp, lastNameField.getText().trim(),
                    firstNameField.getText().trim(), citizenshipField.getText().trim());
            BoardingPass ticket = new BoardingPass(flight.getIdFlight(), seat, bags, person,
                    classBox.getValue(), assistanceBox.isSelected());

            String error = data.validateTicket(ticket);
            if (error != null) {
                statusLabel.setText(error);
                return;
            }
            data.createTicket(ticket);
            statusLabel.setText("Bilet cumparat pe zborul " + flight.getIdFlight()
                    + ", locul " + seat
                    + ". Taxa bagaje: " + taxService.calculateFee(flight, ticket) + " RON"
                    + ". Prioritate la imbarcare: " + taxService.calculatePriority(flight, ticket));
            clearPurchaseForm();
        } catch (NumberFormatException e) {
            statusLabel.setText("CNP-ul, locul si numarul de bagaje trebuie sa fie numere");
        } catch (IllegalArgumentException e) {
            statusLabel.setText(e.getMessage());
        }
    }

    private void clearPurchaseForm() {
        cnpField.clear();
        lastNameField.clear();
        firstNameField.clear();
        citizenshipField.clear();
        seatField.clear();
        bagsField.clear();
        classBox.setValue(Clasa.ECONOMY);
        assistanceBox.setSelected(false);
    }

    private void showDetails(Flight flight) {
        clearDetails();
        if (flight == null) {
            return;
        }
        flightLabel.setText("Zbor " + flight.getIdFlight());
        destinationLabel.setText("Destinatie: " + flight.getDestination());
        hourLabel.textProperty().bind(Bindings.format("Ora: %.2f", flight.hourProperty()));
        gateLabel.textProperty().bind(Bindings.concat("Poarta: ", flight.gateProperty()));
        stateLabel.textProperty().bind(Bindings.concat("Stare: ", flight.stateProperty()));
        if (flight instanceof ComercialFlight commercial) {
            delayLabel.textProperty().bind(Bindings.concat("Intarziere: ", commercial.timpIntarziereProperty(), " min"));
            seatsLabel.textProperty().bind(Bindings.concat("Locuri libere: ", commercial.locuriLibereProperty()));
        }
    }

    private void clearDetails() {
        Label[] labels = {flightLabel, destinationLabel, hourLabel, gateLabel, stateLabel, delayLabel, seatsLabel};
        for (Label label : labels) {
            label.textProperty().unbind();
            label.setText("");
        }
        flightLabel.setText("Selecteaza un zbor");
    }
}
