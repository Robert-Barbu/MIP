package org.example;


import org.example.enumClasses.FlightType;
import org.example.enumClasses.Stare;
import org.example.flights.Flight;

import java.util.List;
import java.util.Scanner;
import java.util.function.Predicate;

public class GroundControlImpl implements GroundContolAplication {
    private final FlightsData sharedData;
    public GroundControlImpl(FlightsData sharedData) {
        this.sharedData = sharedData;
    }
    @Override
    public void addNewFlight(Flight flight) {
        if (sharedData.addFlight(flight)) {
            System.out.println("[DISPECERAT] S-a adugat zborul: " + flight.getIdFlight());
        } else {
            System.out.println("[EROARE] Exista deja un zbor cu id-ul: " + flight.getIdFlight());
        }
    }


    @Override
    public void showFlights(List<Flight> filterCriteria) {
        System.out.println("Zboruri: ");
        for(var a:filterCriteria) {
            System.out.println(a.getIdFlight());
        }
    }

    @Override
    public void modifyFlight() {
        String id,change;
        int option;
        Scanner cin = new Scanner(System.in);
        System.out.println("Selecteaza zbor ul: ");
        showFlights(sharedData.getFlightsCopy());
        id = cin.nextLine();
        System.out.println("Selecteaza ce modifici: |1 Gate | 2 Ora| 3 Status |");
            option = Integer.parseInt(cin.nextLine());
        System.out.println("Scrie noua modificare: ");
        change = cin.nextLine();
        if(id.isBlank()||change.isBlank()) {
            System.out.println("Unul sau mai multe campuri sunt vide!");
            return;
        }
        sharedData.modifyFlightElements(id,change,option);
    }
    @Override
    public List<Flight> filterCriteria(String destination, double Hour, Stare state, FlightType type) {
        Predicate<Flight> filter = f -> true;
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

}
