package com.asigurari.dao;


import com.asigurari.model.Utilizator;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;

public class UtilizatorDao extends BaseDao<Utilizator> {

    public List<Utilizator> findAll() throws SQLException {
        return queryList("SELECT * FROM UTILIZATOR ORDER BY ID_Utilizator", this::mapRow);
    }

    public Optional<Utilizator> findById(int id) throws SQLException {
        return queryOne("SELECT * FROM UTILIZATOR WHERE ID_Utilizator = ?", this::mapRow, id);
    }

    public Optional<Utilizator> autentifica(String username, String parolaClara) throws SQLException {
    String sql = "SELECT * FROM UTILIZATOR WHERE LOWER(Username) = LOWER(?)";
    Optional<Utilizator> opt = queryOne(sql, this::mapRow, username.trim());
    if (opt.isEmpty()) {
        return Optional.empty();
    }

    Utilizator u = opt.get();
    String hash = hashSha256(parolaClara);
    boolean parolaOk = hash.equalsIgnoreCase(u.getParolaHash())
            || parolaClara.equals(u.getParolaHash());

    if (!parolaOk || !u.isActiv()) {
        return Optional.empty();
    }
    return Optional.of(u);
}

    public int insert(Utilizator u, String parolaClara) throws SQLException {
        String sql = "INSERT INTO UTILIZATOR (Username, Parola_Hash, Rol, ID_Client, ID_Agent, ID_Expert, Activ) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        int id = insertWithKey(sql, ps -> {
            ps.setString(1, u.getUsername());
            ps.setString(2, hashSha256(parolaClara));
            ps.setString(3, u.getRol());
            ps.setObject(4, u.getIdClient(), Types.INTEGER);
            ps.setObject(5, u.getIdAgent(), Types.INTEGER);
            ps.setObject(6, u.getIdExpert(), Types.INTEGER);
            ps.setBoolean(7, u.isActiv());
        });
        u.setIdUtilizator(id);
        return id;
    }

    public boolean update(Utilizator u) throws SQLException {
        String sql = "UPDATE UTILIZATOR SET Username = ?, Rol = ?, ID_Client = ?, ID_Agent = ?, " +
                     "ID_Expert = ?, Activ = ? WHERE ID_Utilizator = ?";
        return executeUpdate(sql, u.getUsername(), u.getRol(), u.getIdClient(),
                u.getIdAgent(), u.getIdExpert(), u.isActiv(), u.getIdUtilizator()) > 0;
    }

    public boolean updateParola(int idUtilizator, String parolaNouaClara) throws SQLException {
        return executeUpdate("UPDATE UTILIZATOR SET Parola_Hash = ? WHERE ID_Utilizator = ?",
                hashSha256(parolaNouaClara), idUtilizator) > 0;
    }

    public boolean deleteById(int id) throws SQLException {
        return executeUpdate("DELETE FROM UTILIZATOR WHERE ID_Utilizator = ?", id) > 0;
    }

    public static String hashSha256(String text) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(text.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritmul SHA-256 nu este disponibil", e);
        }
    }

    private Utilizator mapRow(ResultSet rs) throws SQLException {
        Utilizator u = new Utilizator();
        u.setIdUtilizator(rs.getInt("ID_Utilizator"));
        u.setUsername(rs.getString("Username"));
        u.setParolaHash(rs.getString("Parola_Hash"));
        u.setRol(rs.getString("Rol"));
        u.setIdClient(getNullableInt(rs, "ID_Client"));
        u.setIdAgent(getNullableInt(rs, "ID_Agent"));
        u.setIdExpert(getNullableInt(rs, "ID_Expert"));
        u.setActiv(rs.getBoolean("Activ"));
        return u;
    }
}