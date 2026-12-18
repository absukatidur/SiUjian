package service;

import dao.UserDAO;
import exception.LoginGagalException;
import exception.ValidasiException;
import model.User;
import util.PasswordUtil;

public class AuthService {

    private final UserDAO userDAO = new UserDAO();
    private User currentUser;

    public User login(String username, String password) throws LoginGagalException {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            throw new LoginGagalException("Username dan password wajib diisi.");
        }
        User user = userDAO.findByUsername(username.trim());
        if (user == null || !PasswordUtil.verify(password, user.getPasswordHash())) {
            throw new LoginGagalException("Username atau password salah.");
        }
        currentUser = user;
        return user;
    }

    public void logout() {
        currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void ubahPassword(User user, String passwordLama, String passwordBaru) throws ValidasiException {
        User dariDb = userDAO.findById(user.getIdUser());
        if (dariDb == null || !PasswordUtil.verify(passwordLama, dariDb.getPasswordHash())) {
            throw new ValidasiException("Password lama salah.");
        }
        UserService.validasiPassword(passwordBaru);
        String hash = PasswordUtil.hash(passwordBaru);
        userDAO.updatePassword(user.getIdUser(), hash);
        user.setPasswordHash(hash);
    }
}