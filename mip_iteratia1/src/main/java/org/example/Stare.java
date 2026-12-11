package org.example;

public enum Stare {
    PROGRAMAT,
    IMBARCARE,
    INTARZIERE,
    DECOLAT,
    ANULAT;

    public boolean allowsOperations() {
        return this != DECOLAT && this != ANULAT;
    }
}
