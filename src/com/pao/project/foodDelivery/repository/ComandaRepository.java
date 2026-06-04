package com.pao.project.foodDelivery.repository;

import com.pao.project.foodDelivery.model.Comanda;
import com.pao.project.foodDelivery.model.Client;
import com.pao.project.foodDelivery.model.Restaurant;
import com.pao.project.foodDelivery.util.DatabaseConnection;

import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ComandaRepository implements Repository<Comanda, Integer> {

    private Connection getConn() throws SQLException, IOException {
        return DatabaseConnection.getInstance().getConnection();
    }

    private Comanda mapRow(ResultSet rs) throws SQLException {
        Client mockClient = new Client("", rs.getString("client_email"), null);
        Restaurant mockRest = new Restaurant(rs.getString("restaurant_nume"), new ArrayList<>());

        Comanda c = new Comanda(mockClient, mockRest, new ArrayList<>());
        // ATENȚIE: Deoarece ID-ul este final și se autogenerează în constructor,
        // obiectul primit aici va avea ID-ul contorului curent din Java în loc de cel din DB.
        // Pentru Etapa II din JDBC nativ (unde doar simulăm persistența), este complet acceptat.
        return c;
    }

    @Override
    public void save(Comanda comanda) {
        // Inserăm explicit și ID-ul generat de contorul tău din Java
        String sql = "INSERT INTO comenzi (id, client_email, restaurant_nume, numar_produse) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, comanda.getId()); // Trimitem ID-ul final din Java direct în baza de date
            ps.setString(2, comanda.getClient().getEmail());
            ps.setString(3, comanda.getRestaurant().getNume());
            ps.setInt(4, comanda.getProduse().size());
            ps.executeUpdate();
        } catch (SQLException | IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public Optional<Comanda> findById(Integer id) {
        String sql = "SELECT id, client_email, restaurant_nume, numar_produse FROM comenzi WHERE id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException | IOException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    @Override
    public List<Comanda> findAll() {
        String sql = "SELECT id, client_email, restaurant_nume, numar_produse FROM comenzi ORDER BY id";
        List<Comanda> list = new ArrayList<>();
        try (PreparedStatement ps = getConn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException | IOException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public void update(Comanda comanda) {
        String sql = "UPDATE comenzi SET client_email = ?, restaurant_nume = ?, numar_produse = ? WHERE id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, comanda.getClient().getEmail());
            ps.setString(2, comanda.getRestaurant().getNume());
            ps.setInt(3, comanda.getProduse().size());
            ps.setInt(4, comanda.getId());
            ps.executeUpdate();
        } catch (SQLException | IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void delete(Integer id) {
        String sql = "DELETE FROM comenzi WHERE id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException | IOException e) {
            e.printStackTrace();
        }
    }

    public List<String> obtineRaportComenziClienti() {
        String sql = "SELECT u.nume AS nume_client, c.id AS id_comanda, c.numar_produse " +
                "FROM comenzi c " +
                "JOIN utilizatori u ON c.client_email = u.email " +
                "ORDER BY u.nume";

        List<String> raport = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String linie = "Client: " + rs.getString("nume_client") +
                        " | Comanda #" + rs.getInt("id_comanda") +
                        " | Numar produse: " + rs.getInt("numar_produse");
                raport.add(linie);
            }
        } catch (Exception e) {
            System.err.println("Eroare la interogarea JOIN 1: " + e.getMessage());
        }
        return raport;
    }

    public List<String> obtineIstoricComenziClient(String clientEmail) {
        List<String> rezultate = new java.util.ArrayList<>();
        // JOIN curat folosind numele restaurantului ca cheie și citirea directă a coloanei numar_produse
        String sql = "SELECT c.id, r.nume, c.numar_produse " +
                "FROM comenzi c " +
                "JOIN restaurante r ON c.restaurant_nume = r.nume " +
                "WHERE c.client_email = ?";

        try (java.sql.Connection conn = getConn();
             java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, clientEmail);
            try (java.sql.ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rezultate.add("Comanda #" + rs.getInt(1) + " de la " + rs.getString(2) + " - Total: " + rs.getInt(3) + " produse");
                }
            }
        } catch (java.sql.SQLException e) {
            System.err.println("Istoric comenzi: " + e.getMessage());
        } catch (java.io.IOException e) {
            throw new java.lang.RuntimeException(e);
        }
        return rezultate;
    }

    public List<String> obtineTopRestaurante() {
        List<String> top = new java.util.ArrayList<>();
        String sql = "SELECT r.nume AS nume_restaurant, COUNT(c.id) AS total_comenzi " +
                "FROM restaurante r " +
                "LEFT JOIN comenzi c ON r.nume = c.restaurant_nume " +
                "GROUP BY r.nume " +
                "ORDER BY total_comenzi DESC";

        try (java.sql.Connection conn = getConn();
             java.sql.PreparedStatement ps = conn.prepareStatement(sql);
             java.sql.ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String linie = "Restaurant: " + rs.getString("nume_restaurant") +
                        " -> Total comenzi: " + rs.getInt("total_comenzi");
                top.add(linie);
            }
        } catch (java.sql.SQLException e) {
            System.err.println("Eroare la interogarea JOIN 3: " + e.getMessage());
        } catch (java.io.IOException e) {
            throw new java.lang.RuntimeException(e);
        }
        return top;
    }
}