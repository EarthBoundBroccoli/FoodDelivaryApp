package com.foodapp.models;

import java.util.ArrayList;
import java.util.List;

public class Restaurant {

    private String name;
    private String address;
    private List<MenuItem> menu;
    private boolean isOpen;
    private String ownerName;


    // Change this
    public Restaurant(String name, String address) {
        this.name = name;
        this.address = address;
        this.menu = new ArrayList<>();
        this.isOpen = true;
    }

    // Functionality for Restaurant End: Create Menu
    public void addMenuItem(MenuItem item) {
        this.menu.add(item);
    }

    public List<MenuItem> getMenu() { return menu; }
    public String getName() { return name; }
    public String getAddress() { return address; }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }
    public String getOwnerName() {
        return ownerName;
    }

}