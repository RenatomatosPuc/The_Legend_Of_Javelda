package com.thelegendofjavelda.views;

import java.util.List;

import com.Arsenal.Equipavel;
import com.Personagens.Herois.Heroi;
import com.thelegendofjavelda.persistence.CsvSaveService;
import com.thelegendofjavelda.persistence.GuildaService;
import com.thelegendofjavelda.persistence.InventarioService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;

@Route(value = "inventario", layout = MainLayout.class)
public class InventarioView extends VerticalLayout implements BeforeEnterObserver {

    private CsvSaveService service;
    private InventarioService inventarioService;
    private GuildaService guildaService;

    private Grid<Equipavel> gridGeral = new Grid<>(Equipavel.class, false);
    private Grid<Heroi> gridEquipe = new Grid<>(Heroi.class, false);

    public InventarioView(CsvSaveService service, InventarioService inventarioService,
            GuildaService guildaService) {
        this.service = service;
        this.inventarioService = inventarioService;
        this.guildaService = guildaService;

        add(new H1("Inventário Geral"));

        configurarGrids();

        // Botões
        Button equipar = new Button("Equipar", e -> equipar());
        Button tirarArma = new Button("Desequipar arma", e -> desequipar(0));
        Button tirarArmadura = new Button("Desequipar armadura", e -> desequipar(1));
        Button tirarUtilitario = new Button("Desequipar utilitário", e -> desequipar(2));
        HorizontalLayout botoes = new HorizontalLayout(equipar, tirarArma, tirarArmadura, tirarUtilitario);

        // Os dois grids lado a lado
        HorizontalLayout grids = new HorizontalLayout(gridGeral, gridEquipe);
        grids.setSizeFull();

        add(botoes, new H3("Membros da Guilda (selecione um herói)"), grids);

        // Relê a guilda do arquivo (nível/XP/equipamentos podem ter mudado)
        try {
            guildaService.recarregar();
        } catch (RuntimeException e) {
            Notification.show("Não foi possível atualizar a Guilda: " + e.getMessage());
        }
        atualizar();
    }

    private void configurarGrids() {
        // Grid da esquerda: itens disponíveis
        gridGeral.addColumn(Equipavel::getNome).setHeader("Inventário");

        // Grid da direita: heróis e o que cada um tem equipado
        gridEquipe.addColumn(Heroi::getNome).setHeader("Nome");
        gridEquipe.addColumn(Heroi::getClasse).setHeader("Classe");
        gridEquipe.addColumn(Heroi::getNivel).setHeader("Nível");
        gridEquipe.addColumn(h -> nomeDoItem(h.getInventarioPersonagem().getArma())).setHeader("Arma");
        gridEquipe.addColumn(h -> nomeDoItem(h.getInventarioPersonagem().getArmadura())).setHeader("Armadura");
        gridEquipe.addColumn(h -> nomeDoItem(h.getInventarioPersonagem().getUtilitario())).setHeader("Utilitário");
    }

    private void equipar() {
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
            atualizar();
        } catch (RuntimeException e) {
            Notification.show(e.getMessage());
        }
    }

    // slot: 0 = arma, 1 = armadura, 2 = utilitário
    private void desequipar(int slot) {
        Heroi heroi = gridEquipe.asSingleSelect().getValue();

        if (heroi == null) {
            Notification.show("Selecione um herói da guilda na direita primeiro!");
            return;
        }

        try {
            guildaService.desequipar(heroi, slot);
            Notification.show("Item devolvido ao inventário.");
            atualizar();
        } catch (RuntimeException e) {
            Notification.show(e.getMessage());
        }
    }

    // Recarrega os dois grids
    private void atualizar() {
        try {
            gridGeral.setItems(inventarioService.getInventario().getInventarioGeral());
        } catch (RuntimeException e) {
            Notification.show(e.getMessage());
        }

        List<Heroi> membros = guildaService.listarMembros();
        gridEquipe.setItems(membros);
    }

    // Se não tiver item equipado, mostra um traço
    private String nomeDoItem(Equipavel item) {
        if (item == null) {
            return "—";
        }
        return item.getNome();
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (!service.existeCampanha()) {
            event.rerouteTo("/");
        }
    }
}