package com.thelegendofjavelda.views.Batalhas;

import com.Missao.MissaoFloresta5;
import com.thelegendofjavelda.persistence.CsvSaveService;
import com.vaadin.flow.router.Route;

@Route(value = "batalha_5", layout = BatalhaLayout.class)
public class Batalha_5 extends BatalhaBase {
    public Batalha_5(CsvSaveService service) {
        super(service, new MissaoFloresta5(service.getDificuldade(), 100), 200, 400);
    }
}