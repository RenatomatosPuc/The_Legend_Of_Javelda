package com.Batalha;

import java.util.List;
import java.util.Scanner;

import com.Personagens.Criaturas.Criatura;

public abstract class Cena {

    protected final Equipe equipe;
    protected final Scanner scanner;
    protected final Dificuldade dificuldade;

    protected Cena(Equipe equipe, Scanner scanner, Dificuldade dificuldade) {
        this.equipe = equipe;
        this.scanner = scanner;
        this.dificuldade = dificuldade;
    }

    // Retorna true se a equipe sobreviveu e a história pode continuar.
    public abstract boolean executar();

    // Imprime as linhas da narração com uma linha em branco no final.
    protected void escrever(String... linhas) {
        for (String linha : linhas) {
            System.out.println(linha);
        }
        System.out.println();
    }

    // Pergunta sim/não. Se responder "não", mostra o texto e pergunta de novo.
    protected boolean perguntar(String pergunta, String textoSeNao) {
        while (true) {
            System.out.print(pergunta + " (s/n): ");
            String resposta = scanner.nextLine().trim().toLowerCase();

            if (resposta.equals("s") || resposta.equals("sim")) {
                System.out.println();
                return true;
            }
            if (resposta.equals("n") || resposta.equals("nao") || resposta.equals("não")) {
                System.out.println(textoSeNao);
            } else {
                System.out.println("Responda com s ou n.");
            }
        }
    }

    // Roda uma batalha completa. Retorna true se a equipe venceu.
    protected boolean lutar(List<Criatura> criaturas) {
        Batalha batalha = new Batalha(equipe.getHerois(), criaturas);
        batalha.iniciarBatalha();
        System.out.println();
        return batalha.equipeVenceu();
    }
}