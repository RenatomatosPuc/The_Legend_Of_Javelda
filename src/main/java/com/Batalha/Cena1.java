package com.Batalha;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import com.Personagens.Criaturas.Criatura;
import com.Personagens.Criaturas.Esqueleto;
import com.Personagens.Criaturas.Goblin;

public class Cena1 extends Cena {

        public Cena1(Equipe equipe, Scanner scanner, Dificuldade dificuldade) {
                super(equipe, scanner, dificuldade);
        }

        @Override
        public boolean executar() {
                escrever("==============================================",
                                "                  CENA 1",
                                "==============================================");

                escrever("O rei Bytemar lhes enviou grandes heróis e, com as ordens dele,",
                                "vocês triunfaram sobre o mal que assola Javária.",
                                "O Lich Nulo, um mago banido, quebrou o selo do andar mais",
                                "profundo das Masmorras do Heap. Ele deve ser parado a todo custo.");

                equipe.exibirParty();
                System.out.println();

                escrever("Você recebeu uma carta:",
                                "\"Foram vistos relatos de bugs na parte norte do reino.",
                                "Dizem que as cargas de suprimento não estão chegando",
                                "e que os transportadores estão desaparecendo.\"");

                perguntar("Você deseja ir para a área norte?",
                                "Os suprimentos do reino dependem disso. Você relê a carta.");

                escrever("Você chega ao portão de saída da parte norte e adentra a Floresta de Bytes.",
                                "É um lugar quieto. Nenhum som de criatura por perto,",
                                "os pássaros não cantam mais.",
                                "Você ouve grunhidos ao longe e vê marcas nas árvores,",
                                "sinal de uma tribo de goblins. Não é comum estarem tão perto.");

                escrever("Você se aproxima mais e mais e dá de cara com uma mini horda de goblins",
                                "e esqueletos com listras vermelhas pelo corpo.",
                                "Eles estão desprevenidos.");

                perguntar("Deseja iniciar o combate?",
                                "Os grunhidos ficam mais altos. Não dá para ignorar essa horda.");

                int v = dificuldade.getValor();

                List<Criatura> monstros = new ArrayList<>();
                monstros.add(new Goblin(v));
                monstros.add(new Goblin(v));
                monstros.add(new Esqueleto(v));

                if (!lutar(monstros)) {
                        return false;
                }

                escrever("Após a derrota dos monstros de erro, vocês veem, no meio da pilha de mortos,",
                                "uma bola de cristal roxa.");

                perguntar("Você deseja pegá-la?",
                                "A bola pulsa de leve, como se chamasse vocês.");

                escrever("Você se aproxima e, a cada passo, um terror invade os heróis.",
                                "Quando você a pega, ouve a voz do Lich Nulo:",
                                "\"Seus incompetentes! Não era para terem falhado!",
                                " Como pode meu plano tão bem preparado...",
                                " Bom, já que é assim, vamos ao plano de destruição.",
                                " Pelo que me parece, as coisas só funcionam se eu mesmo as faço.\"");

                escrever("O céu começa a escurecer e aparece uma contagem regressiva: 20 HORAS.");
                return true;
        }
}