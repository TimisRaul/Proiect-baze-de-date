package com.asigurari.dao;

import com.asigurari.db.DatabaseConnection;
import com.asigurari.model.Agent;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AgentDao {

    public List<Agent> findAll() throws SQLException {
        String sql = "SELECT ID_Agent, Nume, Prenume, Cod_Licenta, Telefon, Email, Procent_Comision " +
                     "FROM AGENT ORDER BY ID_Agent";
        List<Agent> agenti = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                agenti.add(mapRow(rs));
            }
        }
        return agenti;
    }

    public Optional<Agent> findById(int idAgent) throws SQLException {
        String sql = "SELECT ID_Agent, Nume, Prenume, Cod_Licenta, Telefon, Email, Procent_Comision " +
                     "FROM AGENT WHERE ID_Agent = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idAgent);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    public int insert(Agent agent) throws SQLException {
        String sql = "INSERT INTO AGENT (Nume, Prenume, Cod_Licenta, Telefon, Email, Procent_Comision) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, agent.getNume());
            ps.setString(2, agent.getPrenume());
            ps.setString(3, agent.getCodLicenta());
            ps.setString(4, agent.getTelefon());
            ps.setString(5, agent.getEmail());
            ps.setBigDecimal(6, agent.getProcentComision());

            int affectedRows = ps.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Inserarea agentului a eșuat, niciun rând afectat.");
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int generatedId = keys.getInt(1);
                    agent.setIdAgent(generatedId);
                    return generatedId;
                }
            }
        }
        return -1;
    }

    public boolean update(Agent agent) throws SQLException {
        String sql = "UPDATE AGENT SET Nume = ?, Prenume = ?, Cod_Licenta = ?, " +
                     "Telefon = ?, Email = ?, Procent_Comision = ? WHERE ID_Agent = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, agent.getNume());
            ps.setString(2, agent.getPrenume());
            ps.setString(3, agent.getCodLicenta());
            ps.setString(4, agent.getTelefon());
            ps.setString(5, agent.getEmail());
            ps.setBigDecimal(6, agent.getProcentComision());
            ps.setInt(7, agent.getIdAgent());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteById(int idAgent) throws SQLException {
        String sql = "DELETE FROM AGENT WHERE ID_Agent = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idAgent);
            return ps.executeUpdate() > 0;
        }
    }

    private Agent mapRow(ResultSet rs) throws SQLException {
        Agent agent = new Agent();
        agent.setIdAgent(rs.getInt("ID_Agent"));
        agent.setNume(rs.getString("Nume"));
        agent.setPrenume(rs.getString("Prenume"));
        agent.setCodLicenta(rs.getString("Cod_Licenta"));
        agent.setTelefon(rs.getString("Telefon"));
        agent.setEmail(rs.getString("Email"));
        agent.setProcentComision(rs.getBigDecimal("Procent_Comision"));
        return agent;
    }
}