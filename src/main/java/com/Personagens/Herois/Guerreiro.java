
package com.Personagens.Herois;

import com.Personagens.Combatente;
import com.Exceptions.UltimateOnRechargeException;

public class Guerreiro extends Heroi {

    private String nome;

    public Guerreiro(int n) {

        super(n, Classe.GUERREIRO);

        this.nome = "Guerreiro";

        super.setVidaMaxima(150 + (n - 1) * 15);
        super.setVidaAtual(super.getVidaMaxima());

        super.setAtaque(16 + (n - 1) * 2);
        super.setDefesa(12 + (n - 1) * 1);
        super.setEsforco(12);
    }

    public void setNome(String nome) {

        if (nome == null || nome.trim().isEmpty()) {
            this.nome = "Guerreiro";
        } else {
            this.nome = nome.trim();
        }
    }

    @Override
    public String getNome() {
        return this.nome;
    }

    @Override
    public double usarHabilidadeEspecial(Combatente target) {

        if (target == null || !target.estaVivo()) {
            System.out.println("Alvo não encontrado!");
            return 0;
        }

        try {

            consumirEsforco();
            double dano = getAtaque() * 1.5;

            System.out.println(nome + " Fez uma investida poderosa!");
            target.receberDano(dano);

            return 0;

        } catch (UltimateOnRechargeException e) {

            System.out.println("Erro: " + e.getMessage());
            return 0;
        }
    }

    @Override
    public double ataqueEspecial(Combatente target) {
        return usarHabilidadeEspecial(target);
    }

}
