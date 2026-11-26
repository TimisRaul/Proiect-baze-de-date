package com.asigurari.model;

import java.math.BigDecimal;

public class Beneficiar {
    private int idBeneficiar;
    private int idPolita;
    private String nume;
    private String prenume;
    private String cnp;
    private String relatieCuAsiguratul;
    private BigDecimal procentBeneficiu;

    public Beneficiar() {
    }

    public Beneficiar(int idBeneficiar, int idPolita, String nume, String prenume,
                      String cnp, String relatieCuAsiguratul, BigDecimal procentBeneficiu) {
        this.idBeneficiar = idBeneficiar;
        this.idPolita = idPolita;
        this.nume = nume;
        this.prenume = prenume;
        this.cnp = cnp;
        this.relatieCuAsiguratul = relatieCuAsiguratul;
        this.procentBeneficiu = procentBeneficiu;
    }

    public int getIdBeneficiar() { return idBeneficiar; }
    public void setIdBeneficiar(int idBeneficiar) { this.idBeneficiar = idBeneficiar; }

    public int getIdPolita() { return idPolita; }
    public void setIdPolita(int idPolita) { this.idPolita = idPolita; }

    public String getNume() { return nume; }
    public void setNume(String nume) { this.nume = nume; }

    public String getPrenume() { return prenume; }
    public void setPrenume(String prenume) { this.prenume = prenume; }

    public String getCnp() { return cnp; }
    public void setCnp(String cnp) { this.cnp = cnp; }

    public String getRelatieCuAsiguratul() { return relatieCuAsiguratul; }
    public void setRelatieCuAsiguratul(String relatieCuAsiguratul) { this.relatieCuAsiguratul = relatieCuAsiguratul; }

    public BigDecimal getProcentBeneficiu() { return procentBeneficiu; }
    public void setProcentBeneficiu(BigDecimal procentBeneficiu) { this.procentBeneficiu = procentBeneficiu; }

    @Override
    public String toString() {
        return nume + " " + prenume + " (" + procentBeneficiu + "%)";
    }
}