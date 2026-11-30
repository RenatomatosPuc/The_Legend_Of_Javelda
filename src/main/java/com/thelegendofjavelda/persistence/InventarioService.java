package com.thelegendofjavelda.persistence;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.Arsenal.Equipavel;
import com.Arsenal.InventarioJogador;

// Inventário compartilhado do jogador, guardado em data/inventario.csv.
// Sempre lê do arquivo, então Loja, Inventário e Guilda enxergam os mesmos itens.
@Service
public class InventarioService {
    private final CsvSaveService csvSaveService;

    public InventarioService(CsvSaveService csvSaveService) {
        this.csvSaveService = csvSaveService;
    }

    // Carrega o inventário atual. Em campanha nova (nenhum item no jogador nem nos
    // heróis) começa com os itens iniciais do InventarioJogador e já os grava.
    public synchronized InventarioJogador getInventario() {
        try {
            if (csvSaveService.inventariosVazios()) {
                InventarioJogador inicial = new InventarioJogador();
                csvSaveService.salvarInventarioJogador(inicial.getInventarioGeral());
                return inicial;
            }
            InventarioJogador inv = InventarioJogador.vazio();
            for (Equipavel item : csvSaveService.carregarInventarioJogador()) {
                inv.adicionarItem(item);
            }
            return inv;
        } catch (IOException e) {
            throw new UncheckedIOException("Erro ao carregar o inventário: " + e.getMessage(), e);
        }
    }

    public synchronized void salvar(InventarioJogador inventario) {
        try {
            csvSaveService.salvarInventarioJogador(new ArrayList<>(inventario.getInventarioGeral()));
        } catch (IOException e) {
            throw new UncheckedIOException("Erro ao salvar o inventário: " + e.getMessage(), e);
        }
    }

    // Usado pela Loja
    public synchronized void adicionarItem(Equipavel item) {
        InventarioJogador inv = getInventario();
        inv.adicionarItem(item);
        salvar(inv);
    }

    public synchronized void adicionarItens(List<? extends Equipavel> itens) {
        InventarioJogador inv = getInventario();
        itens.forEach(inv::adicionarItem);
        salvar(inv);
    }
}
