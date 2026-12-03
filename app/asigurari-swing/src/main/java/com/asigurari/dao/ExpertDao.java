package com.asigurari.dao;

import com.asigurari.db.DatabaseConnection;
import com.asigurari.model.Expert;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ExpertDao {

    public List<Expert> findAll() throws SQLException {
        String sql = "SELECT ID_Expert, Nume, Prenume, Specializare, Telefon, Email " +
                     "FROM EXPERT ORDER BY ID_Expert";
        List<Expert> experti = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                experti.add(mapRow(rs));
            }
        }
        return experti;
    }

    public Optional<Expert> findById(int idExpert) throws SQLException {
        String sql = "SELECT ID_Expert, Nume, Prenume, Specializare, Telefon, Email " +
                     "FROM EXPERT WHERE ID_Expert = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idExpert);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    public int insert(Expert expert) throws SQLException {
        String sql = "INSERT INTO EXPERT (Nume, Prenume, Specializare, Telefon, Email) " +
                     "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, expert.getNume());
            ps.setString(2, expert.getPrenume());
            ps.setString(3, expert.getSpecializare());
            ps.setString(4, expert.getTelefon());
            ps.setString(5, expert.getEmail());

            int affectedRows = ps.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Inserarea expertului a eșuat.");
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int generatedId = keys.getInt(1);
                    expert.setIdExpert(generatedId);
                    return generatedId;
                }
            }
        }
        return -1;
    }

    public boolean update(Expert expert) throws SQLException {
        String sql = "UPDATE EXPERT SET Nume = ?, Prenume = ?, Specializare = ?, " +
                     "Telefon = ?, Email = ? WHERE ID_Expert = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, expert.getNume());
            ps.setString(2, expert.getPrenume());
            ps.setString(3, expert.getSpecializare());
            ps.setString(4, expert.getTelefon());
            ps.setString(5, expert.getEmail());
            ps.setInt(6, expert.getIdExpert());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteById(int idExpert) throws SQLException {
        String sql = "DELETE FROM EXPERT WHERE ID_Expert = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idExpert);
            return ps.executeUpdate() > 0;
        }
    }

    private Expert mapRow(ResultSet rs) throws SQLException {
        Expert expert = new Expert();
        expert.setIdExpert(rs.getInt("ID_Expert"));
        expert.setNume(rs.getString("Nume"));
        expert.setPrenume(rs.getString("Prenume"));
        expert.setSpecializare(rs.getString("Specializare"));
        expert.setTelefon(rs.getString("Telefon"));
        expert.setEmail(rs.getString("Email"));
        return expert;
    }
}