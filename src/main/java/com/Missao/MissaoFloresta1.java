package com.Missao;

import java.util.List;

import com.Batalha.Dificuldade;
import com.Personagens.Criaturas.Goblin;
import com.Personagens.Criaturas.Esqueleto;

public class MissaoFloresta1 extends Missao {
    public MissaoFloresta1(Dificuldade dificuldade, int experiencia) {
        super("Floresta dos sussuros", dificuldade, experiencia, List.of(
                new Goblin(dificuldade.getValor()),
                new Esqueleto(dificuldade.getValor()),
                new Esqueleto(dificuldade.getValor()),
                new Esqueleto(dificuldade.getValor())));
    }
}