package model;

public class Mahasiswa extends User {
    private String nim;

    public Mahasiswa() {
    }

    public Mahasiswa(int idUser, String nama, String username, String nim) {
        super(idUser, nama, username);
        this.nim = nim;
    }

    @Override
    public Role getRole() {
        return Role.MAHASISWA;
    }

    @Override
    public String getNomorInduk() {
        return nim;
    }

    public String getNim() {
        return nim;
    }

    public void setNim(String nim) {
        this.nim = nim;
    }
}
