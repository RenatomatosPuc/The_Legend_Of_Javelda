package com.Batalha;

import java.util.Scanner;

import com.Personagens.Herois.Heroi;

public class Aventura {

    // Menu de dificuldade no início da Aventura.
    public static Dificuldade escolherDificuldade(Scanner scanner) {
        while (true) {
            System.out.println("Escolha a dificuldade:");
            System.out.println("1 - Fácil");
            System.out.println("2 - Médio");
            System.out.println("3 - Difícil");
            System.out.print("Opção: ");

            switch (scanner.nextLine().trim()) {
                case "1" -> {
                    return Dificuldade.FACIL;
                }
                case "2" -> {
                    return Dificuldade.MEDIO;
                }
                case "3" -> {
                    return Dificuldade.DIFICIL;
                }
                default -> System.out.println("Opção inválida.\n");
            }
        }
    }

    // Roda as 5 cenas na ordem. Para na primeira derrota.
    public static boolean jogar(Equipe equipe, Scanner scanner) {
        Dificuldade dificuldade = escolherDificuldade(scanner);
        System.out.println();

        Cena[] cenas = {
                new Cena1(equipe, scanner, dificuldade),
                new Cena2(equipe, scanner, dificuldade),
                new Cena3(equipe, scanner, dificuldade),
                new Cena4(equipe, scanner, dificuldade),
                new Cena5(equipe, scanner, dificuldade)
        };

        for (Cena cena : cenas) {
            if (!cena.executar()) {
                System.out.println("=== FIM DE Aventura ===");
                return false;
            }
        
            for (Heroi heroi : equipe.getHerois()) {
                heroi.recuperarVida();
            }
        }
        System.out.println("=== VITÓRIA! ===");
        return true;
    }
}