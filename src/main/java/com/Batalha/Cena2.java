package com.Batalha;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import com.Personagens.Criaturas.Criatura;
import com.Personagens.Criaturas.Esqueleto;
import com.Personagens.Criaturas.Goblin;

public class Cena2 extends Cena {

        public Cena2(Equipe equipe, Scanner scanner, Dificuldade dificuldade) {
                super(equipe, scanner, dificuldade);
        }

        @Override
        public boolean executar() {
                escrever("==============================================",
                                "                  CENA 2",
                                "==============================================");

                escrever("Vocês decidem continuar correndo pela floresta antes que o tempo acabe,",
                                "mas os corpos dos goblins e esqueletos no chão começam a derreter",
                                "e viram uma poça de lodo vermelho.",
                                "De repente, eles se levantam de novo, mais fortes,",
                                "com os olhos brilhando em erro. A batalha recomeça, e é muito mais brutal.");

                escrever("Os goblins avançam rápido tentando cercar vocês com adagas sujas,",
                                "enquanto os esqueletos usam seus próprios ossos afiados como espadas.",
                                "Vocês precisam usar todas as suas habilidades e magias para derrotá-los de vez.");

                // Voltam mais fortes: um degrau acima da Cena 1.
                int v = dificuldade.getValor() + 1;

                List<Criatura> monstros = new ArrayList<>();
                monstros.add(new Goblin(v));
                monstros.add(new Goblin(v));
                monstros.add(new Esqueleto(v));
                monstros.add(new Esqueleto(v));

                if (!lutar(monstros)) {
                        return false;
                }

                escrever("Após quebrar o último esqueleto, o chão abre uma fenda",
                                "e sai uma fumaça roxa.");

                perguntar("Vocês desejam entrar na fenda para cortar caminho até o Heap?",
                                "O relógio no céu não para. Cortar caminho parece a única saída.");
                return true;
        }
}