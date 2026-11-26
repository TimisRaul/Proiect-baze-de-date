package com.asigurari.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class DosarDauna {
    private int idDauna;
    private int idPolita;
    private int idExpert;
    private LocalDate dataEveniment;
    private LocalDate dataInregistrare;
    private String descriere;
    private BigDecimal sumaSolicitata;
    private BigDecimal sumaAprobata;
    private String stadiu;

    public DosarDauna() {
    }

    public DosarDauna(int idDauna, int idPolita, int idExpert, LocalDate dataEveniment,
                       LocalDate dataInregistrare, String descriere, BigDecimal sumaSolicitata,
                       BigDecimal sumaAprobata, String stadiu) {
        this.idDauna = idDauna;
        this.idPolita = idPolita;
        this.idExpert = idExpert;
        this.dataEveniment = dataEveniment;
        this.dataInregistrare = dataInregistrare;
        this.descriere = descriere;
        this.sumaSolicitata = sumaSolicitata;
        this.sumaAprobata = sumaAprobata;
        this.stadiu = stadiu;
    }

    public int getIdDauna() { return idDauna; }
    public void setIdDauna(int idDauna) { this.idDauna = idDauna; }

    public int getIdPolita() { return idPolita; }
    public void setIdPolita(int idPolita) { this.idPolita = idPolita; }

    public int getIdExpert() { return idExpert; }
    public void setIdExpert(int idExpert) { this.idExpert = idExpert; }

    public LocalDate getDataEveniment() { return dataEveniment; }
    public void setDataEveniment(LocalDate dataEveniment) { this.dataEveniment = dataEveniment; }

    public LocalDate getDataInregistrare() { return dataInregistrare; }
    public void setDataInregistrare(LocalDate dataInregistrare) { this.dataInregistrare = dataInregistrare; }

    public String getDescriere() { return descriere; }
    public void setDescriere(String descriere) { this.descriere = descriere; }

    public BigDecimal getSumaSolicitata() { return sumaSolicitata; }
    public void setSumaSolicitata(BigDecimal sumaSolicitata) { this.sumaSolicitata = sumaSolicitata; }

    public BigDecimal getSumaAprobata() { return sumaAprobata; }
    public void setSumaAprobata(BigDecimal sumaAprobata) { this.sumaAprobata = sumaAprobata; }

    public String getStadiu() { return stadiu; }
    public void setStadiu(String stadiu) { this.stadiu = stadiu; }

    @Override
    public String toString() {
        return "Dauna #" + idDauna + " [" + stadiu + "]";
    }
}