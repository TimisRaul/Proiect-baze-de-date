package com.asigurari.dao;

import com.asigurari.db.DatabaseConnection;
import com.asigurari.model.MetodaPlata;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MetodaPlataDao {

    public List<MetodaPlata> findAll() throws SQLException {
        String sql = "SELECT ID_Metoda, Denumire, Descriere, Necesita_Referinta " +
                     "FROM METODA_PLATA ORDER BY ID_Metoda";
        List<MetodaPlata> metode = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                metode.add(mapRow(rs));
            }
        }
        return metode;
    }

    public Optional<MetodaPlata> findById(int idMetoda) throws SQLException {
        String sql = "SELECT ID_Metoda, Denumire, Descriere, Necesita_Referinta " +
                     "FROM METODA_PLATA WHERE ID_Metoda = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idMetoda);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    public int insert(MetodaPlata metoda) throws SQLException {
        String sql = "INSERT INTO METODA_PLATA (Denumire, Descriere, Necesita_Referinta) " +
                     "VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, metoda.getDenumire());
            ps.setString(2, metoda.getDescriere());
            ps.setBoolean(3, metoda.isNecesitaReferinta());

            int affectedRows = ps.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Inserarea metodei de plată a eșuat.");
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int generatedId = keys.getInt(1);
                    metoda.setIdMetoda(generatedId);
                    return generatedId;
                }
            }
        }
        return -1;
    }

    public boolean update(MetodaPlata metoda) throws SQLException {
        String sql = "UPDATE METODA_PLATA SET Denumire = ?, Descriere = ?, " +
                     "Necesita_Referinta = ? WHERE ID_Metoda = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, metoda.getDenumire());
            ps.setString(2, metoda.getDescriere());
            ps.setBoolean(3, metoda.isNecesitaReferinta());
            ps.setInt(4, metoda.getIdMetoda());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteById(int idMetoda) throws SQLException {
        String sql = "DELETE FROM METODA_PLATA WHERE ID_Metoda = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idMetoda);
            return ps.executeUpdate() > 0;
        }
    }

    private MetodaPlata mapRow(ResultSet rs) throws SQLException {
        MetodaPlata metoda = new MetodaPlata();
        metoda.setIdMetoda(rs.getInt("ID_Metoda"));
        metoda.setDenumire(rs.getString("Denumire"));
        metoda.setDescriere(rs.getString("Descriere"));
        metoda.setNecesitaReferinta(rs.getBoolean("Necesita_Referinta"));
        return metoda;
    }
}