package com.asigurari.model;

public class MetodaPlata {
    private int idMetoda;
    private String denumire;
    private String descriere;
    private boolean necesitaReferinta;

    public MetodaPlata() {
    }

    public MetodaPlata(int idMetoda, String denumire, String descriere, boolean necesitaReferinta) {
        this.idMetoda = idMetoda;
        this.denumire = denumire;
        this.descriere = descriere;
        this.necesitaReferinta = necesitaReferinta;
    }

    public int getIdMetoda() { return idMetoda; }
    public void setIdMetoda(int idMetoda) { this.idMetoda = idMetoda; }

    public String getDenumire() { return denumire; }
    public void setDenumire(String denumire) { this.denumire = denumire; }

    public String getDescriere() { return descriere; }
    public void setDescriere(String descriere) { this.descriere = descriere; }

    public boolean isNecesitaReferinta() { return necesitaReferinta; }
    public void setNecesitaReferinta(boolean necesitaReferinta) { this.necesitaReferinta = necesitaReferinta; }

    @Override
    public String toString() {
        return denumire;
    }
}