package service;

import java.util.List;
import dao.UserDAO;
import exception.DataAccessException;
import exception.ValidasiException;
import model.Role;
import model.User;
import util.PasswordUtil;

/** Pengelolaan akun oleh Administrator. */
public class UserService {

    public static final int MIN_PANJANG_PASSWORD = 6;

    private final UserDAO userDAO = new UserDAO();

    public List<User> getAkunByRole(Role role) {
        return userDAO.findByRole(role);
    }

    public void tambahAkun(User user, String password) throws ValidasiException {
        validasiAkun(user);
        validasiPassword(password);
        user.setPasswordHash(PasswordUtil.hash(password));
        try {
            userDAO.insert(user);
        } catch (DataAccessException e) {
            throw terjemahkan(e);
        }
    }

    public void ubahAkun(User user) throws ValidasiException {
        validasiAkun(user);
        try {
            userDAO.update(user);
        } catch (DataAccessException e) {
            throw terjemahkan(e);
        }
    }

    public void hapusAkun(User user) throws ValidasiException {
        try {
            userDAO.delete(user.getIdUser());
        } catch (DataAccessException e) {
            if (e.isConstraintViolation()) {
                throw new ValidasiException("Akun tidak bisa dihapus karena sudah memiliki data ujian.");
            }
            throw e;
        }
    }

    /** @return password baru yang dibuat acak */
    public String resetPassword(User user) {
        String baru = PasswordUtil.generate(8);
        userDAO.updatePassword(user.getIdUser(), PasswordUtil.hash(baru));
        return baru;
    }

    static void validasiPassword(String password) throws ValidasiException {
        if (password == null || password.length() < MIN_PANJANG_PASSWORD) {
            throw new ValidasiException("Password minimal " + MIN_PANJANG_PASSWORD + " karakter.");
        }
    }

    private void validasiAkun(User user) throws ValidasiException {
        if (user.getNama() == null || user.getNama().isBlank()) {
            throw new ValidasiException("Nama wajib diisi.");
        }
        String username = user.getUsername();
        if (username == null || !username.matches("[A-Za-z0-9._]{3,50}")) {
            throw new ValidasiException("Username 3-50 karakter, hanya huruf, angka, titik, dan garis bawah.");
        }
        if (user.getRole() != Role.ADMIN
                && (user.getNomorInduk() == null || user.getNomorInduk().isBlank())) {
            throw new ValidasiException((user.getRole() == Role.MAHASISWA ? "NIM" : "NIP") + " wajib diisi.");
        }
        User lain = userDAO.findByUsername(username);
        if (lain != null && lain.getIdUser() != user.getIdUser()) {
            throw new ValidasiException("Username \"" + username + "\" sudah dipakai.");
        }
    }

    private ValidasiException terjemahkan(DataAccessException e) {
        if (e.isConstraintViolation()) {
            return new ValidasiException("Username atau NIM/NIP sudah terdaftar.");
        }
        throw e;
    }
}