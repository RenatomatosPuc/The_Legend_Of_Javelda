package com.thelegendofjavelda.views.Batalhas;

import com.Missao.MissaoFloresta4;
import com.thelegendofjavelda.persistence.CsvSaveService;
import com.vaadin.flow.router.Route;

@Route(value = "batalha_4", layout = BatalhaLayout.class)
public class Batalha_4 extends BatalhaBase {
    public Batalha_4(CsvSaveService service) {
        super(service, new MissaoFloresta4(service.getDificuldade(), 100), 120, 280);
    }
}