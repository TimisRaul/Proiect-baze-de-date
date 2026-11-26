package com.asigurari.dao;

import com.asigurari.db.DatabaseConnection;
import com.asigurari.model.Client;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClientDao {

    public List<Client> findAll() throws SQLException {
        String sql = "SELECT ID_Client, Nume, Prenume_Firma, CNP_CUI, Telefon, Email " +
                     "FROM CLIENT ORDER BY ID_Client";
        List<Client> clienti = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                clienti.add(mapRow(rs));
            }
        }
        return clienti;
    }

    public Optional<Client> findById(int idClient) throws SQLException {
        String sql = "SELECT ID_Client, Nume, Prenume_Firma, CNP_CUI, Telefon, Email " +
                     "FROM CLIENT WHERE ID_Client = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idClient);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    public int insert(Client client) throws SQLException {
        String sql = "INSERT INTO CLIENT (Nume, Prenume_Firma, CNP_CUI, Telefon, Email) " +
                     "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, client.getNume());
            ps.setString(2, client.getPrenume());
            ps.setString(3, client.getCnpOrCui());
            ps.setString(4, client.getTelefon());
            ps.setString(5, client.getEmail());

            int affectedRows = ps.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Inserarea clientului a eșuat, niciun rând afectat.");
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int generatedId = keys.getInt(1);
                    client.setIdClient(generatedId);
                    return generatedId;
                }
            }
        }
        return -1;
    }

    public boolean update(Client client) throws SQLException {
        String sql = "UPDATE CLIENT SET Nume = ?, Prenume_Firma = ?, CNP_CUI = ?, " +
                     "Telefon = ?, Email = ? WHERE ID_Client = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, client.getNume());
            ps.setString(2, client.getPrenume());
            ps.setString(3, client.getCnpOrCui());
            ps.setString(4, client.getTelefon());
            ps.setString(5, client.getEmail());
            ps.setInt(6, client.getIdClient());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteById(int idClient) throws SQLException {
        String sql = "DELETE FROM CLIENT WHERE ID_Client = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idClient);
            return ps.executeUpdate() > 0;
        }
    }

    private Client mapRow(ResultSet rs) throws SQLException {
        Client client = new Client();
        client.setIdClient(rs.getInt("ID_Client"));
        client.setNume(rs.getString("Nume"));
        client.setPrenume(rs.getString("Prenume_Firma"));
        client.setCnpOrCui(rs.getString("CNP_CUI"));
        client.setTelefon(rs.getString("Telefon"));
        client.setEmail(rs.getString("Email"));
        return client;
    }
}