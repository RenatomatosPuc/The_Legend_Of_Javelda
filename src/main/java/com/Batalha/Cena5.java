package com.Batalha;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import com.Personagens.Criaturas.Criatura;
import com.Personagens.Criaturas.Esqueleto;
import com.Personagens.Criaturas.LichNulo;

public class Cena5 extends Cena {

        public Cena5(Equipe equipe, Scanner scanner, Dificuldade dificuldade) {
                super(equipe, scanner, dificuldade);
        }

        @Override
        public boolean executar() {
                escrever("==============================================",
                                "                  CENA 5",
                                "==============================================");

                escrever("Vocês empurram os portões pesados e entram no andar mais profundo",
                                "das Masmorras do Heap. No centro de um círculo mágico gigante,",
                                "o Lich Nulo flutua, absorvendo a energia de todo o reino de Javária.");

                escrever("Ele olha para vocês com um sorriso debochado e diz:",
                                "\"Vocês chegaram a tempo de ver o fim de tudo. Javária será deletada agora.\"",
                                "O ritual está quase pronto e o relógio marca 5 MINUTOS.",
                                "O Lich Nulo invoca vários esqueletos para protegê-lo",
                                "enquanto solta magias das trevas no grupo.");

                System.out.println("INICIA O COMBATE FINAL CONTRA O LICH NULO!\n");

                int v = dificuldade.getValor();

                // Os esqueletos vêm primeiro: a Batalha ataca sempre o primeiro da lista.
                List<Criatura> inimigos = new ArrayList<>();
                inimigos.add(new Esqueleto(v));
                inimigos.add(new Esqueleto(v));
                inimigos.add(new LichNulo(v));

                if (lutar(inimigos)) {
                        escrever("Vocês conseguem quebrar os esqueletos de proteção e acertar um golpe crítico",
                                        "no núcleo de magia do Lich Nulo antes do tempo zerar.",
                                        "Ele solta um grito terrível enquanto o corpo se desfaz em código corrompido.",
                                        "A contagem no céu some, o sol volta a brilhar na Floresta de Bytes",
                                        "e Javária é salva da destruição total.");
                        return true;
                }

                escrever("O Lich Nulo lança uma onda de magia negra que joga todos os heróis no chão, sem forças.",
                                "A contagem regressiva chega a zero e ele olha para vocês, rindo:",
                                "\"É hora do Garbage Collector.\"",
                                "O céu zera totalmente e o mundo de Javária começa a se desintegrar",
                                "como lixo corrompido em um grande erro. Tudo vira escuridão total,",
                                "enquanto a risada do Lich ecoa pelo vazio.");
                return false;
        }
}