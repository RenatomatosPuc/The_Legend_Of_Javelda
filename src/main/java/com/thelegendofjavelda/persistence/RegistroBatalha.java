package com.thelegendofjavelda.persistence;

import java.util.List;

import com.Personagens.Herois.Heroi;

public class RegistroBatalha {
    private String data;
    private List<Heroi> herois;
    private String missao;
    private Resultado resultado;
    private int turnos;
    private String recompensas;

    public RegistroBatalha(String data, List<Heroi> herois, String missao, Resultado resultado, int turnos, String recompensas) {
        this.data = data;
        this.herois = herois;
        this.missao = missao;
        this.resultado = resultado;
        this.turnos = turnos;
        this.recompensas = recompensas;
    }

    public RegistroBatalha() {
        // Construtor padrão necessário para frameworks de persistência
    }

    public String getData() {return data;}

    public List<Heroi> getHerois() {return herois;}

    public String getMissao() {return missao;}

    public Resultado getResultado() {return resultado;}

    public int getTurnos() {return turnos;}

    public String getRecompensas() {return recompensas;}

    public void setData(String data) {this.data = data;}

    public void setHerois(List<Heroi> herois) {this.herois = herois;}

    public void setMissao(String missao) {this.missao = missao;}

    public void setResultado(Resultado resultado) {this.resultado = resultado;}

    public void setTurnos(int turnos) {this.turnos = turnos;}

    public void setRecompensas(String recompensas) {this.recompensas = recompensas;}


    
}
