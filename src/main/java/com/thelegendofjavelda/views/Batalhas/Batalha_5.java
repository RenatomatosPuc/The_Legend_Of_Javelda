package com.thelegendofjavelda.views.Batalhas;

import java.io.IOException;
import java.util.List;

import com.Batalha.Acao;
import com.Batalha.Batalha;
import com.Missao.Missao;
import com.Missao.MissaoFloresta5;
import com.Personagens.Personagem;
import com.Personagens.Criaturas.Criatura;
import com.Personagens.Herois.Heroi;
import com.thelegendofjavelda.persistence.CsvSaveService;
import com.thelegendofjavelda.persistence.RegistroBatalha;
import com.thelegendofjavelda.persistence.Resultado;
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

import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.streams.DownloadHandler;

@Route(value = "batalha_5", layout = BatalhaLayout.class)
public class Batalha_5 extends BatalhaLayout {
    RegistroBatalha registro = new RegistroBatalha();
    VerticalLayout tela = new VerticalLayout();
    Div arena = new Div();

    CsvSaveService service;

    DownloadHandler spriteHandler;
    DownloadHandler spriteEquipeHandler;
    ProgressBar barraInimigo;
    ProgressBar barraEquipe;
    List<Criatura> inimigosAtivos;
    List<Heroi> equipeAtiva;
    List<Criatura> criaturas;
    List<Heroi> equipeHerois;
    Batalha batalha;

    HorizontalLayout painelEscolhas = new HorizontalLayout();
    Div mensagem = new Div();
    Div painelInimigo;
    Div painelEquipe;

    Image spriteInimigo;
    Image spriteEquipe;

    Button btnAtacar = new Button("Atacar");
    Button btnHabilidade = new Button("Usar habilidade");
    Button btnItem = new Button("Usar item");
    Button btnSair = new Button("Fugir");

    // XP que cada herói vivo recebe ao vencer a batalha
    double xpTotal = 200;

    // Ouro que o jogador recebe ao vencer a batalha
    int ouroGanho = 400;

    // Indicador visual do herói atual
    private final Span labelHeroiAtual = new Span();

    private final ComboBox<Personagem> seletorAlvo = new ComboBox<>("Selecionar alvo");
    Button confirmarAlvo = new Button("Confirmar alvo");
    private Acao acaoPendente;

    public Batalha_5(CsvSaveService service) {
        registro.setData(java.time.LocalDateTime.now().toString());
        registro.setHerois(equipeHerois);
        registro.setMissao("Missão Floresta 5");

        this.service = service;
        Missao missao_1 = new MissaoFloresta5(service.getDificuldade(), 100);

        criaturas = missao_1.getCriaturas();
        equipeHerois = service.getEquipe();
        batalha = new Batalha(equipeHerois, criaturas);

        barraInimigo = new ProgressBar();
        barraEquipe = new ProgressBar();

        barraInimigo.setThemeVariant(ProgressBarVariant.LUMO_ERROR, true);
        barraEquipe.setThemeVariant(ProgressBarVariant.LUMO_ERROR, true);

        painelInimigo = criarPainelInimigo("Nome", 100);
        painelEquipe = criarPainelEquipe(100);

        spriteHandler = DownloadHandler.forClassResource(getClass(), "/images/arena/sprite_lich_nulo.png",
                "sprite_lich_nulo.png");
        spriteEquipeHandler = DownloadHandler.forClassResource(getClass(), "/images/arena/sprite_equipe.png",
                "sprite_equipe.png");

        spriteInimigo = new Image(spriteHandler, "sprite_lich_nulo.png");
        spriteEquipe = new Image(spriteEquipeHandler, "sprite_equipe.png");

        mensagem.setText("Escolha uma ação!");

        atualizarbarras();
        atualizarHeroiAtualLabel();

        // Listener do botão Atacar
        btnAtacar.addClickListener(event -> {
            prepararEscolhaDeAlvo(Acao.ATACAR);
            mensagem.setText("Selecione a criatura que deseja atacar!");
        });

        // Listener do botão Usar Habilidade Especial (Agora ativa a seleção de alvos)
        btnHabilidade.addClickListener(event -> {
            prepararEscolhaDeAlvo(Acao.HABILIDADE);
            mensagem.setText("Selecione o alvo para a habilidade especial!");
        });

        btnItem.addClickListener(event -> {
            prepararEscolhaDeAlvo(Acao.ITEM);
            mensagem.setText("Selecione o alvo para o item!");
        });

        btnSair.addClickListener(event -> {
            registro.setTurnos(batalha.getTurnos());
            registro.setResultado(Resultado.FUGA);
            registro.setRecompensas("Nenhuma recompensa, a equipe fugiu da batalha.");
            service.registroBatalha(registro);
            Notification.show("Saindo da batalha...");
            getUI().ifPresent(ui -> ui.navigate(JornadaView.class));
        });

        // Confirmação do alvo selecionado na ComboBox (Funciona tanto para Ataque
        // quanto para Habilidade)
        confirmarAlvo.addClickListener(event -> {
            Personagem alvoSelecionado = seletorAlvo.getValue();
            if (alvoSelecionado == null) {
                Notification.show("Selecione um alvo antes de confirmar.");
                return;
            }

            batalha.executarAcaoHeroiAtual(acaoPendente, alvoSelecionado);
            Notification.show("Ação " + acaoPendente + " executada em " + alvoSelecionado.getNome() + "!");

            atualizarbarras();
            atualizarHeroiAtualLabel();

            seletorAlvo.clear();
            seletorAlvo.setVisible(false);
            confirmarAlvo.setVisible(false);

            // Fim da batalha (vitória ou derrota): fecha a tela e volta para a Jornada
            if (batalha.terminou()) {
                finalizarBatalha();
            }
        });

        // Estilização
        spriteEquipe.addClassName("grupo-equipe");
        spriteInimigo.addClassName("grupo-lich-nulo");
        painelEquipe.addClassName("placa-equipe");
        painelInimigo.addClassName("placa-inimigo");
        painelEscolhas.addClassName("painel-escolhas");
        tela.addClassName("tela-batalha");
        arena.addClassName("arena");
        mensagem.addClassName("mensagem-batalha");

        labelHeroiAtual.getStyle().set("font-weight", "bold");
        labelHeroiAtual.getStyle().set("color", "var(--lumo-primary-text-color)");

        seletorAlvo.setWidth("220px");
        seletorAlvo.getStyle().set("opacity", "1.0");
        seletorAlvo.getStyle().set("background-color", "white");
        seletorAlvo.getStyle().set("border-radius", "4px");
        seletorAlvo.setVisible(false);
        confirmarAlvo.setVisible(false);

        painelEscolhas.setAlignItems(Alignment.BASELINE);
        painelEscolhas.add(labelHeroiAtual, btnAtacar, btnHabilidade, btnItem, btnSair, seletorAlvo, confirmarAlvo);

        arena.add(painelInimigo, spriteInimigo, spriteEquipe, painelEquipe);
        arena.add(painelEscolhas);
        arena.add(mensagem);

        tela.add(arena);
        add(tela);
    }

    private void finalizarBatalha() {
        registro.setTurnos(batalha.getTurnos());
        if (batalha.equipeVenceu()) {
            registro.setResultado(Resultado.VITORIA);
            entregarRecompensas();
            registro.setRecompensas("XP: " + xpTotal + ", Ouro: " + ouroGanho);
            Notification.show(
                    "Vitória! Cada herói vivo ganhou " + xpTotal + " de XP e você recebeu " + ouroGanho + " de ouro.");
        } else {
            registro.setResultado(Resultado.DERROTA);
            registro.setRecompensas("Nenhuma recompensa, a equipe foi derrotada.");
            Notification.show("Sua equipe foi derrotada...");
        }
        service.registroBatalha(registro);
        getUI().ifPresent(ui -> ui.navigate(JornadaView.class));
    }

    // Dá o XP aos heróis vivos, soma o ouro ao jogador e grava tudo em CSV
    private void entregarRecompensas() {
        for (Heroi heroi : equipeHerois) {
            if (heroi.estaVivo()) {
                heroi.receberExperiencia(xpTotal);
            }
        }
        try {
            service.salvarGuilda(equipeHerois);
            service.adicionarOuro(ouroGanho);
        } catch (IOException e) {
            Notification.show("Erro ao salvar o progresso: " + e.getMessage());
        }
    }

    Div criarPainelInimigo(String nome, int vida) {
        HorizontalLayout cabecalho = new HorizontalLayout(
                new Span("Inimigos"),
                new Span("Nível"));

        Div placa = new Div(cabecalho, barraInimigo);
        placa.addClassName("placa-vida");
        return placa;
    }

    Div criarPainelEquipe(int vida) {
        HorizontalLayout cabecalho = new HorizontalLayout(
                new Span("Equipe"),
                new Span("Nível"));

        barraEquipe.setValue(vida / 100.0);
        barraEquipe.setThemeVariant(ProgressBarVariant.LUMO_ERROR, true);

        Div placa = new Div(cabecalho, barraEquipe);
        placa.addClassName("placa-vida");
        return placa;
    }

    void atualizarbarras() {
        inimigosAtivos = batalha.getCriaturas();
        equipeAtiva = batalha.getHerois();

        if (!inimigosAtivos.isEmpty()) {
            double vidaAtualInimigos = inimigosAtivos.stream().mapToDouble(Criatura::getVidaAtual).sum();
            double vidaMaximaInimigos = inimigosAtivos.stream().mapToDouble(Criatura::getVidaMaxima).sum();
            if (vidaMaximaInimigos > 0) {
                barraInimigo.setValue(vidaAtualInimigos / vidaMaximaInimigos);
            }
        }

        if (!equipeAtiva.isEmpty()) {
            double vidaAtualTotal = equipeAtiva.stream().mapToDouble(Heroi::getVidaAtual).sum();
            double vidaMaximaTotal = equipeAtiva.stream().mapToDouble(Heroi::getVidaMaxima).sum();
            if (vidaMaximaTotal > 0) {
                barraEquipe.setValue(vidaAtualTotal / vidaMaximaTotal);
            }
        }
    }

    void atualizarHeroiAtualLabel() {
        Heroi heroiAtual = batalha.getHeroiAtual();
        if (heroiAtual != null) {
            labelHeroiAtual.setText("Vez de: " + heroiAtual.getNome() + " (" + heroiAtual.getClasse() + ")");
        } else {
            labelHeroiAtual.setText("Fim dos turnos dos heróis");
        }
    }

    private void prepararEscolhaDeAlvo(Acao acao) {
        acaoPendente = acao;
        List<Personagem> alvosDisponiveis = batalha.getAlvosValidos(acao, batalha.getHeroiAtual());

        if (alvosDisponiveis == null || alvosDisponiveis.isEmpty()) {
            Notification.show("Não há alvos disponíveis para esta ação.");
            seletorAlvo.setVisible(false);
            confirmarAlvo.setVisible(false);
            return;
        }

        seletorAlvo.clear();
        seletorAlvo.setItems(alvosDisponiveis);
        seletorAlvo.setItemLabelGenerator(Personagem::getNome);

        seletorAlvo.setVisible(true);
        confirmarAlvo.setVisible(true);
    }
}