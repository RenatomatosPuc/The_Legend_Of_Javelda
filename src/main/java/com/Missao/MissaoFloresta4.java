package com.Missao;

import java.util.Arrays;
import com.Personagens.Criaturas.Goblin;
import com.Personagens.Criaturas.Dragao;

import com.Batalha.Dificuldade;

public class MissaoFloresta4 extends Missao {
    public MissaoFloresta4(Dificuldade dificuldade, int experiencia) {
        // O nível do Goblin acompanha o nível definido pela dificuldade.
        super("Floresta dos sussurros", dificuldade, experiencia,
            Arrays.asList(
            () -> new Goblin(dificuldade.getValor()),
                () -> new Dragao(dificuldade.getValor())
            )
        );
    }
}
