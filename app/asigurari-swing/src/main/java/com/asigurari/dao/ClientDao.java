package com.asigurari.dao;

import com.asigurari.model.Client;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class ClientDao extends BaseDao<Client> {

    public List<Client> findAll() throws SQLException {
        return queryList("SELECT id_client, nume, prenume_firma, cnp_cui, adresa, telefon, email FROM client ORDER BY id_client", this::mapRow);
    }

    public Optional<Client> findById(int id) throws SQLException {
        return queryOne("SELECT id_client, nume, prenume_firma, cnp_cui, adresa, telefon, email FROM client WHERE id_client = ?", this::mapRow, id);
    }

    public int insert(Client c) throws SQLException {
        String sql = "INSERT INTO client (nume, prenume_firma, cnp_cui, adresa, telefon, email) VALUES (?, ?, ?, ?, ?, ?)";
        int id = insertWithKey(sql, ps -> {
            ps.setString(1, c.getNume());
            ps.setString(2, c.getPrenumeFirma());
            ps.setString(3, c.getCnpCui());
            ps.setString(4, c.getAdresa());
            ps.setString(5, c.getTelefon());
            ps.setString(6, c.getEmail());
        });
        c.setIdClient(id);
        return id;
    }

    public boolean update(Client c) throws SQLException {
        String sql = "UPDATE client SET nume = ?, prenume_firma = ?, cnp_cui = ?, adresa = ?, telefon = ?, email = ? WHERE id_client = ?";
        return executeUpdate(sql, c.getNume(), c.getPrenumeFirma(), c.getCnpCui(),
                c.getAdresa(), c.getTelefon(), c.getEmail(), c.getIdClient()) > 0;
    }

    public boolean deleteById(int id) throws SQLException {
        return executeUpdate("DELETE FROM client WHERE id_client = ?", id) > 0;
    }

    private Client mapRow(ResultSet rs) throws SQLException {
        Client c = new Client();
        c.setIdClient(rs.getInt("id_client"));
        c.setNume(rs.getString("nume"));
        c.setPrenumeFirma(rs.getString("prenume_firma"));
        c.setCnpCui(rs.getString("cnp_cui"));
        c.setAdresa(rs.getString("adresa"));
        c.setTelefon(rs.getString("telefon"));
        c.setEmail(rs.getString("email"));
        return c;
    }
}