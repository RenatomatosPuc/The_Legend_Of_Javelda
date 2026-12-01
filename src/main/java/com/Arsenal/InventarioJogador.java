package com.Arsenal;

import java.util.ArrayList;
import java.util.List;
import com.Arsenal.Armas.ColecaoArma;
import com.Arsenal.Itens.Pocoes.ColecaoPocao;
import com.Arsenal.Armaduras.ColecaoArmadura;

public class InventarioJogador {
    private ArrayList<Equipavel> inventarioGeral = new ArrayList<>();
    private ColecaoArma colecArma = new ColecaoArma();
    private ColecaoArmadura colecArmadura = new ColecaoArmadura();

    public InventarioJogador() {
        inventarioGeral.add(colecArma.getArma(0));
        inventarioGeral.add(colecArma.getArma(3));
        inventarioGeral.add(colecArma.getArma(6));
        inventarioGeral.add(colecArma.getArma(9));

        inventarioGeral.add(colecArmadura.getArmadura(3));
        inventarioGeral.add(colecArmadura.getArmadura(3));
        inventarioGeral.add(colecArmadura.getArmadura(3));
        inventarioGeral.add(colecArmadura.getArmadura(3));
    }

    // Retorna a lista para o Vaadin exibir no Grid
    public List<Equipavel> getInventarioGeral() {
        return inventarioGeral;
    }

    // Adiciona novos itens recebidos ao longo das batalhas
    public void adicionarItem(Equipavel item) {
        if (item != null) {
            inventarioGeral.add(item);
        }
    }

    // Remove uma unidade do item pelo nome; retorna false se não houver
    public boolean removerItem(String nome) {
        Equipavel item = getItem(nome);
        return item != null && inventarioGeral.remove(item);
    }

    // Inventário vazio
    public static InventarioJogador vazio() {
        InventarioJogador inv = new InventarioJogador();
        inv.inventarioGeral.clear();
        return inv;
    }

    public Equipavel getItem(String nome) {
        for (Equipavel item : inventarioGeral) {
            if (item.getNome().equals(nome)) {
                return item;
            }
        }
        return null;
    }
}