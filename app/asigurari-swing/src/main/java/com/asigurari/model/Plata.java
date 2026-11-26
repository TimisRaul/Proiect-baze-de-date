package com.asigurari.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Plata {
    private int idPlata;
    private Integer idPolita;
    private Integer idDauna;
    private int idMetoda;
    private LocalDate dataPlatii;
    private BigDecimal suma;
    private String tipPlata;
    private String referintaBancara;

    public Plata() {
    }

    public Plata(int idPlata, Integer idPolita, Integer idDauna, int idMetoda,
                 LocalDate dataPlatii, BigDecimal suma, String tipPlata, String referintaBancara) {
        this.idPlata = idPlata;
        this.idPolita = idPolita;
        this.idDauna = idDauna;
        this.idMetoda = idMetoda;
        this.dataPlatii = dataPlatii;
        this.suma = suma;
        this.tipPlata = tipPlata;
        this.referintaBancara = referintaBancara;
    }

    public int getIdPlata() { return idPlata; }
    public void setIdPlata(int idPlata) { this.idPlata = idPlata; }

    public Integer getIdPolita() { return idPolita; }
    public void setIdPolita(Integer idPolita) { this.idPolita = idPolita; }

    public Integer getIdDauna() { return idDauna; }
    public void setIdDauna(Integer idDauna) { this.idDauna = idDauna; }

    public int getIdMetoda() { return idMetoda; }
    public void setIdMetoda(int idMetoda) { this.idMetoda = idMetoda; }

    public LocalDate getDataPlatii() { return dataPlatii; }
    public void setDataPlatii(LocalDate dataPlatii) { this.dataPlatii = dataPlatii; }

    public BigDecimal getSuma() { return suma; }
    public void setSuma(BigDecimal suma) { this.suma = suma; }

    public String getTipPlata() { return tipPlata; }
    public void setTipPlata(String tipPlata) { this.tipPlata = tipPlata; }

    public String getReferintaBancara() { return referintaBancara; }
    public void setReferintaBancara(String referintaBancara) { this.referintaBancara = referintaBancara; }

    @Override
    public String toString() {
        return "Plata #" + idPlata + " - " + suma + " (" + tipPlata + ")";
    }
}