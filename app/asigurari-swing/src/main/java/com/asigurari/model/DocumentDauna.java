package com.asigurari.model;

import java.time.LocalDateTime;

public class DocumentDauna {
    private int idDocument;
    private int idDauna;
    private String numeFisier;
    private String tipDocument;
    private String caleFisier;
    private LocalDateTime dataIncarcare;

    public DocumentDauna() {
    }

    public DocumentDauna(int idDocument, int idDauna, String numeFisier, String tipDocument,
                         String caleFisier, LocalDateTime dataIncarcare) {
        this.idDocument = idDocument;
        this.idDauna = idDauna;
        this.numeFisier = numeFisier;
        this.tipDocument = tipDocument;
        this.caleFisier = caleFisier;
        this.dataIncarcare = dataIncarcare;
    }

    public int getIdDocument() { return idDocument; }
    public void setIdDocument(int idDocument) { this.idDocument = idDocument; }

    public int getIdDauna() { return idDauna; }
    public void setIdDauna(int idDauna) { this.idDauna = idDauna; }

    public String getNumeFisier() { return numeFisier; }
    public void setNumeFisier(String numeFisier) { this.numeFisier = numeFisier; }

    public String getTipDocument() { return tipDocument; }
    public void setTipDocument(String tipDocument) { this.tipDocument = tipDocument; }

    public String getCaleFisier() { return caleFisier; }
    public void setCaleFisier(String caleFisier) { this.caleFisier = caleFisier; }

    public LocalDateTime getDataIncarcare() { return dataIncarcare; }
    public void setDataIncarcare(LocalDateTime dataIncarcare) { this.dataIncarcare = dataIncarcare; }

    @Override
    public String toString() {
        return numeFisier + " (" + tipDocument + ")";
    }
}