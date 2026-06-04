package com.pao.project.foodDelivery.service;

import com.pao.project.foodDelivery.exception.InvalidOperationException;
import com.pao.project.foodDelivery.model.Comanda;
import com.pao.project.foodDelivery.model.Curier;
import com.pao.project.foodDelivery.model.Livrare;
import com.pao.project.foodDelivery.repository.LivrareRepository;
import com.pao.project.foodDelivery.repository.UtilizatorRepository;
import com.pao.project.foodDelivery.util.DatabaseConnection;

import java.util.*;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class LivrareService {

    private final Map<Integer, Livrare> livrari = new HashMap<>();

    private final LivrareRepository livrareRepository = new LivrareRepository();
    private final UtilizatorRepository utilizatorRepository = new UtilizatorRepository();

    private LivrareService() {
    }

    public static LivrareService getInstance() {
        return Holder.INSTANCE;
    }

    public void creeazaLivrare(Comanda comanda, Curier curier) {
        curier.nextStatus();
        Livrare livrare = new Livrare(comanda, curier);
        livrari.put(comanda.getId(), livrare);

        System.out.println("Comanda #" + comanda.getId() + " a fost preluată de curierul " + curier.getNume());

        String sqlInsertLivrare = "INSERT INTO livrari (comanda_id, curier_email, status_livrare) VALUES (?, ?, ?)";
        String sqlUpdateCurier = "UPDATE utilizatori SET status_curier = ? WHERE email = ?";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getInstance().getConnection();

            conn.setAutoCommit(false);

            try (PreparedStatement psLivrare = conn.prepareStatement(sqlInsertLivrare)) {
                psLivrare.setInt(1, livrare.getComanda().getId());
                psLivrare.setString(2, livrare.getCurier().getEmail());
                psLivrare.setString(3, livrare.getStatus().name());
                psLivrare.executeUpdate();
            }

            try (PreparedStatement psCurier = conn.prepareStatement(sqlUpdateCurier)) {
                psCurier.setString(1, curier.getEmail());
                psCurier.setString(2, curier.getStatus().name());
                psCurier.executeUpdate();
            }

            conn.commit();
            System.out.println("Sincronizare reusita pentru comanda #" + comanda.getId());
            AuditService.getInstance().log("creare_livrare");

        } catch (SQLException | IOException e) {
            if (conn != null) {
                try {
                    System.err.println("Eroare! Se executa rollback.");
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private boolean esteDejaInLivrare(Comanda comanda) {
        return livrari.containsKey(comanda.getId());
    }

    public void proceseazaCoadaComenzi() {

        Set<Comanda> toateComenzile = ComandaService.getInstance().getComenzi();

        List<Comanda> comenziDeProcesat = toateComenzile.stream()
                .filter(comanda -> !esteDejaInLivrare(comanda))
                .toList();

        for (Comanda c : comenziDeProcesat) {
            Curier curier = UtilizatorService.getInstance().getCurierRandomDisponibil();

            if (curier == null) {
                System.out.println("Nu sunt curieri liberi.");
                break;
            }

            creeazaLivrare(c, curier);
        }
    }

    public void avanseazaStareLivrare(Livrare livrare) {
        if (livrare.getStatus().isFinal()) {
            throw new InvalidOperationException("Livrarea este deja finalizata.");
        }

        livrare.nextStatus();
        System.out.println("Livrarea pentru comanda #" + livrare.getComanda().getId() +
                " a avansat la: " + livrare.getStatus());
        if (livrare.getStatus().isFinal()) {
            livrare.getCurier().nextStatus();
        }

        try {
            livrareRepository.update(livrare);
            utilizatorRepository.update(livrare.getCurier());
            System.out.println("Statusul livrarii si al curierului a fost sincronizat în baza de date.");
            AuditService.getInstance().log("avanseaza_stare_livrare");
        } catch (Exception e) {
            System.err.println("Nu s-a putut face update la starea livrarii: " + e.getMessage());
        }
    }

    public List<Livrare> getToateLivarile() {
        return new ArrayList<>(livrari.values());
    }

    public Livrare getLivrareDupaIdComanda(int idComanda) {
        return livrari.get(idComanda);
    }

    private static class Holder {
        private static final LivrareService INSTANCE = new LivrareService();
    }
}