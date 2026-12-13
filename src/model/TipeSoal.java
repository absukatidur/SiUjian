package model;

public enum TipeSoal {
     PILIHAN_GANDA("Pilihan Ganda"),
    BENAR_SALAH("Benar / Salah");

    private final String label;

    TipeSoal(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
    
}
