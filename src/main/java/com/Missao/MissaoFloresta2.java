package com.Missao;

import java.util.List;
import com.Personagens.Criaturas.Esqueleto;

import com.Batalha.Dificuldade;

public class MissaoFloresta2 extends Missao {
    public MissaoFloresta2(Dificuldade dificuldade, int experiencia) {
        // O nível do Goblin acompanha o nível definido pela dificuldade.
        super("Floresta dos sussuros", dificuldade, experiencia, List.of(() -> new Esqueleto(dificuldade.getValor())));
    }
}
