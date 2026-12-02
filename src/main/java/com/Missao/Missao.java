package com.Missao;

import java.util.List;

import com.Batalha.Dificuldade;
import com.Personagens.Criaturas.Criatura;

public abstract class Missao {
    private final String nome;
    private final Dificuldade dificuldade;
    private final List<Criatura> criaturas;

    public Missao(String nome, Dificuldade dificuldade, int experiencia, List<Criatura> criaturas) {
        this.nome = nome;
        this.dificuldade = dificuldade;
        this.criaturas = criaturas;
    }

    public List<Criatura> getCriaturas() {
        return criaturas;
    }
}