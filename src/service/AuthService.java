package service;

import dao.UserDAO;
import exception.LoginGagalException;
import exception.ValidasiException;
import model.User;
import util.PasswordUtil;

public class AuthService {

    private final UserDAO userDAO = new UserDAO();
    private User currentUser;