package com.Missao;

import java.util.Arrays;
import com.Personagens.Criaturas.Dragao;
import com.Personagens.Criaturas.LichNulo;

import com.Batalha.Dificuldade;

public class MissaoFloresta5 extends Missao {
    public MissaoFloresta5(Dificuldade dificuldade, int experiencia) {
        // O nível do Goblin acompanha o nível definido pela dificuldade.
        super("Floresta dos sussurros", dificuldade, experiencia,
            Arrays.asList(
            () -> new LichNulo(dificuldade.getValor()),
                () -> new Dragao(1)
            )
        );
    }
}
