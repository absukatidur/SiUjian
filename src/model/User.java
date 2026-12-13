package model;

/**
 * Superclass semua pengguna (generalisasi IS-A).
 * Subclass: Mahasiswa, Dosen, Admin.
 */
public abstract class User {

    private int idUser;
    private String nama;
    private String username;
    private String passwordHash;

    protected User() {
    }

    protected User(int idUser, String nama, String username) {
        this.idUser = idUser;
        this.nama = nama;
        this.username = username;
    }

    /** Peran pengguna, ditentukan oleh subclass (polymorphism). */
    public abstract Role getRole();

    /** NIM untuk mahasiswa, NIP untuk dosen, "-" untuk admin. */
    public abstract String getNomorInduk();

    public int getIdUser() {
        return idUser;
    }

    public void setIdUser(int idUser) {
        this.idUser = idUser;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    @Override
    public String toString() {
        return nama + " (" + getRole().getLabel() + ")";
    }
}
