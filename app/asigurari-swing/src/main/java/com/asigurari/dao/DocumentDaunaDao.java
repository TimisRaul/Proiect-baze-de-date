package com.asigurari.dao;

import com.asigurari.db.DatabaseConnection;
import com.asigurari.model.DocumentDauna;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DocumentDaunaDao {

    public List<DocumentDauna> findAll() throws SQLException {
        String sql = "SELECT ID_Document, ID_Dauna, Nume_Fisier, Tip_Document, Cale_Fisier, " +
                     "Data_Incarcare FROM DOCUMENT_DAUNA ORDER BY ID_Document";
        List<DocumentDauna> documente = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                documente.add(mapRow(rs));
            }
        }
        return documente;
    }

    public Optional<DocumentDauna> findById(int idDocument) throws SQLException {
        String sql = "SELECT ID_Document, ID_Dauna, Nume_Fisier, Tip_Document, Cale_Fisier, " +
                     "Data_Incarcare FROM DOCUMENT_DAUNA WHERE ID_Document = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idDocument);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    public int insert(DocumentDauna doc) throws SQLException {
        String sql = "INSERT INTO DOCUMENT_DAUNA (ID_Dauna, Nume_Fisier, Tip_Document, Cale_Fisier, " +
                     "Data_Incarcare) VALUES (?, ?, ?, ?, COALESCE(?, CURRENT_TIMESTAMP))";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, doc.getIdDauna());
            ps.setString(2, doc.getNumeFisier());
            ps.setString(3, doc.getTipDocument());
            ps.setString(4, doc.getCaleFisier());
            ps.setTimestamp(5, doc.getDataIncarcare() != null ? Timestamp.valueOf(doc.getDataIncarcare()) : null);

            int affectedRows = ps.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Inserarea documentului de daună a eșuat.");
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int generatedId = keys.getInt(1);
                    doc.setIdDocument(generatedId);
                    return generatedId;
                }
            }
        }
        return -1;
    }

    public boolean update(DocumentDauna doc) throws SQLException {
        String sql = "UPDATE DOCUMENT_DAUNA SET ID_Dauna = ?, Nume_Fisier = ?, Tip_Document = ?, " +
                     "Cale_Fisier = ?, Data_Incarcare = ? WHERE ID_Document = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, doc.getIdDauna());
            ps.setString(2, doc.getNumeFisier());
            ps.setString(3, doc.getTipDocument());
            ps.setString(4, doc.getCaleFisier());
            ps.setTimestamp(5, doc.getDataIncarcare() != null ? Timestamp.valueOf(doc.getDataIncarcare()) : null);
            ps.setInt(6, doc.getIdDocument());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteById(int idDocument) throws SQLException {
        String sql = "DELETE FROM DOCUMENT_DAUNA WHERE ID_Document = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idDocument);
            return ps.executeUpdate() > 0;
        }
    }

    private DocumentDauna mapRow(ResultSet rs) throws SQLException {
        DocumentDauna doc = new DocumentDauna();
        doc.setIdDocument(rs.getInt("ID_Document"));
        doc.setIdDauna(rs.getInt("ID_Dauna"));
        doc.setNumeFisier(rs.getString("Nume_Fisier"));
        doc.setTipDocument(rs.getString("Tip_Document"));
        doc.setCaleFisier(rs.getString("Cale_Fisier"));
        Timestamp ts = rs.getTimestamp("Data_Incarcare");
        doc.setDataIncarcare(ts != null ? ts.toLocalDateTime() : null);
        return doc;
    }
}