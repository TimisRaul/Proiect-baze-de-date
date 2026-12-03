package com.asigurari.dao;

import com.asigurari.model.Polita;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class PolitaDao extends BaseDao<Polita> {

    public List<Polita> findAll() throws SQLException {
        return queryList("SELECT * FROM POLITA ORDER BY ID_Polita", this::mapRow);
    }

    public Optional<Polita> findById(int id) throws SQLException {
        return queryOne("SELECT * FROM POLITA WHERE ID_Polita = ?", this::mapRow, id);
    }

    public int insert(Polita p) throws SQLException {
        String sql = "INSERT INTO POLITA (Nr_Polita, ID_Client, ID_Agent, ID_Tip, Data_Emiterii, " +
                     "Data_Inceput, Data_Expirarii, Suma_Asigurata, Prima_Asigurare, Stare) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        int id = insertWithKey(sql, ps -> {
            ps.setString(1, p.getNrPolita());
            ps.setInt(2, p.getIdClient());
            ps.setInt(3, p.getIdAgent());
            ps.setInt(4, p.getIdTip());
            ps.setDate(5, Date.valueOf(p.getDataEmiterii()));
            ps.setDate(6, Date.valueOf(p.getDataInceput()));
            ps.setDate(7, Date.valueOf(p.getDataExpirarii()));
            ps.setBigDecimal(8, p.getSumaAsigurata());
            ps.setBigDecimal(9, p.getPrimaAsigurare());
            ps.setString(10, p.getStare());
        });
        p.setIdPolita(id);
        return id;
    }

    public boolean update(Polita p) throws SQLException {
        String sql = "UPDATE POLITA SET Nr_Polita = ?, ID_Client = ?, ID_Agent = ?, ID_Tip = ?, " +
                     "Data_Emiterii = ?, Data_Inceput = ?, Data_Expirarii = ?, Suma_Asigurata = ?, " +
                     "Prima_Asigurare = ?, Stare = ? WHERE ID_Polita = ?";
        return executeUpdate(sql, p.getNrPolita(), p.getIdClient(), p.getIdAgent(), p.getIdTip(),
                Date.valueOf(p.getDataEmiterii()), Date.valueOf(p.getDataInceput()),
                Date.valueOf(p.getDataExpirarii()), p.getSumaAsigurata(), p.getPrimaAsigurare(),
                p.getStare(), p.getIdPolita()) > 0;
    }

    public boolean deleteById(int id) throws SQLException {
        return executeUpdate("DELETE FROM POLITA WHERE ID_Polita = ?", id) > 0;
    }

    private Polita mapRow(ResultSet rs) throws SQLException {
        Polita p = new Polita();
        p.setIdPolita(rs.getInt("ID_Polita"));
        p.setNrPolita(rs.getString("Nr_Polita"));
        p.setIdClient(rs.getInt("ID_Client"));
        p.setIdAgent(rs.getInt("ID_Agent"));
        p.setIdTip(rs.getInt("ID_Tip"));
        p.setDataEmiterii(rs.getDate("Data_Emiterii").toLocalDate());
        p.setDataInceput(rs.getDate("Data_Inceput").toLocalDate());
        p.setDataExpirarii(rs.getDate("Data_Expirarii").toLocalDate());
        p.setSumaAsigurata(rs.getBigDecimal("Suma_Asigurata"));
        p.setPrimaAsigurare(rs.getBigDecimal("Prima_Asigurare"));
        p.setStare(rs.getString("Stare"));
        return p;
    }
}