package com.thelegendofjavelda.views;

import java.io.UncheckedIOException;

import com.Personagens.*;
import com.Personagens.Herois.*;
import com.thelegendofjavelda.persistence.CsvSaveService;
import com.thelegendofjavelda.persistence.GuildaService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.router.Route;

@Route(value = "guilda", layout = MainLayout.class)
public class GuildaView extends VerticalLayout {

    public GuildaView(CsvSaveService service, GuildaService guildaService) {
        add(new H1("Guilda"));
        add(new Ouro(service.getOuro()));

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

        Grid<Heroi> gradeHerois = new Grid<>(Heroi.class, false);
        gradeHerois.addColumn(Heroi::getNome).setHeader("Nome");
        gradeHerois.addColumn(Heroi::getClasse).setHeader("Classe");
        gradeHerois.addColumn(Heroi::getNivel).setHeader("Nível");
        gradeHerois.addColumn(Heroi::getVidaMaxima).setHeader("Vida Máxima");
        gradeHerois.addColumn(Heroi::getVidaAtual).setHeader("Vida Atual");
        gradeHerois.addColumn(Heroi::getAtaque).setHeader("Ataque");
        gradeHerois.addColumn(Heroi::getDefesa).setHeader("Defesa");
        gradeHerois.addColumn(Heroi::getExperiencia).setHeader("Experiência");
        gradeHerois.setItemDetailsRenderer(
                new ComponentRenderer<>(InventarioFormLayout::new, InventarioFormLayout::setInventario));
        gradeHerois.setItems(guildaService.listarMembros());
        gradeHerois.setWidthFull();

        Button recrutar = new Button("Recrutar membro", event -> {
            if (nome.isEmpty() || nome.getValue().isBlank() || classe.isEmpty()) {
                Notification.show("Informe o nome e a classe.");
                return;
            }

            try {
                guildaService.recrutar(nome.getValue(), classe.getValue());
                gradeHerois.setItems(guildaService.listarMembros());
                nome.clear();
                classe.clear();
                sucesso("Membro recrutado com sucesso.");
            } catch (UncheckedIOException e) {
                Notification.show("Não foi possível atualizar a Guilda: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                Notification.show("Erro ao recrutar membro: " + e.getMessage());
            }
        });

        Button dispensar = new Button("Dispensar membro", event -> {
            Heroi selecionado = gradeHerois.asSingleSelect().getValue();
            if (selecionado == null) {
                Notification.show("Selecione um membro para remover.");
                return;
            }

            try {
                guildaService.dispensar(selecionado);
                gradeHerois.setItems(guildaService.listarMembros());
                sucesso("Membro dispensado com sucesso.");
            } catch (UncheckedIOException e) {
                Notification.show("Não foi possível atualizar a Guilda: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                Notification.show("Erro ao remover membro: " + e.getMessage());
            }
        });

        add(nome, classe, new HorizontalLayout(recrutar, dispensar), gradeHerois);
    }

    private static void sucesso(String texto) {
        Notification.show(texto).addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    private static class InventarioFormLayout extends FormLayout {
        private final TextField arma = new TextField("Arma");
        private final TextField armadura = new TextField("Armadura");
        private final TextField item = new TextField("Item");

        public InventarioFormLayout() {
            arma.setReadOnly(true);
            armadura.setReadOnly(true);
            item.setReadOnly(true);
            add(arma, armadura, item);
            setResponsiveSteps(new ResponsiveStep("0", 1));
        }

        public void setInventario(Heroi heroi) {
            try {
                var inventario = heroi.getInventarioPersonagem();
                arma.setValue(inventario.getArma() != null ? inventario.getArma().getNome() : "Nenhum");
                armadura.setValue(inventario.getArmadura() != null ? inventario.getArmadura().getNome() : "Nenhum");
                item.setValue(inventario.getUtilitario() != null ? inventario.getUtilitario().getNome() : "Nenhum");
            } catch (Exception e) {
                Notification.show("Erro ao carregar inventário: " + e.getMessage());
            }
        }
    }
}