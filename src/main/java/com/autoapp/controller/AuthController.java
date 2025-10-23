package com.autoapp.controller;

import com.autoapp.service.UserService;

public class AuthController {
    private UserService userService;

    public AuthController() {
        this.userService = new UserService();
    }

    public boolean login(String username, String password) {
        return userService.authenticate(username, password);
    }
}
