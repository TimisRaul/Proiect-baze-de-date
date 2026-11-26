package com.asigurari.model;

import java.time.LocalDateTime;

public class Utilizator {
    private int idUtilizator;
    private String username;
    private String parolaHash;
    private String rol;
    private Integer idAgent;
    private Integer idClient;
    private Integer idExpert;
    private boolean activ;
    private LocalDateTime dataCreare;

    public Utilizator() {
    }

    public Utilizator(int idUtilizator, String username, String parolaHash, String rol,
                      Integer idAgent, Integer idClient, Integer idExpert,
                      boolean activ, LocalDateTime dataCreare) {
        this.idUtilizator = idUtilizator;
        this.username = username;
        this.parolaHash = parolaHash;
        this.rol = rol;
        this.idAgent = idAgent;
        this.idClient = idClient;
        this.idExpert = idExpert;
        this.activ = activ;
        this.dataCreare = dataCreare;
    }

    public int getIdUtilizator() { return idUtilizator; }
    public void setIdUtilizator(int idUtilizator) { this.idUtilizator = idUtilizator; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getParolaHash() { return parolaHash; }
    public void setParolaHash(String parolaHash) { this.parolaHash = parolaHash; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }

    public Integer getIdAgent() { return idAgent; }
    public void setIdAgent(Integer idAgent) { this.idAgent = idAgent; }

    public Integer getIdClient() { return idClient; }
    public void setIdClient(Integer idClient) { this.idClient = idClient; }

    public Integer getIdExpert() { return idExpert; }
    public void setIdExpert(Integer idExpert) { this.idExpert = idExpert; }

    public boolean isActiv() { return activ; }
    public void setActiv(boolean activ) { this.activ = activ; }

    public LocalDateTime getDataCreare() { return dataCreare; }
    public void setDataCreare(LocalDateTime dataCreare) { this.dataCreare = dataCreare; }

    @Override
    public String toString() {
        return username + " (" + rol + ")";
    }
}