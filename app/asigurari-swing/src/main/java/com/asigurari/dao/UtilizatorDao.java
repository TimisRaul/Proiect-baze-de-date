package com.asigurari.dao;

import com.asigurari.db.DatabaseConnection;
import com.asigurari.model.Utilizator;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Optional;

public class UtilizatorDao {

    public Optional<Utilizator> autentifica(String username, String parola) throws SQLException {
        String sql = "SELECT ID_Utilizator, Username, Parola_Hash, Rol, ID_Agent, ID_Client, ID_Expert, Activ, Data_Creare " +
                     "FROM UTILIZATOR " +
                     "WHERE Username = ? AND Activ = TRUE";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String parolaDb = rs.getString("Parola_Hash");
                    // Dacă parolele sunt în clar în teste: parola.equals(parolaDb)
                    // Dacă sunt hash-uite, folosește aici verificarea de hash (ex. BCrypt.checkpw)
                    if (!parola.equals(parolaDb)) {
                        return Optional.empty();
                    }

                    Utilizator u = new Utilizator();
                    u.setIdUtilizator(rs.getInt("ID_Utilizator"));
                    u.setUsername(rs.getString("Username"));
                    u.setParolaHash(parolaDb);
                    u.setRol(rs.getString("Rol"));

                    int idAgent = rs.getInt("ID_Agent");
                    u.setIdAgent(rs.wasNull() ? null : idAgent);

                    int idClient = rs.getInt("ID_Client");
                    u.setIdClient(rs.wasNull() ? null : idClient);

                    int idExpert = rs.getInt("ID_Expert");
                    u.setIdExpert(rs.wasNull() ? null : idExpert);

                    u.setActiv(rs.getBoolean("Activ"));

                    Timestamp ts = rs.getTimestamp("Data_Creare");
                    if (ts != null) {
                        u.setDataCreare(ts.toLocalDateTime());
                    }

                    return Optional.of(u);
                }
            }
        }
        return Optional.empty();
    }
}