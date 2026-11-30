package com.Batalha;

import java.util.Scanner;

public class Cena3 extends Cena {

        public Cena3(Equipe equipe, Scanner scanner, Dificuldade dificuldade) {
                super(equipe, scanner, dificuldade);
        }

        @Override
        public boolean executar() {
                escrever("==============================================",
                                "                  CENA 3",
                                "==============================================");

                escrever("Vocês pulam na fenda e caem direto nas galerias superiores",
                                "das Masmorras do Heap. O lugar está todo tomado por contaminação.",
                                "A contagem no céu ainda pode ser vista por algumas aberturas no teto:",
                                "faltam apenas 12 HORAS.");

                escrever("Vocês escutam um rugido pesado que faz a estrutura de pedra tremer toda.",
                                "No final do corredor surge um dragão de ossos, coberto pela mesma",
                                "energia vermelha e roxa do Lich Nulo.",
                                "Ele guarda a porta que desce para o andar mais profundo.",
                                "Ele solta um sopro de chamas roxas na direção de vocês.");

                perguntar("Deseja desviar e encarar o dragão?",
                                "As chamas não vão parar sozinhas. Não há para onde fugir.");
                return true;
        }
}