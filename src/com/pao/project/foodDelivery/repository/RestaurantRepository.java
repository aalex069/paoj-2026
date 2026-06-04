package com.pao.project.foodDelivery.repository;

import com.pao.project.foodDelivery.model.Restaurant;
import com.pao.project.foodDelivery.util.DatabaseConnection;

import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RestaurantRepository implements Repository<Restaurant, String> {

    private Connection getConn() throws SQLException, IOException {
        return DatabaseConnection.getInstance().getConnection();
    }

    private Restaurant mapRow(ResultSet rs) throws SQLException {
        return new Restaurant(rs.getString("nume"), new ArrayList<>());
    }

    @Override
    public void save(Restaurant r) {
        String sql = "INSERT INTO restaurante (nume) VALUES (?)";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, r.getNume());
            ps.executeUpdate();
        } catch (SQLException | IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public Optional<Restaurant> findById(String nume) {
        String sql = "SELECT nume FROM restaurante WHERE nume = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, nume);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException | IOException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    @Override
    public List<Restaurant> findAll() {
        String sql = "SELECT nume FROM restaurante ORDER BY nume";
        List<Restaurant> list = new ArrayList<>();
        try (PreparedStatement ps = getConn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException | IOException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public void update(Restaurant r) {}

    @Override
    public void delete(String nume) {
        String sql = "DELETE FROM restaurante WHERE nume = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, nume);
            ps.executeUpdate();
        } catch (SQLException | IOException e) {
            e.printStackTrace();
        }
    }
}