package com.pao.project.foodDelivery;

import com.pao.project.foodDelivery.model.*;
import com.pao.project.foodDelivery.service.AuditService;
import com.pao.project.foodDelivery.service.ComandaService;
import com.pao.project.foodDelivery.service.LivrareService;
import com.pao.project.foodDelivery.service.UtilizatorService;
import com.pao.project.foodDelivery.service.RestaurantService;
import com.pao.project.foodDelivery.repository.ComandaRepository;
import com.pao.project.foodDelivery.repository.LivrareRepository;
import com.pao.project.foodDelivery.repository.RestaurantRepository;
import com.pao.project.foodDelivery.util.DatabaseConnection;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Statement;
import java.util.Arrays;
import java.util.List;

public class Main {
    public static void main(String[] args) {

        initializeazaBazaDeDate();

        ComandaService comandaService = ComandaService.getInstance();
        LivrareService livrareService = LivrareService.getInstance();
        UtilizatorService userService = UtilizatorService.getInstance();
        RestaurantService restaurantService = RestaurantService.getInstance();

        ComandaRepository comandaRepo = new ComandaRepository();
        LivrareRepository livrareRepo = new LivrareRepository();

        System.out.println("\n  Utilizatori");
        Curier c1 = new Curier("Matei", "matei@gmail.com");
        userService.adaugaUtilizator(c1);

        Adresa adresaClient = new Adresa("Strada Iovan Ion", 10, "Bucuresti");
        Client client = new Client("Alex", "alex@gmail.com", adresaClient);
        userService.adaugaUtilizator(client);

        Produs p1 = new Produs("Pizza", 15.0);
        Produs p2 = new Produs("Pepsi", 5.0);
        Restaurant restaurant = new Restaurant("Bucataria Arinei", Arrays.asList(p1, p2));
        restaurantService.adaugaRestaurant(restaurant);

        System.out.println("\n  Plasare comenzi");
        comandaService.plaseazaComanda(client, restaurant, Arrays.asList(p1, p2));
        comandaService.plaseazaComanda(client, restaurant, List.of(p1));

        System.out.println("\n  Procesare comenzi");
        livrareService.proceseazaCoadaComenzi();

        System.out.println("\n  Avansare status livrare");
        List<Livrare> livrariActuale = livrareService.getToateLivarile();

        if (!livrariActuale.isEmpty()) {
            Livrare primaLivrare = livrariActuale.get(0);

            while (!primaLivrare.getStatus().isFinal()) {
                livrareService.avanseazaStareLivrare(primaLivrare);
            }
        }

        System.out.println("\n  Procesare comenzi");
        livrareService.proceseazaCoadaComenzi();

        System.out.println("\n Istoric comenzi " + client.getNume());
        List<String> istoricDB = comandaRepo.obtineIstoricComenziClient(client.getEmail());
        if (istoricDB.isEmpty()) {
            System.out.println("Clientul nu are comenzi salvate in baza de date.");
        } else {
            istoricDB.forEach(System.out::println);
        }

        System.out.println("\n Detalii complete livrari");
        List<String> raportLivrari = livrareRepo.obtineDetaliiCompleteLivrari();
        raportLivrari.forEach(System.out::println);

        System.out.println("\n Top restaurante dupa numarul de comenzi");
        List<String> topRestaurante = comandaRepo.obtineTopRestaurante();
        topRestaurante.forEach(System.out::println);
    }

    private static void initializeazaBazaDeDate() {
        try {
            java.sql.Connection conn = DatabaseConnection.getInstance().getConnection();

            var schemaUrl = Main.class.getClassLoader().getResource("schema.sql");
            if (schemaUrl == null) {
                throw new java.io.FileNotFoundException("Nu am gasit schema.sql!");
            }

            String schemaPath = schemaUrl.getPath();
            if (schemaPath.startsWith("/")) schemaPath = schemaPath.substring(1);

            System.out.println("Se incarca schema din: " + schemaPath);

            String intregulSql = Files.readString(Paths.get(schemaPath));


            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(intregulSql);
            }

            System.out.println("Toate tabelele au fost create cu succes.");

        } catch (Exception e) {
            System.err.println("Eroare la initializarea bazei de date: " + e.getMessage());
        }
    }
}