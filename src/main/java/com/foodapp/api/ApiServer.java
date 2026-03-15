package com.foodapp.api;

import com.foodapp.api.RestaurantService;
import jakarta.xml.ws.Endpoint;

public class ApiServer {
    public static void main(String[] args) {
        String url = "http://localhost:8080/restaurant-service";
        System.out.println("Publishing WSDL API at: " + url + "?wsdl");

        // This makes the API "Live" on your computer
        Endpoint.publish(url, new RestaurantService());
    }
}