package com.asigurari.model;

import java.math.BigDecimal;

public class Agent {
    private int idAgent;
    private String nume;
    private String prenume;
    private String codLicenta;
    private String telefon;
    private String email;
    private BigDecimal procentComision;

    public Agent() {
    }

    public Agent(int idAgent, String nume, String prenume, String codLicenta,
                 String telefon, String email, BigDecimal procentComision) {
        this.idAgent = idAgent;
        this.nume = nume;
        this.prenume = prenume;
        this.codLicenta = codLicenta;
        this.telefon = telefon;
        this.email = email;
        this.procentComision = procentComision;
    }

    public int getIdAgent() { return idAgent; }
    public void setIdAgent(int idAgent) { this.idAgent = idAgent; }

    public String getNume() { return nume; }
    public void setNume(String nume) { this.nume = nume; }

    public String getPrenume() { return prenume; }
    public void setPrenume(String prenume) { this.prenume = prenume; }

    public String getCodLicenta() { return codLicenta; }
    public void setCodLicenta(String codLicenta) { this.codLicenta = codLicenta; }

    public String getTelefon() { return telefon; }
    public void setTelefon(String telefon) { this.telefon = telefon; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public BigDecimal getProcentComision() { return procentComision; }
    public void setProcentComision(BigDecimal procentComision) { this.procentComision = procentComision; }

    @Override
    public String toString() {
        return nume + " " + prenume + " (" + codLicenta + ")";
    }
}