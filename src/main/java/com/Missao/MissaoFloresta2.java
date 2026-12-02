package com.Missao;

import java.util.List;

import com.Batalha.Dificuldade;
import com.Personagens.Criaturas.Esqueleto;

public class MissaoFloresta2 extends Missao {
    public MissaoFloresta2(Dificuldade dificuldade, int experiencia) {
        super("Floresta dos sussuros", dificuldade, experiencia, List.of(
                new Esqueleto(dificuldade.getValor())));
    }
}