
package com.Personagens.Herois;

import com.Exceptions.UltimateOnRechargeException;
import com.Personagens.Combatente;

public class Arqueiro extends Heroi {

    private String nome;

    public Arqueiro(int n) {

        super(n, Classe.ARQUEIRO);

        super.setVidaMaxima(100 + (n - 1) * 10);
        super.setVidaAtual(super.getVidaMaxima());

        super.setAtaque(15 + (n - 1) * 2);
        super.setDefesa(5 + (n - 1) * 1);
        super.setEsforco(10);
    }

    public void setNome(String nome) {

        if (nome == null || nome.trim().isEmpty()) {
            this.nome = "Arqueiro";
        } else {
            this.nome = nome.trim();
        }
    }

    @Override
    public String getNome() {
        return this.nome;
    }

    // Habilidade especial
    @Override
    public double usarHabilidadeEspecial(Combatente target) {

        if (target == null || !target.estaVivo()) {
            System.out.println("Alvo não encontrado!");
            return 0;
        }

        try {

            consumirEsforco();
            double dano = getAtaque() + 20;

            System.out.println(nome + " atirou uma flecha de fogo!");

            return 0;

        } catch (UltimateOnRechargeException e) {

            System.out.println("Erro: " + e.getMessage());

            return 0;
        }
    }

    // Método exigido pela interface Combatente
    @Override
    public double ataqueEspecial(Combatente target) {
        return usarHabilidadeEspecial(target);
    }

    @Override
    public double atacar(Combatente target) {

        throw new UnsupportedOperationException("Unimplemented method 'atacar'");
    }
}
