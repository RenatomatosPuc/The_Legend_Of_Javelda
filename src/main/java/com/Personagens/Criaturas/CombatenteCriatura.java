package com.Personagens.Criaturas;

import com.Personagens.Combatente;

public interface CombatenteCriatura extends Combatente {

    double atacar(Combatente target);

    double ataqueEspecial(Combatente target);

    void soltarLoot();

    double getXp();
}