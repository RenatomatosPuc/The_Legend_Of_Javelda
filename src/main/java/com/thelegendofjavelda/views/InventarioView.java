package com.thelegendofjavelda.views;

import java.io.UncheckedIOException;
import java.util.List;

import com.Arsenal.Equipavel;
import com.Personagens.Herois.Heroi;
import com.thelegendofjavelda.persistence.CsvSaveService;
import com.thelegendofjavelda.persistence.GuildaService;
import com.thelegendofjavelda.persistence.InventarioService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.grid.HeaderRow;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;

@Route(value = "inventario", layout = MainLayout.class)
public class InventarioView extends VerticalLayout implements BeforeEnterObserver {
    private final CsvSaveService service;
    private final InventarioService inventarioService;
    private final GuildaService guildaService;

    private final Grid<Equipavel> gridGeral;
    private final Grid<Heroi> gridEquipe;

    public InventarioView(CsvSaveService service, InventarioService inventarioService,
            GuildaService guildaService) {
        this.service = service;
        this.inventarioService = inventarioService;
        this.guildaService = guildaService;
        add(new H1("Inventário Geral e Equipamentos"));

        // --- Grid da Esquerda: Inventário Geral (Itens disponíveis) ---
        gridGeral = new Grid<>(Equipavel.class, false);
        gridGeral.addColumn(Equipavel::getNome).setHeader("Inventário Compartilhado");
        gridGeral.setSelectionMode(Grid.SelectionMode.SINGLE);
        gridGeral.addThemeVariants(GridVariant.LUMO_COLUMN_BORDERS);

        // --- Grid da Direita: Membros da Guilda e o que cada um tem equipado ---
        gridEquipe = new Grid<>(Heroi.class, false);
        gridEquipe.addColumn(Heroi::getNome).setHeader("Nome");
        gridEquipe.addColumn(Heroi::getClasse).setHeader("Classe");
        gridEquipe.addColumn(Heroi::getNivel).setHeader("Nível");
        gridEquipe.addColumn(h -> nome(h.getInventarioPersonagem().getArma())).setHeader("Arma");
        gridEquipe.addColumn(h -> nome(h.getInventarioPersonagem().getArmadura())).setHeader("Armadura");
        gridEquipe.addColumn(h -> nome(h.getInventarioPersonagem().getUtilitario())).setHeader("Utilitário");
        gridEquipe.setSelectionMode(Grid.SelectionMode.SINGLE);
        gridEquipe.addThemeVariants(GridVariant.LUMO_COLUMN_BORDERS);

        HeaderRow headerEquipe = gridEquipe.prependHeaderRow();
        headerEquipe.join(gridEquipe.getColumns().toArray(new Grid.Column[0]))
                .setText("Membros da Guilda (selecione um herói)");

<<<<<<< HEAD
        // --- Botões de equipar / desequipar ---
        Button equipar = new Button("Equipar item selecionado no herói selecionado", e -> equiparSelecionado());
        equipar.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Button tirarArma = new Button("Desequipar arma", e -> desequipar(0));
        Button tirarArmadura = new Button("Desequipar armadura", e -> desequipar(1));
        Button tirarUtilitario = new Button("Desequipar utilitário", e -> desequipar(2));
        HorizontalLayout botoes = new HorizontalLayout(equipar, tirarArma, tirarArmadura, tirarUtilitario);
=======
        // Carrega os membros salvos da equipe com segurança contra arquivos
        // corrompidos/ausentes
        List<Heroi> equipeCarregada = service.getEquipe();
        gridEquipe.setItems(equipeCarregada);
>>>>>>> 0a870ac5da5288a82c2e8bc75ce9393426aa5b81

        HorizontalLayout gridLayout = new HorizontalLayout(gridGeral, gridEquipe);
        gridLayout.setSizeFull();
        gridLayout.setSpacing(true);
        gridLayout.setFlexGrow(1, gridGeral);
        gridLayout.setFlexGrow(2, gridEquipe);

        add(botoes, gridLayout);

        // Relê a guilda do arquivo (nível/XP/equipamentos podem ter mudado)
        try {
            guildaService.recarregar();
        } catch (UncheckedIOException e) {
            Notification.show("Não foi possível atualizar a Guilda: " + e.getMessage());
        }
        atualizar(null);
    }

    private void equiparSelecionado() {
        Equipavel item = gridGeral.asSingleSelect().getValue();
        Heroi heroi = gridEquipe.asSingleSelect().getValue();
        if (item == null) {
            Notification.show("Selecione um item no inventário da esquerda primeiro!");
            return;
        }
        if (heroi == null) {
            Notification.show("Selecione um herói da guilda na direita primeiro!");
            return;
        }
        try {
            guildaService.equipar(heroi, item);
            Notification.show(item.getNome() + " equipado em " + heroi.getNome() + "!");
            atualizar(heroi.getId());
        } catch (IllegalArgumentException e) {
            Notification.show(e.getMessage());
        } catch (UncheckedIOException e) {
            Notification.show("Erro ao salvar: " + e.getMessage());
        }
    }

    private void desequipar(int slot) {
        Heroi heroi = gridEquipe.asSingleSelect().getValue();
        if (heroi == null) {
            Notification.show("Selecione um herói da guilda na direita primeiro!");
            return;
        }
        try {
            guildaService.desequipar(heroi, slot);
            Notification.show("Item devolvido ao inventário.");
            atualizar(heroi.getId());
        } catch (IllegalArgumentException e) {
            Notification.show(e.getMessage());
        } catch (UncheckedIOException e) {
            Notification.show("Erro ao salvar: " + e.getMessage());
        }
    }

    // Recarrega os dois grids e mantém o herói (se houver) selecionado
    private void atualizar(Integer heroiIdSelecionado) {
        try {
            gridGeral.setItems(inventarioService.getInventario().getInventarioGeral());
        } catch (UncheckedIOException e) {
            Notification.show(e.getMessage());
        }
        List<Heroi> membros = guildaService.listarMembros();
        gridEquipe.setItems(membros);
        if (heroiIdSelecionado != null) {
            membros.stream().filter(h -> h.getId() == heroiIdSelecionado).findFirst()
                    .ifPresent(gridEquipe::select);
        }
    }

    private static String nome(Equipavel item) {
        return item != null ? item.getNome() : "—";
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (!service.existeCampanha()) {
            event.rerouteTo("/");
        }
    }
}
