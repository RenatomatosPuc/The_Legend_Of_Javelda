package com.thelegendofjavelda.views.Batalhas;

import com.Missao.MissaoFloresta2;
import com.thelegendofjavelda.persistence.CsvSaveService;
import com.vaadin.flow.router.Route;

@Route(value = "batalha_2", layout = BatalhaLayout.class)
public class Batalha_2 extends BatalhaBase {
    public Batalha_2(CsvSaveService service) {
        super(service, new MissaoFloresta2(service.getDificuldade(), 100), 80, 150);
    }
}