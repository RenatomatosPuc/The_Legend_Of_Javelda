package com.Arsenal;

import com.Arsenal.Armaduras.Armadura;
import com.Arsenal.Armas.Arma;
import com.Arsenal.Itens.Utilitario;

public class InventarioPersonagem {

    // Slots fixos: [0] = arma, [1] = armadura, [2] = utilitário
    private Equipavel[] inventario = new Equipavel[3];

    // Construtor 1: inventario vazio
    public InventarioPersonagem() {

    }

    // Construtor2: caso queira comecar com os itens equipados
    public InventarioPersonagem(Arma a, Armadura d, Utilitario u) {
        this.inventario[0] = a;
        this.inventario[1] = d;
        this.inventario[2] = u;
    }

    // Getters
    public Arma getArma() {
        return (Arma) this.inventario[0];
    }

    public Armadura getArmadura() {
        return (Armadura) this.inventario[1];
    }

    public Utilitario getUtilitario() {
        return (Utilitario) this.inventario[2];
    }

    // Equipa a arma no slot 0. Se já havia uma, ela é substituída e devolvida
    // (null se o slot estava livre), para que quem chamou possa guardá-la.
    public Arma equiparArma(Arma a) {
        Arma anterior = (Arma) this.inventario[0];
        this.inventario[0] = a;
        return anterior;
    }

    // Equipa a armadura no slot 1, devolvendo a anterior (ou null)
    public Armadura equiparArmadura(Armadura d) {
        Armadura anterior = (Armadura) this.inventario[1];
        this.inventario[1] = d;
        return anterior;
    }

    // Equipa o utilitário no slot 2, devolvendo o anterior (ou null)
    public Utilitario equiparUtilitario(Utilitario u) {
        Utilitario anterior = (Utilitario) this.inventario[2];
        this.inventario[2] = u;
        return anterior;
    }

    // Remove e devolve a arma (ou null se não houver)
    public Arma removerArma() {
        if (this.inventario[0] == null) {
            System.out.println("Você não possui nenhuma arma equipada.");
        }
        Arma armaRetorno = (Arma) this.inventario[0];
        this.inventario[0] = null;
        return armaRetorno;
    }

    // Remove e devolve a armadura (ou null se não houver)
    public Armadura removerArmadura() {
        if (this.inventario[1] == null) {
            System.out.println("Você não possui nenhuma armadura equipada.");
        }
        Armadura armaduraRetorno = (Armadura) this.inventario[1];
        this.inventario[1] = null;
        return armaduraRetorno;
    }

    // Remove e devolve a utilitaria (ou null se não houver)
    public Utilitario removerUtilitario() {
        if (this.inventario[2] == null) {
            System.out.println("Você não possui nenhuma arma equipada.");
        }
        Utilitario utilitarioRetorno = (Utilitario) this.inventario[2];
        this.inventario[2] = null;
        return utilitarioRetorno;
    }
}
