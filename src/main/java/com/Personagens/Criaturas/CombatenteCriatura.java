package com.Personagens.Criaturas;

import com.Personagens.Combatente;

public interface CombatenteCriatura extends Combatente {

    double atacar(Combatente target);

    double usarHabilidadeEspecial(Combatente target);

    void soltarLoot();

    double getXp();
}
