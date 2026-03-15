package com.foodapp.services;

import com.foodapp.models.Restaurant;
import com.foodapp.repository.DataStore;
import java.util.List;
import java.util.stream.Collectors;

public class SearchService {
    private DataStore dataStore;

    public SearchService(DataStore dataStore) {
        this.dataStore = dataStore;
    }

    public List<Restaurant> findByAddress(String address) {
        return dataStore.getAllRestaurants().stream()
                .filter(r -> r.getAddress().equalsIgnoreCase(address))
                .collect(Collectors.toList());
    }
}