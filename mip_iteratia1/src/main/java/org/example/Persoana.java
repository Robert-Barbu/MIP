package org.example;

import java.io.Serializable;

public record Persoana(long cnp,String nume,String prenume,String cetatenie) implements Serializable {
    public Persoana{
        if (nume == null || nume.isBlank()) {
            throw new IllegalArgumentException("Numele nu poate fi vida!");
        }
        if (cnp < 0) {
            throw new IllegalArgumentException("cnp-ul nu poate fi negativ!");
        }
        if (prenume == null || prenume.isBlank()) {
            throw new IllegalArgumentException("Prenumele nu poate fi vida!");
        }
        if (cetatenie == null || cetatenie.isBlank()) {
            throw new IllegalArgumentException("Cetatenia nu poate fi vida!");
        }
    }
}
