package com.asigurari.model;

import java.math.BigDecimal;

public class BunAsigurat {
    private int idBun;
    private int idPolita;
    private String tipBun;
    private String descriere;
    private String adresaLocatie;
    private String serieIdentificare;
    private BigDecimal valoareEstimata;

    public BunAsigurat() {
    }

    public BunAsigurat(int idBun, int idPolita, String tipBun, String descriere,
                       String adresaLocatie, String serieIdentificare, BigDecimal valoareEstimata) {
        this.idBun = idBun;
        this.idPolita = idPolita;
        this.tipBun = tipBun;
        this.descriere = descriere;
        this.adresaLocatie = adresaLocatie;
        this.serieIdentificare = serieIdentificare;
        this.valoareEstimata = valoareEstimata;
    }

    public int getIdBun() { return idBun; }
    public void setIdBun(int idBun) { this.idBun = idBun; }

    public int getIdPolita() { return idPolita; }
    public void setIdPolita(int idPolita) { this.idPolita = idPolita; }

    public String getTipBun() { return tipBun; }
    public void setTipBun(String tipBun) { this.tipBun = tipBun; }

    public String getDescriere() { return descriere; }
    public void setDescriere(String descriere) { this.descriere = descriere; }

    public String getAdresaLocatie() { return adresaLocatie; }
    public void setAdresaLocatie(String adresaLocatie) { this.adresaLocatie = adresaLocatie; }

    public String getSerieIdentificare() { return serieIdentificare; }
    public void setSerieIdentificare(String serieIdentificare) { this.serieIdentificare = serieIdentificare; }

    public BigDecimal getValoareEstimata() { return valoareEstimata; }
    public void setValoareEstimata(BigDecimal valoareEstimata) { this.valoareEstimata = valoareEstimata; }

    @Override
    public String toString() {
        return tipBun + (serieIdentificare != null ? " (" + serieIdentificare + ")" : "");
    }
}