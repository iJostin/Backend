package com.autoapp.service;

import com.autoapp.database.UserDAO;

public class UserService {
    private UserDAO userDAO;

    public UserService() {
        this.userDAO = new UserDAO();
    }

    public boolean authenticate(String username, String password) {
        return userDAO.authenticate(username, password);
    }

    public boolean userExists(String username) {
        return userDAO.userExists(username);
    }

    public boolean createUser(String username, String password) {
        return userDAO.createUser(username, password);
    }
}