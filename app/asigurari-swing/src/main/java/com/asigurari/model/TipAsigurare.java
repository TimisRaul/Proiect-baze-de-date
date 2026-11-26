package com.asigurari.model;

import java.math.BigDecimal;

public class TipAsigurare {
    private int idTip;
    private String denumire;
    private String descriere;
    private BigDecimal sumaMaximaAcoperita;

    public TipAsigurare() {
    }

    public TipAsigurare(int idTip, String denumire, String descriere, BigDecimal sumaMaximaAcoperita) {
        this.idTip = idTip;
        this.denumire = denumire;
        this.descriere = descriere;
        this.sumaMaximaAcoperita = sumaMaximaAcoperita;
    }

    public int getIdTip() { return idTip; }
    public void setIdTip(int idTip) { this.idTip = idTip; }

    public String getDenumire() { return denumire; }
    public void setDenumire(String denumire) { this.denumire = denumire; }

    public String getDescriere() { return descriere; }
    public void setDescriere(String descriere) { this.descriere = descriere; }

    public BigDecimal getSumaMaximaAcoperita() { return sumaMaximaAcoperita; }
    public void setSumaMaximaAcoperita(BigDecimal sumaMaximaAcoperita) { this.sumaMaximaAcoperita = sumaMaximaAcoperita; }

    @Override
    public String toString() {
        return denumire;
    }
}