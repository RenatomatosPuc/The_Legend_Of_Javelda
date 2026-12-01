package com.thelegendofjavelda.views.Batalhas;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.router.RouterLayout;
import com.vaadin.flow.server.streams.DownloadHandler;

import java.util.List;

import com.Personagens.Herois.Heroi;
import com.thelegendofjavelda.persistence.CsvSaveService;

public class BatalhaLayout extends Div implements RouterLayout {
    DownloadHandler arenaHandler;
    DownloadHandler spriteHandler;
    DownloadHandler spriteEquipeHandler;

    Image spriteInimigo;
    HorizontalLayout spriteEquipe;

    public BatalhaLayout() {

        addClassName("layout-batalha");
        arenaHandler = DownloadHandler.forClassResource(getClass(), "/images/arena/arena.png", "arena.png");
        Image fundo = new Image(arenaHandler, "arena.png");
        fundo.addClassName("arena-fundo");
        fundo.setSizeFull();

        spriteHandler = DownloadHandler.forClassResource(getClass(), "/images/arena/sprite_goblin.png",
                "sprite_goblin.png");

        spriteInimigo = new Image(spriteHandler, "sprite_goblin.png");
        spriteInimigo.addClassName("grupo-inimigo");

        spriteEquipe = criarSpriteEquipe();
        spriteEquipe.addClassName("grupo-equipe");

        add(fundo, spriteEquipe, spriteInimigo);
    }

    public HorizontalLayout criarSpriteEquipe() {
        CsvSaveService service = new CsvSaveService();
        List<Heroi> equipe = service.getEquipe();
        String nome;
        String caminho;
        HorizontalLayout sprite = new HorizontalLayout();
        sprite.setSpacing(false);
        sprite.setPadding(false);

        for (Heroi heroi : equipe) {
            caminho = "/images/herois/" + heroi.getClasse().toString().toLowerCase() + ".png";
            nome = heroi.getClasse().toString().toLowerCase() + ".png";
            DownloadHandler handler = DownloadHandler.forClassResource(getClass(), caminho, nome);
            Image heroiImage = new Image(handler, nome);
            heroiImage.addClassName("sprite-heroi");
            sprite.add(heroiImage);
        }
        return sprite;
    }

}
