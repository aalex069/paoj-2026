package com.pao.project.foodDelivery.service;

import com.pao.project.foodDelivery.model.Restaurant;
import com.pao.project.foodDelivery.repository.RestaurantRepository;

public final class RestaurantService {
    private static RestaurantService instance;
    private final RestaurantRepository restaurantRepository = new RestaurantRepository();

    private RestaurantService() {}

    public static synchronized RestaurantService getInstance() {
        if (instance == null) {
            instance = new RestaurantService();
        }
        return instance;
    }

    public void adaugaRestaurant(Restaurant r) {
        System.out.println("Restaurantul " + r.getNume() + " a fost adaugat.");
        try {
            restaurantRepository.save(r);
            System.out.println("Restaurantul a fost salvat cu succes in baza de date.");
            AuditService.getInstance().log("adaugare_restaurant");
        } catch (Exception e) {
            System.err.println("Nu s-a putut salva restaurantul in baza de date: " + e.getMessage());
        }
    }
}