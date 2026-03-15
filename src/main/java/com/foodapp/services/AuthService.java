package com.foodapp.services;

import com.foodapp.repository.UserRepository;

public class AuthService {
    private UserRepository userRepo = new UserRepository();
    private String currentUser = null;
    private String currentRole = null;

    public boolean login(String username, String password, String role) {
        if (userRepo.validateLogin(username, password, role)) {
            this.currentUser = username;
            this.currentRole = role;
            return true;
        }
        return false;
    }

    public void register(String username, String password, String role) {
        userRepo.saveUser(username, password, role);
        System.out.println(role + " registered successfully!");
    }

    public void logout() {
        this.currentUser = null;
        this.currentRole = null;
    }

    public String getCurrentUser() { return currentUser; }

    public String getCurrentRole() {
        return currentRole;
    }
}