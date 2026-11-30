package com.thelegendofjavelda.views;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import com.Arsenal.Equipavel;
import com.Arsenal.Armaduras.Armadura;
import com.Arsenal.Armaduras.ColecaoArmadura;
import com.Arsenal.Armas.Arma;
import com.Arsenal.Armas.Cajado;
import com.Arsenal.Armas.ColecaoArma;
import com.Arsenal.Itens.Pocoes.Ataque.PocaoAtaque;
import com.Arsenal.Itens.Pocoes.Ataque.PocaoAtaqueNivel1;
import com.Arsenal.Itens.Pocoes.Ataque.PocaoAtaqueNivel2;
import com.Arsenal.Itens.Pocoes.Ataque.PocaoAtaqueNivel3;
import com.Arsenal.Itens.Pocoes.Cura.PocaoCura;
import com.Arsenal.Itens.Pocoes.Cura.PocaoCuraNivel1;
import com.Arsenal.Itens.Pocoes.Cura.PocaoCuraNivel2;
import com.Arsenal.Itens.Pocoes.Cura.PocaoCuraNivel3;
import com.thelegendofjavelda.persistence.CsvSaveService;
import com.thelegendofjavelda.persistence.InventarioService;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.ColumnTextAlign;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;

@Route(value = "loja", layout = MainLayout.class)
public class LojaView extends VerticalLayout implements BeforeEnterObserver {

    // Preço (em ouro) de cada item, indexado pelo nome do item.
    private static final int PRECO_PADRAO = 100;
    private static final Map<String, Integer> PRECOS = Map.ofEntries(
            // Armaduras
            Map.entry("Armadura de Palha", 50),
            Map.entry("Armadura de Borracha", 150),
            Map.entry("Armadura de Cobre", 300),
            Map.entry("Cota de Malha", 450),
            Map.entry("Armadura de Ferro", 700),
            Map.entry("Armadura de Viking", 1000),
            Map.entry("Armadura de Diamante", 1500),
            Map.entry("Armadura de Guerreiro Antigo", 2200),
            Map.entry("Armadura de Sangue de Dragao", 3500),
            Map.entry("Armadura de SemiDeus", 6000),
            // Armas
            Map.entry("Espada de Ferro", 400),
            Map.entry("Espada de diamante", 1200),
            Map.entry("Garras de Dragao", 3000),
            Map.entry("Estilingue", 300),
            Map.entry("Arco de batalha", 1000),
            Map.entry("Chuva divina", 2800),
            Map.entry("Galho de Arvore", 350),
            Map.entry("Vara de Aluminio", 1100),
            Map.entry("Chifre de unicornio", 3200),
            Map.entry("Dente de Leao", 250),
            Map.entry("Cajado Simples", 900),
            Map.entry("Cetro de Espirito", 2500),
            // Poções
            Map.entry("Chá de Mel", 30),
            Map.entry("Restauradora", 90),
            Map.entry("God potion", 250),
            Map.entry("Energetico", 60),
            Map.entry("pre treino", 150),
            Map.entry("Vodka", 400));

    private final CsvSaveService service;
    private final InventarioService inventarioService;

    public LojaView(CsvSaveService service, InventarioService inventarioService) {
        this.service = service;
        this.inventarioService = inventarioService;

        H1 title = new H1("Loja");
        title.addClassName("loja-title");

        Paragraph saldo = new Paragraph("Seu ouro: " + service.getOuro());

        Grid<ItemLoja> grid = new Grid<>(ItemLoja.class, false);
        grid.addColumn(ItemLoja::nome).setHeader("Item").setSortable(true).setAutoWidth(true);
        grid.addColumn(ItemLoja::categoria).setHeader("Categoria").setSortable(true).setAutoWidth(true);
        grid.addColumn(ItemLoja::atributos).setHeader("Atributos").setFlexGrow(2);
        grid.addColumn(ItemLoja::preco).setHeader("Preço (ouro)").setSortable(true)
                .setTextAlign(ColumnTextAlign.END).setAutoWidth(true);
        grid.addComponentColumn(item -> {
            Button comprar = new Button("Comprar");
            comprar.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SMALL);
            comprar.addClickListener(e -> comprar(item));
            return comprar;
        }).setHeader("").setAutoWidth(true).setFlexGrow(0);
        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES);
        grid.setAllRowsVisible(true);
        grid.setItems(montarItens());

        add(title, saldo, grid);
    }

    private List<ItemLoja> montarItens() {
        List<ItemLoja> itens = new ArrayList<>();

        for (Armadura a : new ColecaoArmadura().getColecaoArmadura()) {
            itens.add(new ItemLoja(a.getNome(), "Armadura",
                    "Defesa " + formatar(a.getDefesa()) + " | Durabilidade " + formatar(a.getDurabilidade()),
                    preco(a.getNome()), () -> a));
        }

        for (Arma a : new ColecaoArma().getColecaoArma()) {
            String atributos = "Ataque " + formatar(a.getAtaque()) + " | Durabilidade "
                    + formatar(a.getDurabilidade());
            if (a instanceof Cajado c) {
                atributos += " | Cura " + formatar(c.getCura());
            }
            itens.add(new ItemLoja(a.getNome(), "Arma (" + a.getClass().getSimpleName() + ")", atributos,
                    preco(a.getNome()), () -> a));
        }

        // Poções têm usos limitados: cada compra cria uma nova instância
        List<Supplier<PocaoCura>> pocoesCura = List.of(PocaoCuraNivel1::new, PocaoCuraNivel2::new,
                PocaoCuraNivel3::new);
        for (Supplier<PocaoCura> fabrica : pocoesCura) {
            PocaoCura p = fabrica.get();
            itens.add(new ItemLoja(p.getNome(), "Poção de Cura", "Cura " + p.getCura(), preco(p.getNome()),
                    fabrica::get));
        }

        List<Supplier<PocaoAtaque>> pocoesAtaque = List.of(PocaoAtaqueNivel1::new, PocaoAtaqueNivel2::new,
                PocaoAtaqueNivel3::new);
        for (Supplier<PocaoAtaque> fabrica : pocoesAtaque) {
            PocaoAtaque p = fabrica.get();
            itens.add(new ItemLoja(p.getNome(), "Poção de Ataque", "Ataque +" + p.getAtaque(),
                    preco(p.getNome()), fabrica::get));
        }

        return itens;
    }

    private void comprar(ItemLoja item) {
        try {
            if (!service.gastarOuro(item.preco())) {
                Notification.show("Ouro insuficiente! Você tem " + service.getOuro() + " e precisa de "
                        + item.preco() + ".");
                return;
            }
            inventarioService.getInventario().adicionarItem(item.fabrica().get());
            Notification.show(item.nome() + " comprado por " + item.preco() + " de ouro!");
            UI.getCurrent().navigate(InventarioView.class);
        } catch (IOException ex) {
            Notification.show("Erro ao comprar: " + ex.getMessage());
        }
    }

    private static int preco(String nome) {
        return PRECOS.getOrDefault(nome, PRECO_PADRAO);
    }

    private static String formatar(double valor) {
        return valor == Math.floor(valor) ? String.valueOf((long) valor) : String.valueOf(valor);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (!service.existeCampanha()) {
            event.rerouteTo("/");
        }
    }

    public record ItemLoja(String nome, String categoria, String atributos, int preco,
            Supplier<Equipavel> fabrica) {
    }
}
