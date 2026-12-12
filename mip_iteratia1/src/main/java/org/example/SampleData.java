package org.example;

import org.example.flights.CargoFlight;
import org.example.flights.ComercialFlight;
import org.example.flights.EmergencyFlight;

public class SampleData {
    public static void load(FlightsData data) {
        GroundContolAplication groundApp = new GroundControlImpl(data);
        PublicDisplayApplication publicApp = new PublicDisplayImpl(data);

        groundApp.addNewFlight(new ComercialFlight("ro1223", "miami", "A1", 12.30, 200));
        groundApp.addNewFlight(new ComercialFlight("ro12553", "miam", "A2", 13.30, 200));
        groundApp.addNewFlight(new ComercialFlight("ro13", "mimi", "A3", 15.30, 200));
        groundApp.addNewFlight(new ComercialFlight("ro223", "mami", "A4", 16.30, 200));
        groundApp.addNewFlight(new ComercialFlight("ro122", "iami", "A5", 17.30, 200));
        groundApp.addNewFlight(new ComercialFlight("ro451", "miami", "B1", 14.00, 150));
        groundApp.addNewFlight(new ComercialFlight("lh210", "berlin", "B2", 13.00, 180));
        groundApp.addNewFlight(new ComercialFlight("lh211", "berlin", "B3", 18.00, 180));
        groundApp.addNewFlight(new EmergencyFlight("em001", "viena", "C1", 13.15, "medical", 5));
        groundApp.addNewFlight(new CargoFlight("ro1283", "iami", "A7", 19.30, 200, 200, 100));

        publicApp.createTicket("ro1223", 1, 2, new Persoana(1000001, "Popescu", "Ion", "roman"));
        publicApp.createTicket("ro1223", 2, 3, new Persoana(1000002, "Ionescu", "Maria", "roman"));
    }
}
