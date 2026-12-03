package com.asigurari.dao;

import com.asigurari.db.DatabaseConnection;
import com.asigurari.model.Comision;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ComisionDao {

    public List<Comision> findAll() throws SQLException {
        String sql = "SELECT ID_Comision, ID_Polita, Procent_Aplicat, Suma_Comision, " +
                     "Data_Calcul, Stare_Plata FROM COMISION ORDER BY ID_Comision";
        List<Comision> comisioane = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                comisioane.add(mapRow(rs));
            }
        }
        return comisioane;
    }

    public Optional<Comision> findById(int idComision) throws SQLException {
        String sql = "SELECT ID_Comision, ID_Polita, Procent_Aplicat, Suma_Comision, " +
                     "Data_Calcul, Stare_Plata FROM COMISION WHERE ID_Comision = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idComision);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    public int insert(Comision c) throws SQLException {
        String sql = "INSERT INTO COMISION (ID_Polita, Procent_Aplicat, Suma_Comision, " +
                     "Data_Calcul, Stare_Plata) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, c.getIdPolita());
            ps.setBigDecimal(2, c.getProcentAplicat());
            ps.setBigDecimal(3, c.getSumaComision());
            ps.setDate(4, Date.valueOf(c.getDataCalcul()));
            ps.setString(5, c.getStarePlata());

            int affectedRows = ps.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Inserarea comisionului a eșuat.");
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int generatedId = keys.getInt(1);
                    c.setIdComision(generatedId);
                    return generatedId;
                }
            }
        }
        return -1;
    }

    public boolean update(Comision c) throws SQLException {
        String sql = "UPDATE COMISION SET ID_Polita = ?, Procent_Aplicat = ?, Suma_Comision = ?, " +
                     "Data_Calcul = ?, Stare_Plata = ? WHERE ID_Comision = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, c.getIdPolita());
            ps.setBigDecimal(2, c.getProcentAplicat());
            ps.setBigDecimal(3, c.getSumaComision());
            ps.setDate(4, Date.valueOf(c.getDataCalcul()));
            ps.setString(5, c.getStarePlata());
            ps.setInt(6, c.getIdComision());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteById(int idComision) throws SQLException {
        String sql = "DELETE FROM COMISION WHERE ID_Comision = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idComision);
            return ps.executeUpdate() > 0;
        }
    }

    private Comision mapRow(ResultSet rs) throws SQLException {
        Comision c = new Comision();
        c.setIdComision(rs.getInt("ID_Comision"));
        c.setIdPolita(rs.getInt("ID_Polita"));
        c.setProcentAplicat(rs.getBigDecimal("Procent_Aplicat"));
        c.setSumaComision(rs.getBigDecimal("Suma_Comision"));
        c.setDataCalcul(rs.getDate("Data_Calcul").toLocalDate());
        c.setStarePlata(rs.getString("Stare_Plata"));
        return c;
    }
}