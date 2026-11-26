package com.asigurari.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Comision {
    private int idComision;
    private int idPolita;
    private BigDecimal procentAplicat;
    private BigDecimal sumaComision;
    private LocalDate dataCalcul;
    private String starePlata;

    public Comision() {
    }

    public Comision(int idComision, int idPolita, BigDecimal procentAplicat,
                    BigDecimal sumaComision, LocalDate dataCalcul, String starePlata) {
        this.idComision = idComision;
        this.idPolita = idPolita;
        this.procentAplicat = procentAplicat;
        this.sumaComision = sumaComision;
        this.dataCalcul = dataCalcul;
        this.starePlata = starePlata;
    }

    public int getIdComision() { return idComision; }
    public void setIdComision(int idComision) { this.idComision = idComision; }

    public int getIdPolita() { return idPolita; }
    public void setIdPolita(int idPolita) { this.idPolita = idPolita; }

    public BigDecimal getProcentAplicat() { return procentAplicat; }
    public void setProcentAplicat(BigDecimal procentAplicat) { this.procentAplicat = procentAplicat; }

    public BigDecimal getSumaComision() { return sumaComision; }
    public void setSumaComision(BigDecimal sumaComision) { this.sumaComision = sumaComision; }

    public LocalDate getDataCalcul() { return dataCalcul; }
    public void setDataCalcul(LocalDate dataCalcul) { this.dataCalcul = dataCalcul; }

    public String getStarePlata() { return starePlata; }
    public void setStarePlata(String starePlata) { this.starePlata = starePlata; }

    @Override
    public String toString() {
        return "Comision #" + idComision + " - " + sumaComision + " (" + starePlata + ")";
    }
}