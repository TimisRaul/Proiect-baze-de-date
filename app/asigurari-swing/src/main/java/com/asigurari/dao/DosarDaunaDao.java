package com.asigurari.dao;

import com.asigurari.model.DosarDauna;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.List;
import java.util.Optional;

public class DosarDaunaDao extends BaseDao<DosarDauna> {

    public List<DosarDauna> findAll() throws SQLException {
        return queryList("SELECT * FROM DOSAR_DAUNA ORDER BY ID_Dauna", this::mapRow);
    }

    public Optional<DosarDauna> findById(int id) throws SQLException {
        return queryOne("SELECT * FROM DOSAR_DAUNA WHERE ID_Dauna = ?", this::mapRow, id);
    }

    public int insert(DosarDauna d) throws SQLException {
        String sql = "INSERT INTO DOSAR_DAUNA (ID_Polita, ID_Expert, Data_Eveniment, Data_Inregistrare, " +
                     "Descriere, Suma_Solicitata, Suma_Aprobata, Stadiu) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        int id = insertWithKey(sql, ps -> {
            ps.setInt(1, d.getIdPolita());
            ps.setObject(2, d.getIdExpert(), Types.INTEGER);
            ps.setDate(3, Date.valueOf(d.getDataEveniment()));
            ps.setDate(4, Date.valueOf(d.getDataInregistrare()));
            ps.setString(5, d.getDescriere());
            ps.setBigDecimal(6, d.getSumaSolicitata());
            ps.setBigDecimal(7, d.getSumaAprobata());
            ps.setString(8, d.getStadiu());
        });
        d.setIdDauna(id);
        return id;
    }

    public boolean update(DosarDauna d) throws SQLException {
        String sql = "UPDATE DOSAR_DAUNA SET ID_Polita = ?, ID_Expert = ?, Data_Eveniment = ?, " +
                     "Data_Inregistrare = ?, Descriere = ?, Suma_Solicitata = ?, Suma_Aprobata = ?, " +
                     "Stadiu = ? WHERE ID_Dauna = ?";
        return executeUpdate(sql, d.getIdPolita(), d.getIdExpert(),
                Date.valueOf(d.getDataEveniment()), Date.valueOf(d.getDataInregistrare()),
                d.getDescriere(), d.getSumaSolicitata(), d.getSumaAprobata(),
                d.getStadiu(), d.getIdDauna()) > 0;
    }

    public boolean deleteById(int id) throws SQLException {
        return executeUpdate("DELETE FROM DOSAR_DAUNA WHERE ID_Dauna = ?", id) > 0;
    }

    private DosarDauna mapRow(ResultSet rs) throws SQLException {
        DosarDauna d = new DosarDauna();
        d.setIdDauna(rs.getInt("ID_Dauna"));
        d.setIdPolita(rs.getInt("ID_Polita"));
        d.setIdExpert(getNullableInt(rs, "ID_Expert"));
        d.setDataEveniment(rs.getDate("Data_Eveniment").toLocalDate());
        d.setDataInregistrare(rs.getDate("Data_Inregistrare").toLocalDate());
        d.setDescriere(rs.getString("Descriere"));
        d.setSumaSolicitata(rs.getBigDecimal("Suma_Solicitata"));
        d.setSumaAprobata(rs.getBigDecimal("Suma_Aprobata"));
        d.setStadiu(rs.getString("Stadiu"));
        return d;
    }
}