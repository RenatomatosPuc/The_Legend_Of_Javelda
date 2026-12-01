package com.Personagens.Herois;

import com.Personagens.Combatente;
import com.Personagens.Personagem;
import com.Exceptions.UltimateOnRechargeException;

public class Clerigo extends Heroi {

    private String nome;

    public Clerigo(int n) {

        super(n, Classe.CLERIGO);

        this.nome = "Clerigo";

        super.setVidaMaxima(120 + (n - 1) * 12);
        super.setVidaAtual(super.getVidaMaxima());

        super.setAtaque(10 + (n - 1) * 1);
        super.setDefesa(8 + (n - 1) * 1);
        super.setEsforco(8);
    }

    public void setNome(String nome) {

        if (nome == null || nome.trim().isEmpty()) {
            this.nome = "Clerigo";
        } else {
            this.nome = nome.trim();
        }
    }

    @Override
    public String getNome() {
        return this.nome;
    }

    // Habilidade especial: cura o aliado escolhido
    @Override
    public double usarHabilidadeEspecial(Combatente target) {

        if (target == null || !target.estaVivo()) {
            System.out.println("Alvo não encontrado!");
            return 0;
        }

        if (!(target instanceof Personagem aliado)) {
            System.out.println("Esse alvo não pode ser curado!");
            return 0;
        }

        try {

            consumirEsforco();

            // A cura cresce com o nível do clérigo
            double cura = 30 + (getNivel() - 1) * 5;

            double vidaAntes = aliado.getVidaAtual();
            // setVidaAtual já limita a cura à vida máxima
            aliado.setVidaAtual(vidaAntes + cura);
            double curado = aliado.getVidaAtual() - vidaAntes;

            System.out.println(nome + " curou " + aliado.getNome() + " em " + curado + " de vida!");
            System.out.println(aliado.getNome() + " agora tem " + aliado.getVidaAtual() + " de vida.");

            return curado;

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

}
