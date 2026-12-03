package com.asigurari.model;

public class Client {

    private int idClient;
    private String nume;
    private String prenumeFirma;
    private String cnpCui;
    private String adresa;
    private String telefon;
    private String email;

    public int getIdClient() {
        return idClient;
    }

    public void setIdClient(int idClient) {
        this.idClient = idClient;
    }

    public String getNume() {
        return nume;
    }

    public void setNume(String nume) {
        this.nume = nume;
    }

    public String getPrenumeFirma() {
        return prenumeFirma;
    }

    public void setPrenumeFirma(String prenumeFirma) {
        this.prenumeFirma = prenumeFirma;
    }

    public String getCnpCui() {
        return cnpCui;
    }

    public void setCnpCui(String cnpCui) {
        this.cnpCui = cnpCui;
    }

    public String getAdresa() {
        return adresa;
    }

    public void setAdresa(String adresa) {
        this.adresa = adresa;
    }

    public String getTelefon() {
        return telefon;
    }

    public void setTelefon(String telefon) {
        this.telefon = telefon;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPrenume() {
    return prenumeFirma;
}

public void setPrenume(String prenume) {
    this.prenumeFirma = prenume;
}
}