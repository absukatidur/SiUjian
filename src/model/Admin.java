package model;

public class Admin extends User {

    public Admin() {
    }

    public Admin(int idUser, String nama, String username) {
        super(idUser, nama, username);
    }

    @Override
    public Role getRole() {
        return Role.ADMIN;
    }

    @Override
    public String getNomorInduk() {
        return "-";
    }
}
