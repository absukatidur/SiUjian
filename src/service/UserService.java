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