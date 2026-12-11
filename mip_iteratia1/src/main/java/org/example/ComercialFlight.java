package org.example;

import java.util.ArrayList;
import java.util.List;

 final public class ComercialFlight extends Flight {
    private final int  maxCapacity;
    private final List<Persoana> persoane;
    private int timpIntarziere;

     public ComercialFlight(String idFlight, String destination, String gate, double hour,
                            int maxCapacity) {
         super(idFlight, destination, gate, hour);
         this.maxCapacity = maxCapacity;
         persoane=new ArrayList<Persoana>(maxCapacity);
         timpIntarziere=0;
     }

     public int getMaxCapacity() {
         return maxCapacity;
     }

     public List<Persoana> getPersoane() {
         return persoane;
     }

     public void addPerson(Persoana persoana) {
         persoane.add(persoana);
     }
     public boolean canAddPassenger() {
         if (this.getState() == Stare.ANULAT || this.getState() == Stare.DECOLAT) {
             System.out.println("[EROARE] Zborul este anulat sau a decolat deja!");
             return false;
         }
         if (this.persoane.size() >= this.maxCapacity) {
             System.out.println("[EROARE] Zborul a atins capacitatea maximă de locuri!");
             return false;
         }
         return true;
     }

     public int getTimpIntarziere() {
         return timpIntarziere;
     }

     public void setTimpIntarziere(int timpIntarziere) {
         this.timpIntarziere = timpIntarziere;
     }
 }
