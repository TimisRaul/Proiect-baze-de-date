package com.asigurari.model;

public class Expert {
    private int idExpert;
    private String nume;
    private String prenume;
    private String specializare;
    private String telefon;
    private String email;

    public Expert() {
    }

    public Expert(int idExpert, String nume, String prenume, String specializare,
                  String telefon, String email) {
        this.idExpert = idExpert;
        this.nume = nume;
        this.prenume = prenume;
        this.specializare = specializare;
        this.telefon = telefon;
        this.email = email;
    }

    public int getIdExpert() { return idExpert; }
    public void setIdExpert(int idExpert) { this.idExpert = idExpert; }

    public String getNume() { return nume; }
    public void setNume(String nume) { this.nume = nume; }

    public String getPrenume() { return prenume; }
    public void setPrenume(String prenume) { this.prenume = prenume; }

    public String getSpecializare() { return specializare; }
    public void setSpecializare(String specializare) { this.specializare = specializare; }

    public String getTelefon() { return telefon; }
    public void setTelefon(String telefon) { this.telefon = telefon; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    @Override
    public String toString() {
        return nume + " " + prenume + " - " + specializare;
    }
}