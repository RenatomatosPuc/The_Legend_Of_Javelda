/* 
package com.thelegendofjavelda.views.Batalhas;

import java.util.List;

import com.Batalha.Acao;
import com.Batalha.Batalha;
import com.Missao.Missao;
import com.Missao.MissaoFloresta;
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

import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.streams.DownloadHandler;

@Route(value = "batalha_1", layout = BatalhaLayout.class)
public class Batalha_1 extends BatalhaLayout {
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

    // Indicador visual do herói atual
    private final Span labelHeroiAtual = new Span();

    private final ComboBox<Personagem> seletorAlvo = new ComboBox<>("Selecionar alvo");
    Button confirmarAlvo = new Button("Confirmar alvo");
    private Acao acaoPendente;

    public Batalha_1(CsvSaveService service) {
        this.service = service;
        Missao missao_1 = new MissaoFloresta(service.getDificuldade(), 100);

        criaturas = missao_1.getCriaturas();
        equipeHerois = service.getEquipe();
        batalha = new Batalha(equipeHerois, criaturas);

        barraInimigo = new ProgressBar();
        barraEquipe = new ProgressBar();

        barraInimigo.setThemeVariant(ProgressBarVariant.LUMO_ERROR, true);
        barraEquipe.setThemeVariant(ProgressBarVariant.LUMO_ERROR, true);

        painelInimigo = criarPainelInimigo("Nome", 100);
        painelEquipe = criarPainelEquipe(100);

        spriteHandler = DownloadHandler.forClassResource(getClass(), "/images/arena/sprite_goblin.png",
                "sprite_goblin.png");
        spriteEquipeHandler = DownloadHandler.forClassResource(getClass(), "/images/arena/sprite_equipe.png",
                "sprite_equipe.png");

        spriteInimigo = new Image(spriteHandler, "sprite_goblin.png");
        spriteEquipe = new Image(spriteEquipeHandler, "sprite_equipe.png");

        mensagem.setText("Escolha uma ação!");

        // Atualiza as barras e o nome do herói da vez
        atualizarbarras();
        atualizarHeroiAtualLabel();

        // Listeners dos botões de ação
        btnAtacar.addClickListener(event -> {
            prepararEscolhaDeAlvo(Acao.ATACAR);
            mensagem.setText("Selecione a criatura que deseja atacar!");
        });

        btnHabilidade.addClickListener(event -> {
            prepararEscolhaDeAlvo(Acao.HABILIDADE);
            mensagem.setText("Selecione o alvo para a habilidade!");
        });

        btnItem.addClickListener(event -> {
            prepararEscolhaDeAlvo(Acao.ITEM);
            mensagem.setText("Selecione o alvo para o item!");
        });

        btnSair.addClickListener(event -> {
            Notification.show("Saindo da batalha...");
            getUI().ifPresent(ui -> ui.navigate(JornadaView.class));
        });

        // Confirmação do alvo selecionado na ComboBox
        confirmarAlvo.addClickListener(event -> {
            Personagem alvoSelecionado = seletorAlvo.getValue();
            if (alvoSelecionado == null) {
                Notification.show("Selecione um alvo antes de confirmar.");
                return;
            }

            batalha.executarAcaoHeroiAtual(acaoPendente, alvoSelecionado);
            Notification.show("Ação " + acaoPendente + " executada em " + alvoSelecionado.getNome() + "!");

            // Atualiza barras e avança/atualiza o herói atual após a ação
            atualizarbarras();
            atualizarHeroiAtualLabel();

            seletorAlvo.clear();
            seletorAlvo.setVisible(false);
            confirmarAlvo.setVisible(false);
        });

        // Estilização
        spriteEquipe.addClassName("grupo-equipe");
        spriteInimigo.addClassName("grupo-inimigo");
        painelEquipe.addClassName("placa-equipe");
        painelInimigo.addClassName("placa-inimigo");
        painelEscolhas.addClassName("painel-escolhas");
        tela.addClassName("tela-batalha");
        arena.addClassName("arena");
        mensagem.addClassName("mensagem-batalha");

        // Estilo do indicador do herói atual para ficar bem visível
        labelHeroiAtual.getStyle().set("font-weight", "bold");
        labelHeroiAtual.getStyle().set("color", "var(--lumo-primary-text-color)");

        // Configuração do ComboBox e do painel de escolhas
        seletorAlvo.setWidth("220px");
        seletorAlvo.getStyle().set("opacity", "1.0");
        seletorAlvo.getStyle().set("background-color", "white");
        seletorAlvo.getStyle().set("border-radius", "4px");
        seletorAlvo.setVisible(false);
        confirmarAlvo.setVisible(false);

        painelEscolhas.setAlignItems(Alignment.BASELINE);
        // Adicionamos o label do herói atual logo no painel de escolhas (ou onde
        // preferir)
        painelEscolhas.add(labelHeroiAtual, btnAtacar, btnHabilidade, btnItem, btnSair, seletorAlvo, confirmarAlvo);

        arena.add(painelInimigo, spriteInimigo, spriteEquipe, painelEquipe);
        arena.add(painelEscolhas);
        arena.add(mensagem);

        tela.add(arena);
        add(tela);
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

    // Método auxiliar para atualizar o texto do herói da vez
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

*/

package com.thelegendofjavelda.views.Batalhas;

import java.util.List;

import com.Batalha.Acao;
import com.Batalha.Batalha;
import com.Missao.Missao;
import com.Missao.MissaoFloresta;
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

import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.streams.DownloadHandler;

@Route(value = "batalha_1", layout = BatalhaLayout.class)
public class Batalha_1 extends BatalhaLayout {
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

    // Indicador visual do herói atual
    private final Span labelHeroiAtual = new Span();

    private final ComboBox<Personagem> seletorAlvo = new ComboBox<>("Selecionar alvo");
    Button confirmarAlvo = new Button("Confirmar alvo");
    private Acao acaoPendente;

    public Batalha_1(CsvSaveService service) {
        this.service = service;
        Missao missao_1 = new MissaoFloresta(service.getDificuldade(), 100);

        criaturas = missao_1.getCriaturas();
        equipeHerois = service.getEquipe();
        batalha = new Batalha(equipeHerois, criaturas);

        barraInimigo = new ProgressBar();
        barraEquipe = new ProgressBar();

        barraInimigo.setThemeVariant(ProgressBarVariant.LUMO_ERROR, true);
        barraEquipe.setThemeVariant(ProgressBarVariant.LUMO_ERROR, true);

        painelInimigo = criarPainelInimigo("Nome", 100);
        painelEquipe = criarPainelEquipe(100);

        spriteHandler = DownloadHandler.forClassResource(getClass(), "/images/arena/sprite_goblin.png",
                "sprite_goblin.png");
        spriteEquipeHandler = DownloadHandler.forClassResource(getClass(), "/images/arena/sprite_equipe.png",
                "sprite_equipe.png");

        spriteInimigo = new Image(spriteHandler, "sprite_goblin.png");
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
        });

        // Estilização
        spriteEquipe.addClassName("grupo-equipe");
        spriteInimigo.addClassName("grupo-inimigo");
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