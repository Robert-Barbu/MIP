package org.example.flights;


final public class EmergencyFlight extends Flight {
    private static final long serialVersionUID = 1L;
    private final String reason;
    private final int grade;

    public EmergencyFlight(String idFlight, String destination, String gate, double hour, String reason, int grade) {
        super(idFlight, destination, gate, hour);
        this.grade = grade;
        this.reason = reason;
    }

    public String getReason() {
        return reason;
    }

    public int getGrade() {
        return grade;
    }
}
