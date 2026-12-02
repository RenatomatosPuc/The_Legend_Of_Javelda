package com.Batalha;

import com.Personagens.Combatente;
import com.Personagens.Personagem;
import com.Personagens.Criaturas.Criatura;
import com.Personagens.Herois.Heroi;
import com.vaadin.flow.component.notification.Notification;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class Batalha {

    // Mantém os combatentes, o registro e o estado da batalha atual.
    private Equipe equipeOriginal;
    private final List<Heroi> party;
    private final List<Criatura> criaturas;
    private final List<String> log = new ArrayList<>();
    private int indexHeroiAtual = 0;
    private int turnos = 0;
    // ALTERAÇÃO: usado para sortear qual herói cada criatura ataca.
    private final Random random = new Random();

    private double xpTotal;
    private boolean xpDistribuido = false;

    public Batalha(List<Heroi> herois, List<Criatura> criaturas) {
        if (herois == null || criaturas == null) {
            throw new IllegalArgumentException("Heróis e criaturas não podem ser nulos.");
        }
        this.party = new ArrayList<>(herois);
        this.criaturas = new ArrayList<>(criaturas);
    }

    // A batalha termina quando um dos lados não tem mais combatentes ativos.
    public boolean terminou() {
        return party.isEmpty() || criaturas.isEmpty();
    }

    public boolean equipeVenceu() {
        return terminou() && !party.isEmpty();
    }

    public List<Heroi> getHerois() {
        return Collections.unmodifiableList(party);
    }

    public int getTurnos() {
        return turnos;
    }

    // Retorna o herói que deve escolher uma ação neste momento.
    public Heroi getHeroiAtual() {
        pularHeroisDerrotados();
        if (party.isEmpty() || criaturas.isEmpty()) {
            return null;
        }
        return party.get(indexHeroiAtual);
    }

    public List<Criatura> getCriaturas() {
        return Collections.unmodifiableList(criaturas);
    }

    public double getXpTotal() {
        return xpTotal;
    }

    public List<String> getLog() {
        return Collections.unmodifiableList(log);
    }

    // Remove da equipe de combate os heróis derrotados a partir do índice atual.
    public void pularHeroisDerrotados() {
        while (indexHeroiAtual < party.size() && !party.get(indexHeroiAtual).estaVivo()) {
            party.remove(indexHeroiAtual);
        }
    }

    // Roda a batalha inteira (útil no console)
    public void iniciarBatalha() {
        registrar("A BATALHA COMEÇOU!");
        while (!terminou()) {
            executarRodada();
        }
        if (terminou()) {
            finalizar();
            return;
        }
    }

    // Executa a ação escolhida para o herói atual e avança o fluxo dos turnos.
    public void executarAcaoHeroiAtual(Acao acao, Personagem alvo) {
        Heroi heroiAtual = getHeroiAtual();

        // LOGS DE DEPURO (Olhe o terminal da sua IDE ao clicar em confirmar)
        System.out.println("DEBUG Batalha -> Ação recebida: " + acao);
        System.out.println("DEBUG Batalha -> Herói atual: " + (heroiAtual != null ? heroiAtual.getNome() : "NULO"));
        System.out.println("DEBUG Batalha -> Alvo selecionado: " + (alvo != null ? alvo.getNome() : "NULO"));

        if (heroiAtual == null || alvo == null) {
            System.out.println("DEBUG Batalha -> Ação cancelada: Herói ou Alvo é nulo!");
            return;
        }

        switch (acao) {
            case ATACAR -> {
                double dano = heroiAtual.atacar(alvo);
                registrar(heroiAtual.getNome() + " atacou " + alvo.getNome() + " causando " + dano + " de dano.");
            }
            case HABILIDADE -> {
                heroiAtual.usarHabilidadeEspecial(alvo);
                registrar(heroiAtual.getNome() + " usou sua habilidade especial em " + alvo.getNome() + "!");
            }
            case ITEM -> {
                if (heroiAtual.getItemSelecionado() != null) {
                    registrar(heroiAtual.getNome() + " usou o item " + heroiAtual.getItemSelecionado().getNome()
                            + " em " + alvo.getNome() + ".");
                    heroiAtual.usarItemSelecionado(alvo);
                } else {
                    registrar(heroiAtual.getNome() + " tentou usar um item, mas nenhum está selecionado.");
                }
            }
        }

        processarCriaturasDerrotadas();

        indexHeroiAtual++;
        pularHeroisDerrotados();
        this.turnos++;

        if (!terminou() && indexHeroiAtual >= party.size()) {
            turnoCriaturas();
            indexHeroiAtual = 0;
            pularHeroisDerrotados();
        }

        if (terminou()) {
            finalizar();
        }
    }

    // Concede XP e loot e remove da lista qualquer criatura derrotada.
    public void processarCriaturasDerrotadas() {
        for (Criatura criatura : new ArrayList<>(criaturas)) {
            if (!criatura.estaVivo()) {
                double xp = criatura.getXp();
                xpTotal += xp;
                registrar(criatura.getNome() + " foi derrotada! (+" + xp + " XP)");
                criatura.soltarLoot();
                criaturas.remove(criatura);
            }
        }
    }

    // Monta os alvos que podem ser escolhidos para a ação informada.
    public List<Personagem> getAlvosValidos(Acao acao, Heroi heroi) {
        List<Personagem> alvos = new ArrayList<>();
        switch (acao) {
            case ATACAR -> {
                alvos.addAll(
                        criaturas.stream()
                                .filter(Criatura::estaVivo)
                                .toList());
            }
            case HABILIDADE -> {
                if (heroi.getClasse() == com.Personagens.Herois.Classe.CLERIGO) {
                    party.stream()
                            .filter(Heroi::estaVivo)
                            .forEach(alvos::add);
                } else {
                    criaturas.stream()
                            .filter(Criatura::estaVivo)
                            .forEach(alvos::add);
                }
            }
            case ITEM -> {
                if (heroi.getItemSelecionado().getTipo() == com.Arsenal.Itens.Tipo.CURA) {
                    party.stream()
                            .filter(Heroi::estaVivo)
                            .forEach(alvos::add);
                } else {
                    criaturas.stream()
                            .filter(Criatura::estaVivo)
                            .forEach(alvos::add);
                }
            }
        }
        return alvos;
    }

    public void executarRodada() {
        if (terminou()) {
            finalizar();
            return;
        }
        turnoHerois();
        if (!terminou()) {
            turnoCriaturas();
        }
        if (terminou()) {
            finalizar();
        }
    }

    private void turnoHerois() {
        registrar("=== TURNO DOS HERÓIS ===");

        for (Heroi heroi : new ArrayList<>(party)) {
            if (criaturas.isEmpty())
                break;

            if (!heroi.estaVivo()) {
                party.remove(heroi);
                continue;
            }

            Criatura alvo = criaturas.get(0);
            double dano = heroi.atacar(alvo);
            registrar(heroi.getNome() + " atacou " + alvo.getNome()
                    + " causando " + dano + " de dano.");

            if (!alvo.estaVivo()) {
                double xp = alvo.getXp();
                xpTotal += xp;
                registrar(alvo.getNome() + " foi derrotada! (+" + xp + " XP)");
                alvo.soltarLoot();
                criaturas.remove(alvo);
            }
        }
    }

    // Cada criatura viva realiza sua ação contra a equipe.
    private void turnoCriaturas() {
        registrar("=== TURNO DAS CRIATURAS ===");

        for (Criatura criatura : new ArrayList<>(criaturas)) {
            if (party.isEmpty())
                break;

            // o alvo é sorteado entre os heróis vivos
            Heroi alvo = party.get(random.nextInt(party.size()));
            double dano = criatura.atacar(alvo);
            registrar(criatura.getNome() + " atacou " + alvo.getNome()
                    + " causando " + dano + " de dano.");
            registrar(alvo.getNome() + " agora tem " + alvo.getVidaAtual() + " de vida.");

            if (!alvo.estaVivo()) {
                registrar(alvo.getNome() + " foi derrotado!");
                party.remove(alvo);
            }
        }
    }

    // Registra o resultado e distribui a experiência da vitória uma única vez.
    private void finalizar() {
        if (xpDistribuido)
            return;
        xpDistribuido = true;

        if (party.isEmpty()) {
            registrar("A EQUIPE FOI DERROTADA!");
            return;
        }

        registrar("A EQUIPE VENCEU A BATALHA!");

        if (xpTotal <= 0)
            return;

        if (equipeOriginal != null) {
            equipeOriginal.ganharExperienciaGrupo(xpTotal);
        } else {
            for (Heroi heroi : party) {
                if (heroi.estaVivo()) {
                    heroi.receberExperiencia(xpTotal);
                }
            }
        }
        registrar("Cada herói sobrevivente recebeu " + xpTotal + " XP.");
    }

    // Guarda a mensagem no histórico da batalha.
    private void registrar(String mensagem) {
        log.add(mensagem);
    }
}
