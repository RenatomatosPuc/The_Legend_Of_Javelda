package com.thelegendofjavelda.views.Batalhas;

import com.Missao.MissaoFloresta3;
import com.thelegendofjavelda.persistence.CsvSaveService;
import com.vaadin.flow.router.Route;

@Route(value = "batalha_3", layout = BatalhaLayout.class)
public class Batalha_3 extends BatalhaBase {
    public Batalha_3(CsvSaveService service) {
        super(service, new MissaoFloresta3(service.getDificuldade(), 100), 100, 200);
    }
}