package org.example.enumClasses;

import org.example.flights.CargoFlight;
import org.example.flights.ComercialFlight;
import org.example.flights.EmergencyFlight;
import org.example.flights.Flight;

public enum FlightType {
    COMERCIAL,
    CARGO,
    URGENTA;

    public boolean matches(Flight flight) {
        return switch (this) {
            case COMERCIAL -> flight instanceof ComercialFlight;
            case CARGO -> flight instanceof CargoFlight;
            case URGENTA -> flight instanceof EmergencyFlight;
        };
    }
}
