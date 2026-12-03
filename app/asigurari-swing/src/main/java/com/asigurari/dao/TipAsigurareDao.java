package com.asigurari.dao;

import com.asigurari.db.DatabaseConnection;
import com.asigurari.model.TipAsigurare;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TipAsigurareDao {

    public List<TipAsigurare> findAll() throws SQLException {
        String sql = "SELECT ID_Tip, Denumire, Descriere, Suma_Maxima_Acoperita " +
                     "FROM TIP_ASIGURARE ORDER BY ID_Tip";
        List<TipAsigurare> tipuri = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                tipuri.add(mapRow(rs));
            }
        }
        return tipuri;
    }

    public Optional<TipAsigurare> findById(int idTip) throws SQLException {
        String sql = "SELECT ID_Tip, Denumire, Descriere, Suma_Maxima_Acoperita " +
                     "FROM TIP_ASIGURARE WHERE ID_Tip = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idTip);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    public int insert(TipAsigurare tip) throws SQLException {
        String sql = "INSERT INTO TIP_ASIGURARE (Denumire, Descriere, Suma_Maxima_Acoperita) " +
                     "VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, tip.getDenumire());
            ps.setString(2, tip.getDescriere());
            ps.setBigDecimal(3, tip.getSumaMaximaAcoperita());

            int affectedRows = ps.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Inserarea tipului de asigurare a eșuat.");
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int generatedId = keys.getInt(1);
                    tip.setIdTip(generatedId);
                    return generatedId;
                }
            }
        }
        return -1;
    }

    public boolean update(TipAsigurare tip) throws SQLException {
        String sql = "UPDATE TIP_ASIGURARE SET Denumire = ?, Descriere = ?, " +
                     "Suma_Maxima_Acoperita = ? WHERE ID_Tip = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, tip.getDenumire());
            ps.setString(2, tip.getDescriere());
            ps.setBigDecimal(3, tip.getSumaMaximaAcoperita());
            ps.setInt(4, tip.getIdTip());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteById(int idTip) throws SQLException {
        String sql = "DELETE FROM TIP_ASIGURARE WHERE ID_Tip = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idTip);
            return ps.executeUpdate() > 0;
        }
    }

    private TipAsigurare mapRow(ResultSet rs) throws SQLException {
        TipAsigurare tip = new TipAsigurare();
        tip.setIdTip(rs.getInt("ID_Tip"));
        tip.setDenumire(rs.getString("Denumire"));
        tip.setDescriere(rs.getString("Descriere"));
        tip.setSumaMaximaAcoperita(rs.getBigDecimal("Suma_Maxima_Acoperita"));
        return tip;
    }
}