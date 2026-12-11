package org.example;



public class Main {
    static void main() {
        FlightsData CentralData= new FlightsData();

        GroundContolAplication groundApp = new GroundControlImpl(CentralData);
        PublicDisplayApplication publicApp = new PublicDisplayImpl(CentralData);

        groundApp.addNewFlight(new ComercialFlight("ro1223","miami","A1",
                12.30,200));
        groundApp.addNewFlight(new ComercialFlight("ro12553","miam","A2",
                13.30,200));
        groundApp.addNewFlight(new ComercialFlight("ro13","mimi","A3",
                15.30,200));
        groundApp.addNewFlight(new ComercialFlight("ro223","mami","A4",
                16.30,200));
        groundApp.addNewFlight(new ComercialFlight("ro122","iami","A5",
                17.30,200));
        groundApp.addNewFlight(new CargoFlight("ro1283","iami","A7",
                19.30,200 , 200,100));
        groundApp.showFlights(groundApp.filterCriteria("",15.3,null));
        Persoana marian = new Persoana(123443213,"Poescu","Marian","roman");

        publicApp.createTicket("ro125ro653",23,2,marian);
        publicApp.createTicket("ro12553",23,2,marian);

        publicApp.showFlightsBoard(publicApp.filterCriteria("",15.3,null));

        groundApp.modifyFlight();
        }
    }
