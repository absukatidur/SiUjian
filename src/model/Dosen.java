package model;

public class Dosen extends User {
    private String nip;

    public Dosen() {
    }

    public Dosen(int idUser, String nama, String username, String nip) {
        super(idUser, nama, username);
        this.nip = nip;
    }

    @Override
    public Role getRole() {
        return Role.DOSEN;
    }

    @Override
    public String getNomorInduk() {
        return nip;
    }

    public String getNip() {
        return nip;
    }

    public void setNip(String nip) {
        this.nip = nip;
    }
}
