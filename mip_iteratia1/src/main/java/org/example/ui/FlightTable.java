package org.example.ui;

import org.example.enumClasses.Stare;
import org.example.flights.CargoFlight;
import org.example.flights.ComercialFlight;
import org.example.flights.Flight;

import javafx.beans.binding.Bindings;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.ObservableList;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

public class FlightTable {
    public static TableView<Flight> create(ObservableList<Flight> flights) {
        TableView<Flight> table = new TableView<>(flights);

        TableColumn<Flight, String> idColumn = new TableColumn<>("Zbor");
        idColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().getIdFlight()));

        TableColumn<Flight, String> typeColumn = new TableColumn<>("Tip");
        typeColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(typeName(cell.getValue())));

        TableColumn<Flight, String> destinationColumn = new TableColumn<>("Destinatie");
        destinationColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().getDestination()));

        TableColumn<Flight, String> hourColumn = new TableColumn<>("Ora");
        hourColumn.setCellValueFactory(cell -> Bindings.format("%.2f", cell.getValue().hourProperty()));

        TableColumn<Flight, String> gateColumn = new TableColumn<>("Poarta");
        gateColumn.setCellValueFactory(cell -> cell.getValue().gateProperty());

        TableColumn<Flight, Stare> stateColumn = new TableColumn<>("Stare");
        stateColumn.setCellValueFactory(cell -> cell.getValue().stateProperty());

        table.getColumns().add(idColumn);
        table.getColumns().add(typeColumn);
        table.getColumns().add(destinationColumn);
        table.getColumns().add(hourColumn);
        table.getColumns().add(gateColumn);
        table.getColumns().add(stateColumn);
        return table;
    }

    private static String typeName(Flight flight) {
        if (flight instanceof ComercialFlight) {
            return "Comercial";
        }
        if (flight instanceof CargoFlight) {
            return "Cargo";
        }
        return "Urgenta";
    }
}
