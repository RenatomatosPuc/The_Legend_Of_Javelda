package com.Missao;

import java.util.List;

import com.Batalha.Dificuldade;
import com.Personagens.Criaturas.Goblin;
import com.Personagens.Criaturas.Dragao;

public class MissaoFloresta4 extends Missao {
    public MissaoFloresta4(Dificuldade dificuldade, int experiencia) {
        super("Floresta dos sussurros", dificuldade, experiencia, List.of(
                new Goblin(dificuldade.getValor()),
                new Dragao(dificuldade.getValor())));
    }
}