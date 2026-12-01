package com.thelegendofjavelda.views;

import com.vaadin.flow.component.html.Span;

/**
 * Selo de exibição do ouro do jogador.
 * Usa fundo escuro próprio + texto dourado, para ter contraste alto
 * independentemente da cor de fundo da página (Guilda, Loja, etc.).
 */
public class Ouro extends Span {

    public Ouro(int ouro) {
        addClassName("ouro-badge");
        getElement().setAttribute("aria-label", "Ouro");

        getStyle().set("display", "inline-flex");
        getStyle().set("align-items", "center");
        getStyle().set("gap", "0.4em");
        getStyle().set("padding", "0.35em 0.9em");
        getStyle().set("border-radius", "999px");
        getStyle().set("color", "#c49a45");
        getStyle().set("font-weight", "bold");
        getStyle().set("font-size", "var(--lumo-font-size-l)");
        getStyle().set("width", "fit-content");

        setOuro(ouro);
    }

    public void setOuro(int ouro) {
        setText("Ouro: " + ouro);
    }
}
