package com.thelegendofjavelda.persistence;

import org.springframework.stereotype.Service;

import com.Arsenal.InventarioJogador;

// Mantém um único inventário do jogador compartilhado entre as telas (Loja, Inventário...).
// Os itens ficam em memória: são perdidos ao reiniciar a aplicação.
@Service
public class InventarioService {
    private final InventarioJogador inventario = new InventarioJogador();

    public InventarioJogador getInventario() {
        return inventario;
    }
}
