package com.thelegendofjavelda.persistence;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.Arsenal.Equipavel;
import com.Arsenal.InventarioJogador;
import com.Arsenal.InventarioPersonagem;
import com.Arsenal.Armaduras.Armadura;
import com.Arsenal.Armas.Arma;
import com.Arsenal.Itens.Utilitario;
import com.Personagens.Herois.Arqueiro;
import com.Personagens.Herois.Classe;
import com.Personagens.Herois.Clerigo;
import com.Personagens.Herois.Guerreiro;
import com.Personagens.Herois.Heroi;
import com.Personagens.Herois.Mago;
import com.vaadin.flow.spring.annotation.VaadinSessionScope;

@Service
@VaadinSessionScope
public class GuildaService {
    private final CsvSaveService csvSaveService;
    private final InventarioService inventarioService;
    private final List<Heroi> membros;
    private static final Path DATA = Path.of("data");
    private static final Path guildaPath = DATA.resolve("guilda.csv");

    public GuildaService(CsvSaveService csvSaveService, InventarioService inventarioService) {
        this.csvSaveService = csvSaveService;
        this.inventarioService = inventarioService;
        try {
            this.membros = new ArrayList<>(csvSaveService.carregarGuilda());
        } catch (IOException e) {
            throw new UncheckedIOException("Erro ao carregar a guilda: " + e.getMessage(), e);
        }
    }

    // Relê o guilda.csv para refletir mudanças feitas fora daqui (ex.: XP ganho em
    // batalha)
    public void recarregar() {
        try {
            List<Heroi> atualizados = csvSaveService.carregarGuilda();
            membros.clear();
            membros.addAll(atualizados);
        } catch (IOException e) {
            throw new UncheckedIOException("Erro ao recarregar a guilda: " + e.getMessage(), e);
        }
    }

    private void salvarNoCsv() {
        try {
            csvSaveService.salvarGuilda(membros);
        } catch (IOException e) {
            throw new UncheckedIOException("Erro ao salvar a guilda no CSV: " + e.getMessage(), e);
        }
    }

    public void adicionar(Heroi heroi) {
        membros.add(heroi);
        salvarNoCsv(); // Persiste automaticamente no arquivo físico
    }

    public List<Heroi> listarMembros() {
        return List.copyOf(membros);
    }

    public Heroi criarHeroi(String nome, Classe classe) {
        Heroi heroi = switch (classe) {
            case ARQUEIRO -> new Arqueiro(1);
            case CLERIGO -> new Clerigo(1);
            case MAGO -> new Mago(1);
            case GUERREIRO -> new Guerreiro(1);
        };
        heroi.setNome(nome);
        return heroi;
    }

    public Heroi recrutar(String nome, Classe classe) {
        recarregar();
        Heroi heroi = criarHeroi(nome, classe);
        int id = proximoId(membros);
        heroi.setId(id);
        adicionar(heroi);
        return heroi;
    }

    // Equipa o item do inventário do jogador no herói. Se o slot já estava ocupado,
    // o item antigo volta para o inventário do jogador.
    public synchronized void equipar(Heroi selecionado, Equipavel item) {
        recarregar();
        Heroi heroi = buscar(selecionado.getId());
        InventarioJogador inventario = inventarioService.getInventario();
        InventarioPersonagem equipados = heroi.getInventarioPersonagem();

        if (item instanceof Arma arma && !heroi.podeUsar(arma)) {
            throw new IllegalArgumentException(
                    heroi.getNome() + " (" + heroi.getClasse() + ") não pode usar " + arma.getNome() + ".");
        }
        if (!(item instanceof Arma) && !(item instanceof Armadura) && !(item instanceof Utilitario)) {
            throw new IllegalArgumentException("Tipo de item incompatível para equipar.");
        }
        if (!inventario.removerItem(item.getNome())) {
            throw new IllegalArgumentException(item.getNome() + " não está mais no inventário.");
        }

        Equipavel anterior;
        if (item instanceof Arma arma) {
            anterior = equipados.equiparArma(arma);
        } else if (item instanceof Armadura armadura) {
            anterior = equipados.equiparArmadura(armadura);
        } else {
            anterior = equipados.equiparUtilitario((Utilitario) item);
        }
        if (anterior != null) {
            inventario.adicionarItem(anterior);
        }

        inventarioService.salvar(inventario);
        salvarNoCsv();
    }

    // Tira o item do slot (0 = arma, 1 = armadura, 2 = utilitário) e devolve ao
    // inventário do jogador
    public synchronized void desequipar(Heroi selecionado, int slot) {
        recarregar();
        Heroi heroi = buscar(selecionado.getId());
        InventarioPersonagem equipados = heroi.getInventarioPersonagem();

        Equipavel removido = switch (slot) {
            case 0 -> equipados.getArma() != null ? equipados.removerArma() : null;
            case 1 -> equipados.getArmadura() != null ? equipados.removerArmadura() : null;
            case 2 -> equipados.getUtilitario() != null ? equipados.removerUtilitario() : null;
            default -> throw new IllegalArgumentException("Slot inválido: " + slot);
        };
        if (removido == null) {
            throw new IllegalArgumentException(heroi.getNome() + " não tem nada equipado nesse slot.");
        }

        InventarioJogador inventario = inventarioService.getInventario();
        inventario.adicionarItem(removido);
        inventarioService.salvar(inventario);
        salvarNoCsv();
    }

    private Heroi buscar(int id) {
        return membros.stream()
                .filter(h -> h.getId() == id)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Herói não encontrado na guilda."));
    }

    public void dispensar(Heroi selecionado) {
        recarregar();
        int id = selecionado.getId();
        // Os equipamentos do herói dispensado voltam para o inventário do jogador
        membros.stream().filter(h -> h.getId() == id).findFirst().ifPresent(h -> {
            InventarioPersonagem eq = h.getInventarioPersonagem();
            List<Equipavel> devolvidos = new ArrayList<>();
            if (eq.getArma() != null) {
                devolvidos.add(eq.removerArma());
            }
            if (eq.getArmadura() != null) {
                devolvidos.add(eq.removerArmadura());
            }
            if (eq.getUtilitario() != null) {
                devolvidos.add(eq.removerUtilitario());
            }
            if (!devolvidos.isEmpty()) {
                inventarioService.adicionarItens(devolvidos);
            }
        });
        boolean removido = membros.removeIf(heroi -> heroi.getId() == id);
        if (removido) {
            salvarNoCsv(); // Persiste automaticamente no arquivo físico
        }
    }

    public int proximoId(List<Heroi> lista) {
        return lista.stream()
                .mapToInt(Heroi::getId)
                .max()
                .orElse(0) + 1;
    }

    public boolean salvarGuilda() {
        try {
            csvSaveService.salvarGuilda(membros);
            return true;
        } catch (IOException e) {
            throw new UncheckedIOException("Erro ao salvar a guilda: " + e.getMessage(), e);
        }
    }
}