package com.thelegendofjavelda.views;


import java.util.stream.Stream;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;


import com.Personagens.Herois.Heroi;
import com.thelegendofjavelda.persistence.CsvSaveService;
import com.thelegendofjavelda.persistence.GuildaService;
import com.thelegendofjavelda.persistence.LogService;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.grid.HeaderRow;
import com.vaadin.flow.component.grid.dataview.GridListDataView;
import com.vaadin.flow.component.grid.dnd.GridDropMode;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;

@Route(value = "equipe", layout = MainLayout.class)
public class EquipeView extends VerticalLayout implements BeforeEnterObserver {
    private static final Path DATA = Path.of("data");
    
    private static final Path HEROIS_CSV = DATA.resolve("heroes.csv");
    private Heroi arrastado;

    public final CsvSaveService service;
    public EquipeView(CsvSaveService service, GuildaService guildaService) {
        addClassName("equipe-view");
        this.service = service;
        add(new H1("Equipe"));

        Grid<Heroi> grade = setUpGrid();
        grade.setSelectionMode(Grid.SelectionMode.SINGLE);
        grade.setRowsDraggable(true);
        HeaderRow gradeHeader = grade.prependHeaderRow();
        gradeHeader.join(grade.getColumns().get(0), grade.getColumns().get(1), grade.getColumns().get(2))
                .setText("Guilda");
        grade.addThemeVariants(GridVariant.ROW_STRIPES);

        Grid<Heroi> gradeEquipe = setUpGrid();
        HeaderRow gradeEquipeHeader = gradeEquipe.prependHeaderRow();
        gradeEquipeHeader
                .join(gradeEquipe.getColumns().get(0), gradeEquipe.getColumns().get(1), gradeEquipe.getColumns().get(2))
                .setText("Equipe");
        gradeEquipe.setRowsDraggable(true);
        gradeEquipe.addThemeVariants(GridVariant.ROW_STRIPES);

        ArrayList<Heroi> guilda = new ArrayList<>();
        ArrayList<Heroi> equipe = new ArrayList<>();
        try {
            equipe.addAll(
                    service.carregarHerois(HEROIS_CSV));
            guilda.addAll(
                    guildaService.listarMembros());
        } catch (IOException e) {
            Notification.show("Erro ao carregar membros da guilda: " + e.getMessage());
        }
        GridListDataView<Heroi> gradeView = grade.setItems(guilda);
        GridListDataView<Heroi> gradeEquipeView = gradeEquipe.setItems(equipe);
        grade.addDragStartListener(e -> {
            arrastado = e.getDraggedItems().get(0);
            grade.setDropMode(GridDropMode.ON_GRID);
            gradeEquipe.setDropMode(GridDropMode.ON_GRID);
        });
        grade.addDropListener(e -> {
            gradeView.addItem(arrastado);
            gradeEquipeView.removeItem(arrastado);
            try{
                service.salvarEquipe(gradeEquipeView.getItems().toList());
                service.salvarGuilda(gradeView.getItems().toList());
            } catch (IOException err) {
                Notification.show("Erro ao salvar equipe: " + err.getMessage());
                LogService.logErro("Erro ao salvar equipe: " + err.getMessage());
            }
            LogService.logOK("Membro removido da equipe: " + arrastado.getNome() + " - " + arrastado.getClasse());
        });
        grade.addDragEndListener(e -> {
            arrastado = null;
            grade.setDropMode(null);
            gradeEquipe.setDropMode(null);
        });

        gradeEquipe.addDragStartListener(e -> {
            arrastado = e.getDraggedItems().get(0);
            grade.setDropMode(GridDropMode.ON_GRID);
            gradeEquipe.setDropMode(GridDropMode.ON_GRID);
        });
        gradeEquipe.addDropListener(e -> {
            if (equipe.contains(arrastado)) {
                Notification.show("O herói já está na equipe.");
                return;
            }
            gradeEquipeView.addItem(arrastado);
            LogService.logOK("Membro adicionado à equipe: " + arrastado.getNome() + " - " + arrastado.getClasse());
        });
        gradeEquipe.addDragEndListener(e -> {
            arrastado = null;
            grade.setDropMode(null);
            gradeEquipe.setDropMode(null);
        });

        Button salvarButton = new Button("Salvar Equipe");
        salvarButton.addClickListener(event -> {
            if (gradeEquipeView.getItems().toList().isEmpty()) {
                Notification.show("Nenhum membro selecionado para salvar.");
                LogService.logErro("Erro ao salvar equipe: Nenhum membro selecionado.");
                return;
            }

            try{
                service.salvarEquipe(gradeEquipeView.getItems().toList());
            } catch (IOException err) {
                Notification.show("Erro ao salvar equipe: " + err.getMessage());
                LogService.logErro("Erro ao salvar equipe: " + err.getMessage());
            }
            grade.setPartNameGenerator(item -> gradeEquipeView.getItems().toList().contains(item) ? "addEquipe" : null);
            grade.getDataProvider().refreshAll();
            LogService.logOK("Equipe salva com sucesso.");
        });

        HorizontalLayout gradesLayout = new HorizontalLayout(grade, gradeEquipe);
        gradesLayout.setWidthFull();
        add(salvarButton, gradesLayout);
    }

    @SuppressWarnings("null")
    private static Grid<Heroi> setUpGrid() {
        Grid<Heroi> grade = new Grid<>();
        grade.addColumn(Heroi::getNome).setHeader("Nome");
        grade.addColumn(Heroi::getClasse).setHeader("Classe");
        grade.addColumn(Heroi::getNivel).setHeader("Nível");
        grade.addColumn(Heroi::getVidaMaxima).setHeader("Vida Máxima");
        grade.addColumn(Heroi::getVidaAtual).setHeader("Vida Atual");
        grade.addColumn(Heroi::getAtaque).setHeader("Ataque");
        grade.addColumn(Heroi::getDefesa).setHeader("Defesa");
        return grade;
    }

    public List<Heroi> getEquipe() {
        try {
            return service.carregarHerois(HEROIS_CSV);
        } catch (IOException e) {
            Notification.show("Erro ao carregar membros da equipe: " + e.getMessage());
            LogService.logErro("Erro ao carregar membros da equipe: " + e.getMessage());
            return List.of();
        }
    }

    public void beforeEnter(BeforeEnterEvent event) {
        if (!service.existeCampanha()) {
            event.rerouteTo("/");
        }
    }

}

