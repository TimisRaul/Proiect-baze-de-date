package com.asigurari.dao;

import com.asigurari.db.DatabaseConnection;
import com.asigurari.model.Notificare;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class NotificareDao {

    public List<Notificare> findAll() throws SQLException {
        String sql = "SELECT ID_Notificare, ID_Client, Canal, Tip_Notificare, Mesaj, " +
                     "Data_Trimiterii, Status FROM NOTIFICARE ORDER BY ID_Notificare";
        List<Notificare> notificari = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                notificari.add(mapRow(rs));
            }
        }
        return notificari;
    }

    public Optional<Notificare> findById(int idNotificare) throws SQLException {
        String sql = "SELECT ID_Notificare, ID_Client, Canal, Tip_Notificare, Mesaj, " +
                     "Data_Trimiterii, Status FROM NOTIFICARE WHERE ID_Notificare = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idNotificare);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    public int insert(Notificare n) throws SQLException {
        String sql = "INSERT INTO NOTIFICARE (ID_Client, Canal, Tip_Notificare, Mesaj, " +
                     "Data_Trimiterii, Status) VALUES (?, ?, ?, ?, COALESCE(?, CURRENT_TIMESTAMP), ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, n.getIdClient());
            ps.setString(2, n.getCanal());
            ps.setString(3, n.getTipNotificare());
            ps.setString(4, n.getMesaj());
            ps.setTimestamp(5, n.getDataTrimiterii() != null ? Timestamp.valueOf(n.getDataTrimiterii()) : null);
            ps.setString(6, n.getStatus());

            int affectedRows = ps.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Inserarea notificării a eșuat.");
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int generatedId = keys.getInt(1);
                    n.setIdNotificare(generatedId);
                    return generatedId;
                }
            }
        }
        return -1;
    }

    public boolean update(Notificare n) throws SQLException {
        String sql = "UPDATE NOTIFICARE SET ID_Client = ?, Canal = ?, Tip_Notificare = ?, " +
                     "Mesaj = ?, Data_Trimiterii = ?, Status = ? WHERE ID_Notificare = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, n.getIdClient());
            ps.setString(2, n.getCanal());
            ps.setString(3, n.getTipNotificare());
            ps.setString(4, n.getMesaj());
            ps.setTimestamp(5, n.getDataTrimiterii() != null ? Timestamp.valueOf(n.getDataTrimiterii()) : null);
            ps.setString(6, n.getStatus());
            ps.setInt(7, n.getIdNotificare());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteById(int idNotificare) throws SQLException {
        String sql = "DELETE FROM NOTIFICARE WHERE ID_Notificare = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idNotificare);
            return ps.executeUpdate() > 0;
        }
    }

    private Notificare mapRow(ResultSet rs) throws SQLException {
        Notificare n = new Notificare();
        n.setIdNotificare(rs.getInt("ID_Notificare"));
        n.setIdClient(rs.getInt("ID_Client"));
        n.setCanal(rs.getString("Canal"));
        n.setTipNotificare(rs.getString("Tip_Notificare"));
        n.setMesaj(rs.getString("Mesaj"));
        Timestamp ts = rs.getTimestamp("Data_Trimiterii");
        n.setDataTrimiterii(ts != null ? ts.toLocalDateTime() : null);
        n.setStatus(rs.getString("Status"));
        return n;
    }
}