package com.asigurari.model;

import java.time.LocalDate;

public class Client {
    private int idClient;
    private String nume;
    private String prenume;
    private String cnpOrCui;
    private String telefon;
    private String email;
    private LocalDate dataInregistrare;

    public Client() {
    }

    public Client(int idClient, String nume, String prenume, String cnpOrCui,
                  String telefon, String email, LocalDate dataInregistrare) {
        this.idClient = idClient;
        this.nume = nume;
        this.prenume = prenume;
        this.cnpOrCui = cnpOrCui;
        this.telefon = telefon;
        this.email = email;
        this.dataInregistrare = dataInregistrare;
    }

    public int getIdClient() { return idClient; }
    public void setIdClient(int idClient) { this.idClient = idClient; }

    public String getNume() { return nume; }
    public void setNume(String nume) { this.nume = nume; }

    public String getPrenume() { return prenume; }
    public void setPrenume(String prenume) { this.prenume = prenume; }

    public String getCnpOrCui() { return cnpOrCui; }
    public void setCnpOrCui(String cnpOrCui) { this.cnpOrCui = cnpOrCui; }

    public String getTelefon() { return telefon; }
    public void setTelefon(String telefon) { this.telefon = telefon; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public LocalDate getDataInregistrare() { return dataInregistrare; }
    public void setDataInregistrare(LocalDate dataInregistrare) { this.dataInregistrare = dataInregistrare; }

    @Override
    public String toString() {
        return nume + " " + prenume + " (" + cnpOrCui + ")";
    }
}