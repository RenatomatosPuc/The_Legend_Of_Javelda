package com.thelegendofjavelda.views.Batalhas;

import com.Missao.MissaoFloresta;
import com.thelegendofjavelda.persistence.CsvSaveService;
import com.vaadin.flow.router.Route;

@Route(value = "batalha_1", layout = BatalhaLayout.class)
public class Batalha_1 extends BatalhaBase {
    public Batalha_1(CsvSaveService service) {
        super(service, new MissaoFloresta(service.getDificuldade(), 100), 70, 120);
    }
}