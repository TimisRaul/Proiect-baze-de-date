package com.asigurari.model;

import java.time.LocalDateTime;

public class Notificare {
    private int idNotificare;
    private int idClient;
    private String canal;
    private String tipNotificare;
    private String mesaj;
    private LocalDateTime dataTrimiterii;
    private String status;

    public Notificare() {
    }

    public Notificare(int idNotificare, int idClient, String canal, String tipNotificare,
                      String mesaj, LocalDateTime dataTrimiterii, String status) {
        this.idNotificare = idNotificare;
        this.idClient = idClient;
        this.canal = canal;
        this.tipNotificare = tipNotificare;
        this.mesaj = mesaj;
        this.dataTrimiterii = dataTrimiterii;
        this.status = status;
    }

    public int getIdNotificare() { return idNotificare; }
    public void setIdNotificare(int idNotificare) { this.idNotificare = idNotificare; }

    public int getIdClient() { return idClient; }
    public void setIdClient(int idClient) { this.idClient = idClient; }

    public String getCanal() { return canal; }
    public void setCanal(String canal) { this.canal = canal; }

    public String getTipNotificare() { return tipNotificare; }
    public void setTipNotificare(String tipNotificare) { this.tipNotificare = tipNotificare; }

    public String getMesaj() { return mesaj; }
    public void setMesaj(String mesaj) { this.mesaj = mesaj; }

    public LocalDateTime getDataTrimiterii() { return dataTrimiterii; }
    public void setDataTrimiterii(LocalDateTime dataTrimiterii) { this.dataTrimiterii = dataTrimiterii; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return "[" + canal + "] " + tipNotificare + " (" + status + ")";
    }
}