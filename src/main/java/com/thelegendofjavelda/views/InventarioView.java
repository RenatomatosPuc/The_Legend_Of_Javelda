package com.thelegendofjavelda.views;

import com.vaadin.flow.router.Route;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.grid.HeaderRow;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import com.Arsenal.Equipavel;
import com.Arsenal.InventarioJogador;
import com.Personagens.Herois.Heroi;
import com.thelegendofjavelda.persistence.CsvSaveService;
import com.thelegendofjavelda.persistence.InventarioService;

@Route(value = "inventario", layout = MainLayout.class)
public class InventarioView extends VerticalLayout implements BeforeEnterObserver {
    private final CsvSaveService service;
    private static final Path DATA = Path.of("data");
    private static final Path HEROIS_CSV = DATA.resolve("heroes.csv");

    private InventarioJogador inventarioJogador;
    private Grid<Equipavel> gridGeral;
    private Grid<Heroi> gridEquipe;

    public InventarioView(CsvSaveService service, InventarioService inventarioService) {
        this.service = service;
        add(new H1("Inventário Geral e Equipamentos"));

        // Usa o inventário compartilhado do jogador (o mesmo que a Loja preenche)
        inventarioJogador = inventarioService.getInventario();

        HorizontalLayout gridLayout = new HorizontalLayout();
        gridLayout.setSizeFull();
        gridLayout.setSpacing(true);

        // --- Grid da Esquerda: Inventário Geral (Itens disponíveis) ---
        gridGeral = new Grid<>(Equipavel.class, false);
        gridGeral.addColumn(Equipavel::getNome).setHeader("Inventário Compartilhado");
        gridGeral.setItems(inventarioJogador.getInventarioGeral());
        gridGeral.setSelectionMode(Grid.SelectionMode.SINGLE);
        gridGeral.addThemeVariants(GridVariant.LUMO_COLUMN_BORDERS);

        // --- Grid da Direita: Membros da Equipe ---
        gridEquipe = new Grid<>(Heroi.class, false);
        gridEquipe.addColumn(Heroi::getNome).setHeader("Nome");
        gridEquipe.addColumn(Heroi::getClasse).setHeader("Classe");
        gridEquipe.addColumn(Heroi::getNivel).setHeader("Nível");

        // Renderizador de detalhes para mostrar e gerenciar os equipamentos do herói
        gridEquipe.setItemDetailsRenderer(criarInventarioHeroiRenderer());
        gridEquipe.setSelectionMode(Grid.SelectionMode.SINGLE);
        gridEquipe.addThemeVariants(GridVariant.LUMO_COLUMN_BORDERS);

        HeaderRow headerEquipe = gridEquipe.prependHeaderRow();
        headerEquipe
                .join(gridEquipe.getColumns().get(0), gridEquipe.getColumns().get(1), gridEquipe.getColumns().get(2))
                .setText("Membros da Equipe (Clique para ver/equipar)");

        // Carrega os membros salvos da equipe com segurança contra arquivos
        // corrompidos/ausentes
        List<Heroi> equipeCarregada = new ArrayList<>();
        try {
            Files.createDirectories(DATA);
            if (service.existeCampanha()) {
                if (!Files.exists(HEROIS_CSV) || Files.size(HEROIS_CSV) == 0) {
                    Files.writeString(HEROIS_CSV, "id,nome,classe,nivel,vidaMaxima,vidaAtual,ataque,defesa\n");
                } else {
                    try {
                        equipeCarregada = service.carregarHerois(HEROIS_CSV);
                    } catch (Exception e) {
                        // Se o arquivo estiver corrompido, reseta com o cabeçalho padrão
                        Files.writeString(HEROIS_CSV, "id,nome,classe,nivel,vidaMaxima,vidaAtual,ataque,defesa\n");
                    }
                }
            }
        } catch (IOException e) {
            Notification.show("Erro ao carregar equipe: " + e.getMessage());
        }
        gridEquipe.setItems(equipeCarregada);

        gridLayout.add(gridGeral, gridEquipe);
        gridLayout.setFlexGrow(1, gridGeral);
        gridLayout.setFlexGrow(2, gridEquipe);
        add(gridLayout);
    }

    private ComponentRenderer<HeroiInventarioFormLayout, Heroi> criarInventarioHeroiRenderer() {
        return new ComponentRenderer<>(HeroiInventarioFormLayout::new, (form, heroi) -> {
            form.carregarDados(heroi, gridGeral, inventarioJogador);
        });
    }

    private static class HeroiInventarioFormLayout extends FormLayout {
        private final TextField arma = new TextField("Arma Equipada");
        private final TextField armadura = new TextField("Armadura Equipada");
        private final TextField itemUtilitario = new TextField("Utilitário");
        private final Button btnEquiparSelecionado = new Button("Equipar Item Selecionado");

        public HeroiInventarioFormLayout() {
            Stream.of(arma, armadura, itemUtilitario).forEach(field -> {
                field.setReadOnly(true);
            });

            setResponsiveSteps(new ResponsiveStep("0", 3));
            setColspan(arma, 3);
            setColspan(armadura, 3);
            setColspan(itemUtilitario, 3);
            setColspan(btnEquiparSelecionado, 3);

            add(arma, armadura, itemUtilitario, btnEquiparSelecionado);
        }

        public void carregarDados(Heroi heroi, Grid<Equipavel> gridGeral, InventarioJogador inventarioJogador) {
            atualizarCampos(heroi);

            btnEquiparSelecionado.addClickListener(event -> {
                Equipavel itemSelecionado = gridGeral.asSingleSelect().getValue();
                if (itemSelecionado == null) {
                    Notification.show("Selecione um item no inventário geral da esquerda primeiro!");
                    return;
                }

                try {
                    if (itemSelecionado instanceof com.Arsenal.Armas.Arma) {
                        heroi.getInventarioPersonagem().equiparArma((com.Arsenal.Armas.Arma) itemSelecionado);
                        Notification
                                .show("Arma " + itemSelecionado.getNome() + " equipada em " + heroi.getNome() + "!");
                    } else if (itemSelecionado instanceof com.Arsenal.Armaduras.Armadura) {
                        heroi.getInventarioPersonagem()
                                .equiparArmadura((com.Arsenal.Armaduras.Armadura) itemSelecionado);
                        Notification.show(
                                "Armadura " + itemSelecionado.getNome() + " equipada em " + heroi.getNome() + "!");
                    } else {
                        Notification.show("Tipo de item incompatível para equipar diretamente.");
                    }

                    atualizarCampos(heroi);
                } catch (Exception e) {
                    Notification.show("Erro ao equipar item: " + e.getMessage());
                }
            });
        }

        private void atualizarCampos(Heroi heroi) {
            try {
                if (heroi.getInventarioPersonagem() != null) {
                    arma.setValue(heroi.getInventarioPersonagem().getArma() != null
                            ? heroi.getInventarioPersonagem().getArma().getNome()
                            : "Nenhuma");

                    armadura.setValue(heroi.getInventarioPersonagem().getArmadura() != null
                            ? heroi.getInventarioPersonagem().getArmadura().getNome()
                            : "Nenhuma");

                    itemUtilitario.setValue(heroi.getInventarioPersonagem().getUtilitario() != null
                            ? heroi.getInventarioPersonagem().getUtilitario().getNome()
                            : "Nenhum");
                }
            } catch (Exception e) {
                arma.setValue("Erro");
                armadura.setValue("Erro");
                itemUtilitario.setValue("Erro");
            }
        }
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (!service.existeCampanha()) {
            event.rerouteTo("/");
        }
    }
}