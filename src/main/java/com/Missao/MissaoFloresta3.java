package com.Missao;

import java.util.Arrays;
import com.Personagens.Criaturas.Goblin;
import com.Personagens.Criaturas.Esqueleto;
import com.Batalha.Dificuldade;

public class MissaoFloresta3 extends Missao {
    public MissaoFloresta3(Dificuldade dificuldade, int experiencia) {
        // O nível do Goblin acompanha o nível definido pela dificuldade.
        super("Floresta dos sussurros", dificuldade, experiencia,
            Arrays.asList(
                () -> new Goblin(dificuldade.getValor()),
                () -> new Goblin(dificuldade.getValor()),
                () -> new Esqueleto(dificuldade.getValor()),
                () -> new Goblin(dificuldade.getValor()),
                () -> new Esqueleto(dificuldade.getValor()),
                () -> new Goblin(dificuldade.getValor())
            )
        );
    }
}
