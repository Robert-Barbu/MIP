package org.example.flights;


final public class CargoFlight extends Flight {
    private static final long serialVersionUID = 1L;
    private final double maxWeight;
    private final double volume;
    private double currentCapacity;

    public CargoFlight(String idFlight, String destination, String gate, double hour,
                       double maxWeight, double volume, double currentCapacity) {
        super(idFlight, destination, gate, hour);
        this.maxWeight = maxWeight;
        this.volume = volume;
        this.currentCapacity = currentCapacity;
    }

    public double getMaxWeight() {
        return maxWeight;
    }

    public double getVolume() {
        return volume;
    }

    public double getCurrentCapacity() {
        return currentCapacity;
    }

    public double percentage() {
        if (this.maxWeight == 0) {
            return 0.0;
        }
        return (this.currentCapacity / this.maxWeight) * 100.0;
    }
}
