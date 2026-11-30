package com.thelegendofjavelda.persistence;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;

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
    private final List<Heroi> membros;
    private static final Path DATA = Path.of("data");
    private static final Path guildaPath = DATA.resolve("guilda.csv");

    public GuildaService(CsvSaveService csvSaveService) {
        this.csvSaveService = csvSaveService;
        try {
            this.membros = csvSaveService.carregarGuilda();
        } catch (IOException e) {
            throw new UncheckedIOException("Erro ao carregar a guilda: " + e.getMessage(), e);
        }
    }

    public void adicionar(Heroi heroi) {
        membros.add(heroi);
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
        Heroi heroi = criarHeroi(nome, classe);
        int id = proximoId(membros);
        heroi.setId(id);
        adicionar(heroi);
        return heroi;
    }

    public void dispensar(Heroi selecionado) {
        int id = selecionado.getId();
        membros.removeIf(heroi -> heroi.getId() == id);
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