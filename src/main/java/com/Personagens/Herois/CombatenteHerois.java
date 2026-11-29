package com.Personagens.Herois;

import com.Personagens.Combatente;

import com.Arsenal.InventarioPersonagem;

public interface CombatenteHerois extends Combatente {

    double atacar(Combatente target);

    double usarHabilidadeEspecial(Combatente target);

    InventarioPersonagem getInventarioPersonagem();

    double receberExperiencia(double experienciaGanha);

    void subirNivel();
}