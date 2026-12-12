package org.example;

import org.example.enumClasses.FlightType;
import org.example.enumClasses.Stare;
import org.example.flights.ComercialFlight;
import org.example.flights.Flight;

import java.util.List;
import java.util.function.Predicate;

public class PublicDisplayImpl implements PublicDisplayApplication {
    private final FlightsData sharedData;

    public PublicDisplayImpl(FlightsData sharedData) {
        this.sharedData = sharedData;
    }

    @Override
    public void showFlightsBoard(List<Flight> filteredFlights) {
        System.out.println("\n--- PANOU PUBLIC AEROPORT ---");
        for (Flight f : filteredFlights) {
            {
                System.out.println("Zbor: " + f.getIdFlight() + " | Destinație: " + f.getDestination()
                +"| ora: "+ f.getHour());
            }
            System.out.println("-----------------------------");
        }
    }

    @Override
    public List<Flight> filterCriteria(String destination, double Hour, Stare state, FlightType type) {
        Predicate<Flight> filter = f -> f instanceof ComercialFlight;
        if(destination != null && !destination.isBlank()){
            filter=filter.and(f-> f.getDestination().equalsIgnoreCase(destination));
        }
        if(Hour!=-1){
            filter=filter.and(f-> f.getHour() >= Hour && f.getHour() <= Hour + 2);
        }
        if(state!=null){
            filter=filter.and(f-> f.getState()==state);
        }
        if(type!=null){
            filter=filter.and(f-> type.matches(f));
        }
        return sharedData.filterFlights(filter);
    };

    public void createTicket(String flightId, int seat, int pack, Persoana person){
         sharedData.createTicket(flightId,seat,pack,person);
    }

}
