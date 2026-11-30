package com.Arsenal.Itens.Pocoes;

import java.util.ArrayList;

import com.Arsenal.Itens.Utilitario;
import com.Arsenal.Itens.Pocoes.Ataque.PocaoAtaque;
import com.Arsenal.Itens.Pocoes.Ataque.*;
import com.Arsenal.Itens.Pocoes.Cura.*;

public class ColecaoPocao {
    ArrayList<Utilitario> colecaoPocao = new ArrayList<>();

    public ColecaoPocao() {
        this.colecaoPocao.add(new PocaoAtaqueNivel1());
        this.colecaoPocao.add(new PocaoAtaqueNivel2());
        this.colecaoPocao.add(new PocaoAtaqueNivel3());
        this.colecaoPocao.add(new PocaoCuraNivel1());
        this.colecaoPocao.add(new PocaoCuraNivel2());
        this.colecaoPocao.add(new PocaoCuraNivel3());
    }

}
