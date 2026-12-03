package com.asigurari.dao;

import com.asigurari.model.Plata;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.List;
import java.util.Optional;

public class PlataDao extends BaseDao<Plata> {

    public List<Plata> findAll() throws SQLException {
        return queryList("SELECT * FROM PLATA ORDER BY ID_Plata", this::mapRow);
    }

    public Optional<Plata> findById(int id) throws SQLException {
        return queryOne("SELECT * FROM PLATA WHERE ID_Plata = ?", this::mapRow, id);
    }

    public int insert(Plata p) throws SQLException {
        String sql = "INSERT INTO PLATA (ID_Polita, ID_Dauna, ID_Metoda, Data_Platii, Suma, " +
                     "Tip_Plata, Referinta_Bancara) VALUES (?, ?, ?, ?, ?, ?, ?)";
        int id = insertWithKey(sql, ps -> {
            ps.setInt(1, p.getIdPolita());
            ps.setObject(2, p.getIdDauna(), Types.INTEGER);
            ps.setInt(3, p.getIdMetoda());
            ps.setDate(4, Date.valueOf(p.getDataPlatii()));
            ps.setBigDecimal(5, p.getSuma());
            ps.setString(6, p.getTipPlata());
            ps.setString(7, p.getReferintaBancara());
        });
        p.setIdPlata(id);
        return id;
    }

    public boolean update(Plata p) throws SQLException {
        String sql = "UPDATE PLATA SET ID_Polita = ?, ID_Dauna = ?, ID_Metoda = ?, Data_Platii = ?, " +
                     "Suma = ?, Tip_Plata = ?, Referinta_Bancara = ? WHERE ID_Plata = ?";
        return executeUpdate(sql, p.getIdPolita(), p.getIdDauna(), p.getIdMetoda(),
                Date.valueOf(p.getDataPlatii()), p.getSuma(), p.getTipPlata(),
                p.getReferintaBancara(), p.getIdPlata()) > 0;
    }

    public boolean deleteById(int id) throws SQLException {
        return executeUpdate("DELETE FROM PLATA WHERE ID_Plata = ?", id) > 0;
    }

    private Plata mapRow(ResultSet rs) throws SQLException {
        Plata p = new Plata();
        p.setIdPlata(rs.getInt("ID_Plata"));
        p.setIdPolita(rs.getInt("ID_Polita"));
        p.setIdDauna(getNullableInt(rs, "ID_Dauna"));
        p.setIdMetoda(rs.getInt("ID_Metoda"));
        p.setDataPlatii(rs.getDate("Data_Platii").toLocalDate());
        p.setSuma(rs.getBigDecimal("Suma"));
        p.setTipPlata(rs.getString("Tip_Plata"));
        p.setReferintaBancara(rs.getString("Referinta_Bancara"));
        return p;
    }
}