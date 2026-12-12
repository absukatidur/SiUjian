package model;

public enum Role {
    ADMIN("Administrator"),
    DOSEN("Dosen"),
    MAHASISWA("Mahasiswa");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
