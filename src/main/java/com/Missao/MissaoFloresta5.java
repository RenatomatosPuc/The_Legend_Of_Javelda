package com.Missao;

import java.util.List;

import com.Batalha.Dificuldade;
import com.Personagens.Criaturas.Dragao;
import com.Personagens.Criaturas.LichNulo;

public class MissaoFloresta5 extends Missao {
    public MissaoFloresta5(Dificuldade dificuldade, int experiencia) {
        super("Floresta dos sussurros", dificuldade, experiencia, List.of(
                new LichNulo(dificuldade.getValor()),
                new Dragao(1)));
    }
}