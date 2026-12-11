package org.example;


public class AirportTaxService {
    public double calculateFee(Flight flight, BoardingPass ticket) {
        return switch (flight) {
            case ComercialFlight c when c.getState() == Stare.INTARZIERE && c.getTimpIntarziere() > 60 -> {
                System.out.println("Taxa bagaj restituita");
                yield 0.0;
            }
            case ComercialFlight c -> {
                int extraBags = Math.max(0, ticket.pack() - 2);
                yield extraBags * 100.0;
            }


            case CargoFlight cg when (cg.percentage()) > 80 -> {
                double CargoTax = 500.0;
                double WeightTax = 300.0;
                yield CargoTax + WeightTax;
            }

            case CargoFlight cg -> 500.0;

            case EmergencyFlight u -> 0.0;
        };

    }
}