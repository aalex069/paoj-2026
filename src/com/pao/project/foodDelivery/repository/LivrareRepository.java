package com.pao.project.foodDelivery.repository;

import com.pao.project.foodDelivery.model.Client;
import com.pao.project.foodDelivery.model.Livrare;
import com.pao.project.foodDelivery.model.Comanda;
import com.pao.project.foodDelivery.model.Curier;
import com.pao.project.foodDelivery.util.DatabaseConnection;

import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LivrareRepository implements Repository<Livrare, Integer> {

    private Connection getConn() throws SQLException, IOException {
        return DatabaseConnection.getInstance().getConnection();
    }

    private Livrare mapRow(ResultSet rs) throws SQLException {
        int comandaId = rs.getInt("comanda_id");
        String curierEmail = rs.getString("curier_email");
        Client mockClient = new Client("", "", null);
        com.pao.project.foodDelivery.model.Restaurant mockRest = new com.pao.project.foodDelivery.model.Restaurant("", new ArrayList<>());
        Comanda mockComanda = new Comanda(mockClient, mockRest, new ArrayList<>());
        Curier mockCurier = new Curier("", curierEmail);

        Livrare l = new Livrare(mockComanda, mockCurier);

        String statusStr = rs.getString("status_livrare");
        if (statusStr != null) {
            l.setStatus(com.pao.project.foodDelivery.model.StatusLivrare.valueOf(statusStr));
        }

        return l;
    }

    @Override
    public void save(Livrare livrare) {
        String sql = "INSERT INTO livrari (comanda_id, curier_email, status_livrare) VALUES (?, ?, ?)";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, livrare.getComanda().getId());
            ps.setString(2, livrare.getCurier().getEmail());
            ps.setString(3, livrare.getStatus().name());
            ps.executeUpdate();
        } catch (SQLException | IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public Optional<Livrare> findById(Integer comandaId) {
        String sql = "SELECT comanda_id, curier_email, status_livrare FROM livrari WHERE comanda_id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, comandaId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException | IOException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    @Override
    public List<Livrare> findAll() {
        String sql = "SELECT comanda_id, curier_email, status_livrare FROM livrari ORDER BY comanda_id";
        List<Livrare> list = new ArrayList<>();
        try (PreparedStatement ps = getConn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException | IOException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public void update(Livrare livrare) {
        String sql = "UPDATE livrari SET curier_email = ?, status_livrare = ? WHERE comanda_id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, livrare.getCurier().getEmail());
            ps.setString(2, livrare.getStatus().name());
            ps.setInt(3, livrare.getComanda().getId());
            ps.executeUpdate();
        } catch (SQLException | IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void delete(Integer comandaId) {
        String sql = "DELETE FROM livrari WHERE comanda_id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, comandaId);
            ps.executeUpdate();
        } catch (SQLException | IOException e) {
            e.printStackTrace();
        }
    }

    public List<String> obtineDetaliiCompleteLivrari() {
        // Am adăugat TRIM() pentru a scăpa de eventuale spații goale
        // și am asigurat potrivirea tipurilor de date
        String sql = "SELECT l.comanda_id, u.nume AS nume_curier, c.restaurant_nume, l.status_livrare " +
                "FROM livrari l " +
                "LEFT JOIN comenzi c ON TRIM(l.comanda_id) = TRIM(c.id) " +
                "LEFT JOIN utilizatori u ON TRIM(l.curier_email) = TRIM(u.email)";

        List<String> raport = new java.util.ArrayList<>();
        try (java.sql.Connection conn = getConn();
             java.sql.PreparedStatement ps = conn.prepareStatement(sql);
             java.sql.ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                // Debug: vedem ce se întoarce la fiecare pas
                String curier = rs.getString("nume_curier");
                String restaurant = rs.getString("restaurant_nume");

                String linie = "Livrare pentru Comanda #" + rs.getInt("comanda_id") +
                        " | Curier: " + (curier != null ? curier : "Nespecificat") +
                        " | Restaurant: " + (restaurant != null ? restaurant : "Nespecificat") +
                        " | Status: " + rs.getString("status_livrare");
                raport.add(linie);
            }
        } catch (Exception e) {
            System.err.println("Eroare la interogarea JOIN 2: " + e.getMessage());
        }
        return raport;
    }
}