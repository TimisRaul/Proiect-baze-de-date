package com.asigurari.dao;

import com.asigurari.db.DatabaseConnection;
import com.asigurari.model.IstoricStatusPolita;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class IstoricStatusPolitaDao {

    public List<IstoricStatusPolita> findAll() throws SQLException {
        String sql = "SELECT ID_Istoric, ID_Polita, Stare_Veche, Stare_Noua, Data_Ora, Motiv " +
                     "FROM ISTORIC_STATUS_POLITA ORDER BY ID_Istoric";
        List<IstoricStatusPolita> istoric = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                istoric.add(mapRow(rs));
            }
        }
        return istoric;
    }

    public Optional<IstoricStatusPolita> findById(int idIstoric) throws SQLException {
        String sql = "SELECT ID_Istoric, ID_Polita, Stare_Veche, Stare_Noua, Data_Ora, Motiv " +
                     "FROM ISTORIC_STATUS_POLITA WHERE ID_Istoric = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idIstoric);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    public int insert(IstoricStatusPolita item) throws SQLException {
        String sql = "INSERT INTO ISTORIC_STATUS_POLITA (ID_Polita, Stare_Veche, Stare_Noua, Data_Ora, Motiv) " +
                     "VALUES (?, ?, ?, COALESCE(?, CURRENT_TIMESTAMP), ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, item.getIdPolita());
            ps.setString(2, item.getStareVeche());
            ps.setString(3, item.getStareNoua());
            ps.setTimestamp(4, item.getDataOra() != null ? Timestamp.valueOf(item.getDataOra()) : null);
            ps.setString(5, item.getMotiv());

            int affectedRows = ps.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Inserarea în istoricul statusului poliței a eșuat.");
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int generatedId = keys.getInt(1);
                    item.setIdIstoric(generatedId);
                    return generatedId;
                }
            }
        }
        return -1;
    }

    public boolean update(IstoricStatusPolita item) throws SQLException {
        String sql = "UPDATE ISTORIC_STATUS_POLITA SET ID_Polita = ?, Stare_Veche = ?, " +
                     "Stare_Noua = ?, Data_Ora = ?, Motiv = ? WHERE ID_Istoric = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, item.getIdPolita());
            ps.setString(2, item.getStareVeche());
            ps.setString(3, item.getStareNoua());
            ps.setTimestamp(4, item.getDataOra() != null ? Timestamp.valueOf(item.getDataOra()) : null);
            ps.setString(5, item.getMotiv());
            ps.setInt(6, item.getIdIstoric());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteById(int idIstoric) throws SQLException {
        String sql = "DELETE FROM ISTORIC_STATUS_POLITA WHERE ID_Istoric = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idIstoric);
            return ps.executeUpdate() > 0;
        }
    }

    private IstoricStatusPolita mapRow(ResultSet rs) throws SQLException {
        IstoricStatusPolita item = new IstoricStatusPolita();
        item.setIdIstoric(rs.getInt("ID_Istoric"));
        item.setIdPolita(rs.getInt("ID_Polita"));
        item.setStareVeche(rs.getString("Stare_Veche"));
        item.setStareNoua(rs.getString("Stare_Noua"));
        Timestamp ts = rs.getTimestamp("Data_Ora");
        item.setDataOra(ts != null ? ts.toLocalDateTime() : null);
        item.setMotiv(rs.getString("Motiv"));
        return item;
    }
}