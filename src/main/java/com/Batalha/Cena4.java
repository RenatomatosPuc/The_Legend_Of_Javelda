package com.Batalha;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import com.Personagens.Criaturas.Criatura;
import com.Personagens.Criaturas.Dragao;

public class Cena4 extends Cena {

        public Cena4(Equipe equipe, Scanner scanner, Dificuldade dificuldade) {
                super(equipe, scanner, dificuldade);
        }

        @Override
        public boolean executar() {
                escrever("==============================================",
                                "                  CENA 4",
                                "==============================================");

                escrever("A batalha contra o dragão é violenta.",
                                "Ele bate a cauda nas pilastras, fazendo pedras caírem sobre o grupo,",
                                "e tenta devorar vocês.");

                int v = dificuldade.getValor();
                int vidaDragao = 150 + (v - 1) * 40;

                List<Criatura> monstros = new ArrayList<>();
                monstros.add(new Dragao("Dragão de java", vidaDragao, 4 + (v - 1) * 2, 18 + (v - 1) * 4, "S", 9, v,
                                vidaDragao, true));

                if (!lutar(monstros)) {
                        return false;
                }

                escrever("Unindo suas forças, vocês acertam o ponto fraco no peito dele,",
                                "onde a energia do erro brilhava.",
                                "O dragão cai desmoronando em ossos e libera a passagem do portão selado.",
                                "O relógio no céu marca apenas 1 HORA restante.",
                                "A aura de pavor fica tão forte que é difícil até respirar.");

                perguntar("Vocês desejam abrir o portão final do selo?",
                                "Resta apenas uma hora. Voltar agora seria condenar Javária.");
                return true;
        }
}