package com.Arsenal.Itens.Pocoes;

import java.util.ArrayList;
import java.util.List;

import com.Arsenal.Itens.Pocoes.Ataque.PocaoAtaqueNivel1;
import com.Arsenal.Itens.Pocoes.Ataque.PocaoAtaqueNivel2;
import com.Arsenal.Itens.Pocoes.Ataque.PocaoAtaqueNivel3;
import com.Arsenal.Itens.Pocoes.Cura.PocaoCuraNivel1;
import com.Arsenal.Itens.Pocoes.Cura.PocaoCuraNivel2;
import com.Arsenal.Itens.Pocoes.Cura.PocaoCuraNivel3;
import com.Arsenal.Itens.Utilitario;

public class ColecaoPocao {
    private final List<Utilitario> colecaoPocao = new ArrayList<>();

    public ColecaoPocao() {
        this.colecaoPocao.add(new PocaoCuraNivel1());
        this.colecaoPocao.add(new PocaoCuraNivel2());
        this.colecaoPocao.add(new PocaoCuraNivel3());
        this.colecaoPocao.add(new PocaoAtaqueNivel1());
        this.colecaoPocao.add(new PocaoAtaqueNivel2());
        this.colecaoPocao.add(new PocaoAtaqueNivel3());
    }

    public List<Utilitario> getColecaoPocao() {
        return this.colecaoPocao;
    }

    // Devolve a poção com esse nome (instância nova, com todos os usos) ou null
    public Utilitario criarPorNome(String nome) {
        for (Utilitario u : colecaoPocao) {
            if (u.getNome().equals(nome)) {
                return u;
            }
        }
        return null;
    }
}
