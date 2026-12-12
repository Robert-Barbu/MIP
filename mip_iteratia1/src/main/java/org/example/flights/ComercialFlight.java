package org.example.flights;

import org.example.Persoana;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

final public class ComercialFlight extends Flight {
    private static final long serialVersionUID = 1L;

    private final int maxCapacity;
    private final List<Persoana> persoane;
    private transient IntegerProperty timpIntarziere;
    private transient IntegerProperty locuriLibere;

    public ComercialFlight(String idFlight, String destination, String gate, double hour,
                           int maxCapacity) {
        super(idFlight, destination, gate, hour);
        this.maxCapacity = maxCapacity;
        persoane = new ArrayList<Persoana>(maxCapacity);
        timpIntarziere = new SimpleIntegerProperty(0);
        locuriLibere = new SimpleIntegerProperty(maxCapacity);
    }

    public int getMaxCapacity() {
        return maxCapacity;
    }

    public List<Persoana> getPersoane() {
        return Collections.unmodifiableList(persoane);
    }

    public boolean addPerson(Persoana persoana) {
        if (!canAddPassenger()) {
            return false;
        }
        persoane.add(persoana);
        locuriLibere.set(maxCapacity - persoane.size());
        return true;
    }

    public boolean canAddPassenger() {
        if (!this.getState().allowsOperations()) {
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
        return timpIntarziere.get();
    }

    public void setTimpIntarziere(int timpIntarziere) {
        this.timpIntarziere.set(timpIntarziere);
    }

    public IntegerProperty timpIntarziereProperty() {
        return timpIntarziere;
    }

    public int getLocuriLibere() {
        return locuriLibere.get();
    }

    public IntegerProperty locuriLibereProperty() {
        return locuriLibere;
    }

    private void writeObject(ObjectOutputStream out) throws IOException {
        out.defaultWriteObject();
        out.writeInt(getTimpIntarziere());
    }

    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        timpIntarziere = new SimpleIntegerProperty(in.readInt());
        locuriLibere = new SimpleIntegerProperty(maxCapacity - persoane.size());
    }
}
