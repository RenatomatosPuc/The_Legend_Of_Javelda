package com.thelegendofjavelda.views.Batalhas;

import java.io.IOException;
import java.util.List;

import com.Batalha.Acao;
import com.Batalha.Batalha;
import com.Missao.Missao;
import com.Personagens.Personagem;
import com.Personagens.Criaturas.Criatura;
import com.Personagens.Herois.Heroi;
import com.thelegendofjavelda.persistence.CsvSaveService;
import com.thelegendofjavelda.views.JornadaView;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.progressbar.ProgressBarVariant;
import com.vaadin.flow.server.streams.DownloadHandler;

public abstract class BatalhaBase extends BatalhaLayout {
    private final CsvSaveService service;
    private final Batalha batalha;
    private final List<Criatura> criaturas;
    private final List<Heroi> equipe;
    private final double xp;
    private final int ouro;
    private Acao acaoPendente;

    private final ProgressBar barraInimigo = new ProgressBar();
    private final ProgressBar barraEquipe = new ProgressBar();
    private final Span textoVidaEquipe = new Span();
    private final Span labelHeroiAtual = new Span();
    private final Div mensagem = new Div();

    private final Button btnAtacar = new Button("Atacar");
    private final Button btnHabilidade = new Button("Usar habilidade");
    private final Button btnItem = new Button("Usar item");
    private final Button btnSair = new Button("Fugir");
    private final ComboBox<Personagem> seletorAlvo = new ComboBox<>("Selecionar alvo");
    private final Button confirmarAlvo = new Button("Confirmar alvo");

    public BatalhaBase(CsvSaveService service, Missao missao, double xp, int ouro) {
        this.service = service;
        this.xp = xp;
        this.ouro = ouro;

        criaturas = missao.getCriaturas();
        equipe = service.getEquipe();
        batalha = new Batalha(equipe, criaturas);

        // Placas de vida
        barraInimigo.setThemeVariant(ProgressBarVariant.LUMO_ERROR, true);
        barraEquipe.setThemeVariant(ProgressBarVariant.LUMO_ERROR, true);

        Div painelInimigo = new Div(
                new HorizontalLayout(new Span("Inimigos"), new Span("Nível")),
                barraInimigo);
        painelInimigo.addClassNames("placa-vida", "placa-inimigo");

        Div painelEquipe = new Div(
                new HorizontalLayout(new Span("Equipe"), new Span("Nível"), textoVidaEquipe),
                barraEquipe);
        painelEquipe.addClassNames("placa-vida", "placa-equipe");

        // Sprites

        Div arena = new Div();
        HorizontalLayout layoutInimigos = new HorizontalLayout();
        int cont = 1;
        for(Criatura criatura : this.criaturas) {
            Image spriteCriatura = criarSprite(criatura);
            layoutInimigos.add(spriteCriatura);
            String spriteNome = "sprite-inimigo" + cont;
            spriteCriatura.addClassName(spriteNome);
            cont++;
        }

        Image spriteEquipe = new Image(
                DownloadHandler.forClassResource(getClass(), "/images/arena/sprite_equipe.png", "sprite_equipe.png"),
                "sprite_equipe.png");
        spriteEquipe.addClassName("grupo-equipe");

        // Botões
        btnAtacar.addClickListener(e -> escolherAcao(Acao.ATACAR, "Selecione a criatura que deseja atacar!"));
        btnHabilidade
                .addClickListener(e -> escolherAcao(Acao.HABILIDADE, "Selecione o alvo para a habilidade especial!"));
        btnItem.addClickListener(e -> escolherAcao(Acao.ITEM, "Selecione o alvo para o item!"));
        btnSair.addClickListener(e -> {
            Notification.show("Saindo da batalha...");
            getUI().ifPresent(ui -> ui.navigate(JornadaView.class));
        });
        confirmarAlvo.addClickListener(e -> confirmar());

        // Seletor de alvo
        seletorAlvo.setWidth("220px");
        seletorAlvo.getStyle().set("opacity", "1.0");
        seletorAlvo.getStyle().set("background-color", "white");
        seletorAlvo.getStyle().set("border-radius", "4px");
        seletorAlvo.setVisible(false);
        confirmarAlvo.setVisible(false);

        labelHeroiAtual.getStyle().set("font-weight", "bold");
        labelHeroiAtual.getStyle().set("color", "var(--lumo-primary-text-color)");

        HorizontalLayout painelEscolhas = new HorizontalLayout(
                labelHeroiAtual, btnAtacar, btnHabilidade, btnItem, btnSair, seletorAlvo, confirmarAlvo);
        painelEscolhas.addClassName("painel-escolhas");
        painelEscolhas.setAlignItems(Alignment.BASELINE);

        mensagem.addClassName("mensagem-batalha");
        mensagem.setText("Escolha uma ação!");

        layoutInimigos.addClassName("grupo-inimigos");

        // Montagem da tela
        arena = new Div(painelInimigo, spriteEquipe,layoutInimigos, painelEquipe, painelEscolhas, mensagem);
        arena.addClassName("arena");

        VerticalLayout tela = new VerticalLayout(arena);
        tela.addClassName("tela-batalha");
        add(tela);

        atualizarBarras();
        atualizarHeroiAtual();
    }

    public Image criarSprite(Criatura criatura) {
        DownloadHandler handler = null;
        String nomeSprite = "sprite_" + criatura.getNome().toLowerCase() + ".png";
        handler = DownloadHandler.forClassResource(getClass(), "/images/arena/" + nomeSprite, nomeSprite);
        Image spriteCriatura = new Image(handler, nomeSprite);
        return spriteCriatura;
    }

    private void escolherAcao(Acao acao, String texto) {
        prepararEscolhaDeAlvo(acao);
        mensagem.setText(texto);
    }

    private void prepararEscolhaDeAlvo(Acao acao) {
        acaoPendente = acao;
        List<Personagem> alvos = batalha.getAlvosValidos(acao, batalha.getHeroiAtual());

        if (alvos == null || alvos.isEmpty()) {
            Notification.show("Não há alvos disponíveis para esta ação.");
            esconderSeletor();
            return;
        }

        seletorAlvo.clear();
        seletorAlvo.setItems(alvos);
        seletorAlvo.setItemLabelGenerator(Personagem::getNome);
        seletorAlvo.setVisible(true);
        confirmarAlvo.setVisible(true);
    }

    private void confirmar() {
        Personagem alvo = seletorAlvo.getValue();
        if (alvo == null) {
            Notification.show("Selecione um alvo antes de confirmar.");
            return;
        }

        Heroi heroi = batalha.getHeroiAtual();
        double vidaAntes = alvo.getVidaAtual();

        batalha.executarAcaoHeroiAtual(acaoPendente, alvo);
        Notification.show("Ação " + acaoPendente + " executada em " + alvo.getNome() + "!");

        long dano = Math.round(vidaAntes - alvo.getVidaAtual());
        if (dano >= 0) {
            mensagem.setText(heroi.getClasse() + " deu " + dano + " de dano");
        } else {
            mensagem.setText(heroi.getClasse() + " deu " + (-dano) + " de cura");
        }

        atualizarBarras();
        atualizarHeroiAtual();
        esconderSeletor();

        if (batalha.terminou()) {
            finalizarBatalha();
        }
    }

    private void esconderSeletor() {
        seletorAlvo.clear();
        seletorAlvo.setVisible(false);
        confirmarAlvo.setVisible(false);
    }

    private void atualizarBarras() {
        double vidaInimigos = criaturas.stream().mapToDouble(Criatura::getVidaAtual).sum();
        double maxInimigos = criaturas.stream().mapToDouble(Criatura::getVidaMaxima).sum();
        barraInimigo.setValue(maxInimigos > 0 ? vidaInimigos / maxInimigos : 0);

        double vidaEquipe = equipe.stream().mapToDouble(Heroi::getVidaAtual).sum();
        double maxEquipe = equipe.stream().mapToDouble(Heroi::getVidaMaxima).sum();
        barraEquipe.setValue(maxEquipe > 0 ? vidaEquipe / maxEquipe : 0);
        textoVidaEquipe.setText(Math.round(vidaEquipe) + " / " + Math.round(maxEquipe));
    }

    private void atualizarHeroiAtual() {
        Heroi heroi = batalha.getHeroiAtual();
        if (heroi != null) {
            labelHeroiAtual.setText("Vez de: " + heroi.getNome() + " (" + heroi.getClasse() + ")");
        } else {
            labelHeroiAtual.setText("Fim dos turnos dos heróis");
        }
    }

    private void finalizarBatalha() {
        if (batalha.equipeVenceu()) {
            entregarRecompensas();
            Notification.show("Vitória! Cada herói vivo ganhou " + xp + " de XP e você recebeu " + ouro + " de ouro.");
        } else {
            Notification.show("Sua equipe foi derrotada...");
        }
        getUI().ifPresent(ui -> ui.navigate(JornadaView.class));
    }

    private void entregarRecompensas() {
        for (Heroi heroi : equipe) {
            if (heroi.estaVivo()) {
                heroi.receberExperiencia(xp);
            }
        }
        try {
            service.salvarGuilda(equipe);
            service.adicionarOuro(ouro);
        } catch (IOException e) {
            Notification.show("Erro ao salvar o progresso: " + e.getMessage());
        }
    }
}