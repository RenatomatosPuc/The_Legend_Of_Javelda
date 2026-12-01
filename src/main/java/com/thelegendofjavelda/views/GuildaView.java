package com.thelegendofjavelda.views;

import com.vaadin.flow.router.Route;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

import com.Arsenal.InventarioPersonagem;
import com.Personagens.*;
import com.Personagens.Herois.*;
import com.thelegendofjavelda.persistence.CsvSaveService;
import com.thelegendofjavelda.persistence.GuildaService;
import com.thelegendofjavelda.persistence.LogService;

@Route(value = "guilda", layout = MainLayout.class)
public class GuildaView extends VerticalLayout {
    private static final Path DATA = Path.of("data");
    private static final Path GUILDA_CSV = DATA.resolve("guilda.csv");

    private final CsvSaveService service;
    private final GuildaService guildaService;
    private static List<Heroi> guilda = new ArrayList<>();

    public GuildaView(CsvSaveService service, GuildaService guildaService) {
        this.service = service;
        this.guildaService = guildaService;
        add(new H1("Guilda"));

        Span ouroLabel = new Span("Ouro: " + service.getOuro());
        ouroLabel.getStyle().set("font-weight", "bold");
        ouroLabel.getStyle().set("font-size", "var(--lumo-font-size-l)");
        add(ouroLabel);

        // Garante dados atualizados (nível/XP podem ter mudado após uma batalha)
        try {
            guildaService.recarregar();
        } catch (UncheckedIOException e) {
            Notification.show("Não foi possível atualizar a Guilda: " + e.getMessage());
        }

        TextField nome = new TextField("Nome");
        Select<Classe> classe = new Select<>();
        classe.setLabel("Classe");
        classe.setItems(Classe.values());
        HorizontalLayout gridLayout = new HorizontalLayout();

        Grid<Heroi> gradeHerois = new Grid<>(Heroi.class, false);
        gradeHerois.addColumn(Heroi::getNome).setHeader("Nome");
        gradeHerois.addColumn(Heroi::getClasse).setHeader("Classe");
        gradeHerois.addColumn(Heroi::getNivel).setHeader("Nível");
        gradeHerois.addColumn(Heroi::getVidaMaxima).setHeader("Vida Máxima");
        gradeHerois.addColumn(Heroi::getVidaAtual).setHeader("Vida Atual");
        gradeHerois.addColumn(Heroi::getAtaque).setHeader("Ataque");
        gradeHerois.addColumn(Heroi::getDefesa).setHeader("Defesa");
        gradeHerois.addColumn(Heroi::getExperiencia).setHeader("Experiência");
        gradeHerois.setItemDetailsRenderer(INVENTARIO_RENDERER());
        gradeHerois.setSelectionMode(Grid.SelectionMode.SINGLE);
        gradeHerois.setItems(guildaService.listarMembros());

        // List<HeroResumo> membros = new ArrayList<>();
        /*
         * Grid<HeroResumo> grade = new Grid<>(HeroResumo.class, false);
         * grade.addColumn(HeroResumo::nome).setHeader("Nome");
         * grade.addColumn(HeroResumo::classe).setHeader("Classe");
         * grade.addColumn(HeroResumo::nivel).setHeader("Nível");
         * grade.setSelectionMode(Grid.SelectionMode.SINGLE);
         */
        gridLayout.add(gradeHerois);
        gridLayout.setWidthFull();

        Button adicionar = new Button("Recrutar membro", event -> {
            String nomeHeroi = nome.getValue();
            Classe classeHeroi = classe.getValue();

            if (nomeHeroi.isBlank() || classeHeroi == null) {
                Notification.show("Informe o nome e a classe.");
                return;
            }

            try {
                guildaService.recrutar(nomeHeroi, classeHeroi);
                gradeHerois.setItems(guildaService.listarMembros());
                LogService.logOK("Membro recrutado: " + nomeHeroi + " - " + classeHeroi);
                LogService.logOK("Guilda atualizada: " + guildaService.listarMembros());

                nome.clear();
                classe.clear();
                Notification.show("Membro recrutado com sucesso.")
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            } catch (UncheckedIOException e) {
                Notification.show("Não foi possível atualizar a Guilda: " + e.getMessage());
                LogService.logErro("Erro ao recrutar membro: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                Notification.show("Erro ao recrutar membro: " + e.getMessage());
                LogService.logErro("Erro ao recrutar membro: " + e.getMessage());
            }
        });

        Button remover = new Button("Dispensar membro");
        remover.addClickListener(event -> {
            Heroi selecionado = gradeHerois.asSingleSelect().getValue();
            if (selecionado == null) {
                Notification.show("Selecione um membro para remover.");
                return;
            }

            try {
                guildaService.dispensar(selecionado);
                gradeHerois.setItems(guildaService.listarMembros());
                Notification.show("Membro dispensado com sucesso.")
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            } catch (UncheckedIOException e) {
                Notification.show("Não foi possível atualizar a Guilda: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                Notification.show("Erro ao remover membro: " + e.getMessage());
            }

            try {
                guilda = service.carregarGuilda();
            } catch (IOException e) {
                LogService.logErro("Erro ao carregar guilda: " + e.getMessage());
                Notification.show("Não foi possível carregar a Guilda: " + e.getMessage());
            }
        });

        Button Listar = new Button("Salvar Guilda");
        Listar.addClickListener(event -> {
<<<<<<< HEAD
            try {
                guildaService.recarregar();
            } catch (UncheckedIOException e) {
                Notification.show("Não foi possível atualizar a Guilda: " + e.getMessage());
            }
            gradeHerois.setItems(guildaService.listarMembros());
            ouroLabel.setText("Ouro: " + service.getOuro());
=======
            if (guildaService.salvarGuilda()) {
                Notification.show("Guilda salva com sucesso.")
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                LogService.logOK("Guilda salva com sucesso: " + guildaService.listarMembros());
            } else {
                Notification.show("Não foi possível salvar a Guilda.");
                LogService.logErro("Erro ao salvar guilda.");
            }

>>>>>>> 0a870ac5da5288a82c2e8bc75ce9393426aa5b81
        });

        HorizontalLayout filtroLayout = new HorizontalLayout();
        RadioButtonGroup<String> filtro = new RadioButtonGroup<>();
        filtro.setLabel("Filtrar por");
        filtro.setItems("Classe", "Nível", "vida ascendente", "vida descendente");
        Button filtrarButton = new Button("Buscar");
        filtro.addClassName("filtros");
        filtrarButton.addClickListener(event -> {
            String criterio = filtro.getValue();
            List<Heroi> membrosFiltrados = guildaService.listarMembros();

            if (criterio != null) {
                switch (criterio) {
                    case "Classe" -> membrosFiltrados.sort((h1, h2) -> h1.getClasse().compareTo(h2.getClasse()));
                    case "Nível" -> membrosFiltrados.sort((h1, h2) -> Integer.compare(h1.getNivel(), h2.getNivel()));
                    case "vida ascendente" -> membrosFiltrados
                            .sort((h1, h2) -> Integer.compare((int) h1.getVidaAtual(), (int) h2.getVidaAtual()));
                    case "vida descendente" -> membrosFiltrados
                            .sort((h1, h2) -> Integer.compare((int) h2.getVidaAtual(), (int) h1.getVidaAtual()));
                }
            }

            gradeHerois.setItems(membrosFiltrados);
        });
        filtroLayout.add(filtro, filtrarButton);

        try {
            guilda = service.carregarGuilda();
        } catch (IOException e) {
            Notification.show("Não foi possível carregar a Guilda: " + e.getMessage());
        }
        gradeHerois.setItems(guilda);
        HorizontalLayout btnLayout = new HorizontalLayout();
        btnLayout.add(adicionar, remover, Listar);
        add(nome, classe, btnLayout, gridLayout, filtroLayout);
    }

    // Implementação para adicionar um membro à guilda
    public static void adicionarMembro(String nome, Classe classe) {

    }

    static boolean removerMembro(int selecionadoId) throws IOException {
        List<String> linhas = Files.readAllLines(GUILDA_CSV, java.nio.charset.StandardCharsets.UTF_8);

        if (linhas.isEmpty()) {
            Notification.show("Arquivo da guilda está vazio.");
            return false;
        }

        String cabecalho = "id,nome,classe,nivel,vidaMaxima,vidaAtual,ataque,defesa";

        if (!linhas.get(0).equals(cabecalho)) {
            Notification.show("Cabeçalho do arquivo da guilda está incorreto.");
            return false;
        }

        List<String> linhasMantidas = new ArrayList<>();
        linhasMantidas.add(linhas.get(0)); // Preserva o cabeçalho
        boolean encontrado = false;
        for (int i = 1; i < linhas.size(); i++) {
            String linha = linhas.get(i);
            int fimDoId = linha.indexOf(',');
            String textoId = linha.substring(0, fimDoId);
            int id = Integer.parseInt(textoId);
            if (id == selecionadoId) {
                encontrado = true;
                continue; // Pula o membro a ser removido
            }
            linhasMantidas.add(linha);
        }
        if (!encontrado) {
            Notification.show("Membro não encontrado.");
            return false;
        }
        try {
            Files.write(GUILDA_CSV, linhasMantidas, java.nio.charset.StandardCharsets.UTF_8);
        } catch (IOException e) {
            Notification.show("Não foi possível atualizar a Guilda: " + e.getMessage());
            return false;
        }
        return true;
    }

    private static ComponentRenderer<InventarioFormLayout, Heroi> INVENTARIO_RENDERER() {
        return new ComponentRenderer<>(InventarioFormLayout::new, InventarioFormLayout::setInventario);
    }

    private static class InventarioFormLayout extends FormLayout {
        private final TextField arma = new TextField("Arma");
        private final TextField armadura = new TextField("Armadura");
        private final TextField item = new TextField("Item");

        public InventarioFormLayout() {
            Stream.of(arma, armadura, item).forEach(field -> {
                field.setReadOnly(true);
                add(field);
            });

            setResponsiveSteps(new ResponsiveStep("0", 3));
            setColspan(arma, 3);
            setColspan(armadura, 3);
            setColspan(item, 3);
        }

        public void setInventario(Heroi heroi) {
            try {
                arma.setValue(
                        heroi.getInventarioPersonagem().getArma() != null
                                ? heroi.getInventarioPersonagem().getArma().getNome()
                                : "Nenhum");
                armadura.setValue(
                        heroi.getInventarioPersonagem().getArmadura() != null
                                ? heroi.getInventarioPersonagem().getArmadura().getNome()
                                : "Nenhum");
                item.setValue(
                        heroi.getInventarioPersonagem().getUtilitario() != null
                                ? heroi.getInventarioPersonagem().getUtilitario().getNome()
                                : "Nenhum");
            } catch (Exception e) {
                Notification.show("Erro ao carregar inventário: " + e.getMessage());
            }
        }
    }

    public void beforeEnter(BeforeEnterEvent event) {
        if (!service.existeCampanha()) {
            event.rerouteTo("/");
        }
    }
}
