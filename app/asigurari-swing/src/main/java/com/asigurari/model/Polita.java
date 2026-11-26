package com.asigurari.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Polita {
    private int idPolita;
    private String nrPolita;
    private int idClient;
    private int idAgent;
    private int idTip;
    private LocalDate dataEmiterii;
    private LocalDate dataInceput;
    private LocalDate dataExpirarii;
    private BigDecimal sumaAsigurata;
    private BigDecimal primaAsigurare;
    private String stare;

    public Polita() {
    }

    public Polita(int idPolita, String nrPolita, int idClient, int idAgent, int idTip,
                  LocalDate dataEmiterii, LocalDate dataInceput, LocalDate dataExpirarii,
                  BigDecimal sumaAsigurata, BigDecimal primaAsigurare, String stare) {
        this.idPolita = idPolita;
        this.nrPolita = nrPolita;
        this.idClient = idClient;
        this.idAgent = idAgent;
        this.idTip = idTip;
        this.dataEmiterii = dataEmiterii;
        this.dataInceput = dataInceput;
        this.dataExpirarii = dataExpirarii;
        this.sumaAsigurata = sumaAsigurata;
        this.primaAsigurare = primaAsigurare;
        this.stare = stare;
    }

    public int getIdPolita() { return idPolita; }
    public void setIdPolita(int idPolita) { this.idPolita = idPolita; }

    public String getNrPolita() { return nrPolita; }
    public void setNrPolita(String nrPolita) { this.nrPolita = nrPolita; }

    public int getIdClient() { return idClient; }
    public void setIdClient(int idClient) { this.idClient = idClient; }

    public int getIdAgent() { return idAgent; }
    public void setIdAgent(int idAgent) { this.idAgent = idAgent; }

    public int getIdTip() { return idTip; }
    public void setIdTip(int idTip) { this.idTip = idTip; }

    public LocalDate getDataEmiterii() { return dataEmiterii; }
    public void setDataEmiterii(LocalDate dataEmiterii) { this.dataEmiterii = dataEmiterii; }

    public LocalDate getDataInceput() { return dataInceput; }
    public void setDataInceput(LocalDate dataInceput) { this.dataInceput = dataInceput; }

    public LocalDate getDataExpirarii() { return dataExpirarii; }
    public void setDataExpirarii(LocalDate dataExpirarii) { this.dataExpirarii = dataExpirarii; }

    public BigDecimal getSumaAsigurata() { return sumaAsigurata; }
    public void setSumaAsigurata(BigDecimal sumaAsigurata) { this.sumaAsigurata = sumaAsigurata; }

    public BigDecimal getPrimaAsigurare() { return primaAsigurare; }
    public void setPrimaAsigurare(BigDecimal primaAsigurare) { this.primaAsigurare = primaAsigurare; }

    public String getStare() { return stare; }
    public void setStare(String stare) { this.stare = stare; }

    @Override
    public String toString() {
        return nrPolita + " [" + stare + "]";
    }
}