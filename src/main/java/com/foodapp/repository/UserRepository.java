package com.foodapp.repository;

import java.io.*;
import java.util.*;

public class UserRepository {
    private final String CUSTOMER_FILE = "customers.txt";
    private final String OWNER_FILE = "owners.txt";

    public void saveUser(String username, String password, String role) {
        String fileName = role.equalsIgnoreCase("owner") ? OWNER_FILE : CUSTOMER_FILE;
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName, true))) {
            writer.write(username + "," + password);
            writer.newLine();
        } catch (IOException e) {
            System.out.println("Error saving user: " + e.getMessage());
        }
    }

    public boolean validateLogin(String username, String password, String role) {
        String fileName = role.equalsIgnoreCase("owner") ? OWNER_FILE : CUSTOMER_FILE;
        File file = new File(fileName);
        if (!file.exists()) return false;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts[0].equals(username) && parts[1].equals(password)) {
                    return true;
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading users: " + e.getMessage());
        }
        return false;
    }

    public boolean userExists(String username, String role) {
        String fileName = role.equalsIgnoreCase("owner") ? "owners.txt" : "customers.txt";
        File file = new File(fileName);

        if (!file.exists()) return false;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                // Index 0 is the username
                if (parts.length > 0 && parts[0].equalsIgnoreCase(username)) {
                    return true; // Found a match!
                }
            }
        } catch (IOException e) {
            System.err.println("Error checking user existence: " + e.getMessage());
        }
        return false; // No match found
    }
}