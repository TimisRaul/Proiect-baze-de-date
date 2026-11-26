package com.asigurari.model;

import java.time.LocalDateTime;

public class IstoricStatusPolita {
    private int idIstoric;
    private int idPolita;
    private String stareVeche;
    private String stareNoua;
    private LocalDateTime dataOra;
    private String motiv;

    public IstoricStatusPolita() {
    }

    public IstoricStatusPolita(int idIstoric, int idPolita, String stareVeche,
                                String stareNoua, LocalDateTime dataOra, String motiv) {
        this.idIstoric = idIstoric;
        this.idPolita = idPolita;
        this.stareVeche = stareVeche;
        this.stareNoua = stareNoua;
        this.dataOra = dataOra;
        this.motiv = motiv;
    }

    public int getIdIstoric() { return idIstoric; }
    public void setIdIstoric(int idIstoric) { this.idIstoric = idIstoric; }

    public int getIdPolita() { return idPolita; }
    public void setIdPolita(int idPolita) { this.idPolita = idPolita; }

    public String getStareVeche() { return stareVeche; }
    public void setStareVeche(String stareVeche) { this.stareVeche = stareVeche; }

    public String getStareNoua() { return stareNoua; }
    public void setStareNoua(String stareNoua) { this.stareNoua = stareNoua; }

    public LocalDateTime getDataOra() { return dataOra; }
    public void setDataOra(LocalDateTime dataOra) { this.dataOra = dataOra; }

    public String getMotiv() { return motiv; }
    public void setMotiv(String motiv) { this.motiv = motiv; }

    @Override
    public String toString() {
        return stareVeche + " -> " + stareNoua;
    }
}