package com.asigurari.dao;

import com.asigurari.db.DatabaseConnection;
import com.asigurari.model.BunAsigurat;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BunAsiguratDao {

    public List<BunAsigurat> findAll() throws SQLException {
        String sql = "SELECT ID_Bun, ID_Polita, Tip_Bun, Descriere, Adresa_Locatie, " +
                     "Serie_Identificare, Valoare_Estimata FROM BUN_ASIGURAT ORDER BY ID_Bun";
        List<BunAsigurat> bunuri = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                bunuri.add(mapRow(rs));
            }
        }
        return bunuri;
    }

    public Optional<BunAsigurat> findById(int idBun) throws SQLException {
        String sql = "SELECT ID_Bun, ID_Polita, Tip_Bun, Descriere, Adresa_Locatie, " +
                     "Serie_Identificare, Valoare_Estimata FROM BUN_ASIGURAT WHERE ID_Bun = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idBun);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    public int insert(BunAsigurat bun) throws SQLException {
        String sql = "INSERT INTO BUN_ASIGURAT (ID_Polita, Tip_Bun, Descriere, Adresa_Locatie, " +
                     "Serie_Identificare, Valoare_Estimata) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, bun.getIdPolita());
            ps.setString(2, bun.getTipBun());
            ps.setString(3, bun.getDescriere());
            ps.setString(4, bun.getAdresaLocatie());
            ps.setString(5, bun.getSerieIdentificare());
            ps.setBigDecimal(6, bun.getValoareEstimata());

            int affectedRows = ps.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Inserarea bunului asigurat a eșuat.");
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int generatedId = keys.getInt(1);
                    bun.setIdBun(generatedId);
                    return generatedId;
                }
            }
        }
        return -1;
    }

    public boolean update(BunAsigurat bun) throws SQLException {
        String sql = "UPDATE BUN_ASIGURAT SET ID_Polita = ?, Tip_Bun = ?, Descriere = ?, " +
                     "Adresa_Locatie = ?, Serie_Identificare = ?, Valoare_Estimata = ? WHERE ID_Bun = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, bun.getIdPolita());
            ps.setString(2, bun.getTipBun());
            ps.setString(3, bun.getDescriere());
            ps.setString(4, bun.getAdresaLocatie());
            ps.setString(5, bun.getSerieIdentificare());
            ps.setBigDecimal(6, bun.getValoareEstimata());
            ps.setInt(7, bun.getIdBun());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteById(int idBun) throws SQLException {
        String sql = "DELETE FROM BUN_ASIGURAT WHERE ID_Bun = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idBun);
            return ps.executeUpdate() > 0;
        }
    }

    private BunAsigurat mapRow(ResultSet rs) throws SQLException {
        BunAsigurat bun = new BunAsigurat();
        bun.setIdBun(rs.getInt("ID_Bun"));
        bun.setIdPolita(rs.getInt("ID_Polita"));
        bun.setTipBun(rs.getString("Tip_Bun"));
        bun.setDescriere(rs.getString("Descriere"));
        bun.setAdresaLocatie(rs.getString("Adresa_Locatie"));
        bun.setSerieIdentificare(rs.getString("Serie_Identificare"));
        bun.setValoareEstimata(rs.getBigDecimal("Valoare_Estimata"));
        return bun;
    }
}