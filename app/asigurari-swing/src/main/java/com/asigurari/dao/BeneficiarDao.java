package com.asigurari.dao;

import com.asigurari.db.DatabaseConnection;
import com.asigurari.model.Beneficiar;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BeneficiarDao {

    public List<Beneficiar> findAll() throws SQLException {
        String sql = "SELECT ID_Beneficiar, ID_Polita, Nume, Prenume, CNP, " +
                     "Relatie_cu_Asiguratul, Procent_Beneficiu FROM BENEFICIAR ORDER BY ID_Beneficiar";
        List<Beneficiar> beneficiari = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                beneficiari.add(mapRow(rs));
            }
        }
        return beneficiari;
    }

    public Optional<Beneficiar> findById(int idBeneficiar) throws SQLException {
        String sql = "SELECT ID_Beneficiar, ID_Polita, Nume, Prenume, CNP, " +
                     "Relatie_cu_Asiguratul, Procent_Beneficiu FROM BENEFICIAR WHERE ID_Beneficiar = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idBeneficiar);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    public int insert(Beneficiar b) throws SQLException {
        String sql = "INSERT INTO BENEFICIAR (ID_Polita, Nume, Prenume, CNP, " +
                     "Relatie_cu_Asiguratul, Procent_Beneficiu) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, b.getIdPolita());
            ps.setString(2, b.getNume());
            ps.setString(3, b.getPrenume());
            ps.setString(4, b.getCnp());
            ps.setString(5, b.getRelatieCuAsiguratul());
            ps.setBigDecimal(6, b.getProcentBeneficiu());

            int affectedRows = ps.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Inserarea beneficiarului a eșuat.");
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int generatedId = keys.getInt(1);
                    b.setIdBeneficiar(generatedId);
                    return generatedId;
                }
            }
        }
        return -1;
    }

    public boolean update(Beneficiar b) throws SQLException {
        String sql = "UPDATE BENEFICIAR SET ID_Polita = ?, Nume = ?, Prenume = ?, CNP = ?, " +
                     "Relatie_cu_Asiguratul = ?, Procent_Beneficiu = ? WHERE ID_Beneficiar = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, b.getIdPolita());
            ps.setString(2, b.getNume());
            ps.setString(3, b.getPrenume());
            ps.setString(4, b.getCnp());
            ps.setString(5, b.getRelatieCuAsiguratul());
            ps.setBigDecimal(6, b.getProcentBeneficiu());
            ps.setInt(7, b.getIdBeneficiar());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteById(int idBeneficiar) throws SQLException {
        String sql = "DELETE FROM BENEFICIAR WHERE ID_Beneficiar = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idBeneficiar);
            return ps.executeUpdate() > 0;
        }
    }

    private Beneficiar mapRow(ResultSet rs) throws SQLException {
        Beneficiar b = new Beneficiar();
        b.setIdBeneficiar(rs.getInt("ID_Beneficiar"));
        b.setIdPolita(rs.getInt("ID_Polita"));
        b.setNume(rs.getString("Nume"));
        b.setPrenume(rs.getString("Prenume"));
        b.setCnp(rs.getString("CNP"));
        b.setRelatieCuAsiguratul(rs.getString("Relatie_cu_Asiguratul"));
        b.setProcentBeneficiu(rs.getBigDecimal("Procent_Beneficiu"));
        return b;
    }
}