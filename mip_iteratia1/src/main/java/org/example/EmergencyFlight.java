package org.example;

final public class EmergencyFlight extends Flight {
    String reason;
    int grade;

    public EmergencyFlight(String idFlight, String destination, String gate, double hour,String reason, int grade) {
        super(idFlight, destination, gate, hour);
        this.grade=grade;
        this.reason=reason;
    }
}
