package com.pao.project.foodDelivery.repository;

import com.pao.project.foodDelivery.model.Client;
import com.pao.project.foodDelivery.model.Curier;
import com.pao.project.foodDelivery.model.Utilizator;
import com.pao.project.foodDelivery.model.Adresa;
import com.pao.project.foodDelivery.util.DatabaseConnection;

import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UtilizatorRepository implements Repository<Utilizator, String> {

    private Connection getConn() throws SQLException, IOException {
        return DatabaseConnection.getInstance().getConnection();
    }

    private Utilizator mapRow(ResultSet rs) throws SQLException {
        String email = rs.getString("email");
        String nume = rs.getString("nume");
        String tip = rs.getString("tip");

        if ("CLIENT".equals(tip)) {
            Adresa adr = new Adresa(
                    rs.getString("adresa_strada"),
                    rs.getInt("adresa_numar"),
                    rs.getString("adresa_oras")
            );
            return new Client(nume, email, adr);
        } else {
            return new Curier(nume, email);
        }
    }

    @Override
    public void save(Utilizator u) {
        String sql = "INSERT INTO utilizatori (email, nume, tip, adresa_strada, adresa_numar, adresa_oras, status_curier) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, u.getEmail());
            ps.setString(2, u.getNume());

            if (u instanceof Client) {
                Client c = (Client) u;
                ps.setString(3, "CLIENT");
                ps.setString(4, c.getAdresaLivrare().getStrada());
                ps.setInt(5, c.getAdresaLivrare().getNumar());
                ps.setString(6, c.getAdresaLivrare().getOras());
                ps.setNull(7, Types.VARCHAR);
            } else {
                Curier cr = (Curier) u;
                ps.setString(3, "CURIER");
                ps.setNull(4, Types.VARCHAR);
                ps.setNull(5, Types.INTEGER);
                ps.setNull(6, Types.VARCHAR);
                ps.setString(7, cr.getStatus().name());
            }
            ps.executeUpdate();
        } catch (SQLException | IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public Optional<Utilizator> findById(String email) {
        String sql = "SELECT email, nume, tip, adresa_strada, adresa_numar, adresa_oras, status_curier FROM utilizatori WHERE email = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException | IOException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    @Override
    public List<Utilizator> findAll() {
        String sql = "SELECT email, nume, tip, adresa_strada, adresa_numar, adresa_oras, status_curier FROM utilizatori ORDER BY nume";
        List<Utilizator> list = new ArrayList<>();
        try (PreparedStatement ps = getConn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException | IOException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public void update(Utilizator u) {
        String sql = "UPDATE utilizatori SET nume = ?, status_curier = ? WHERE email = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, u.getNume());
            if (u instanceof Curier) {
                ps.setString(2, ((Curier) u).getStatus().name());
            } else {
                ps.setNull(2, Types.VARCHAR);
            }
            ps.setString(3, u.getEmail());
            ps.executeUpdate();
        } catch (SQLException | IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void delete(String email) {
        String sql = "DELETE FROM utilizatori WHERE email = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, email);
            ps.executeUpdate();
        } catch (SQLException | IOException e) {
            e.printStackTrace();
        }
    }
}