package com.Missao;

import java.util.List;

import com.Batalha.Dificuldade;
import com.Personagens.Criaturas.Goblin;
import com.Personagens.Criaturas.Esqueleto;

public class MissaoFloresta3 extends Missao {
    public MissaoFloresta3(Dificuldade dificuldade, int experiencia) {
        super("Floresta dos sussurros", dificuldade, experiencia, List.of(
                new Goblin(dificuldade.getValor()),
                new Goblin(dificuldade.getValor()),
                new Esqueleto(dificuldade.getValor()),
                new Goblin(dificuldade.getValor()),
                new Esqueleto(dificuldade.getValor()),
                new Goblin(dificuldade.getValor())));
    }
}