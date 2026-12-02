package com.thelegendofjavelda;

import java.io.UncheckedIOException;

import com.Batalha.Dificuldade;
import com.thelegendofjavelda.persistence.CsvSaveService;
import com.vaadin.flow.component.HasSize;
import com.vaadin.flow.component.Text;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.Notification.Position;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.dom.Style.TextAlign;
import com.vaadin.flow.router.Route;

@Route("")
public class MainView extends VerticalLayout {
    private static final String LARGURA = "250px";
    private static final String ALTURA = "50px";

    private final CsvSaveService csvSaveService;

    public MainView(CsvSaveService csvSaveService) {
        this.csvSaveService = csvSaveService;
        setSizeFull();
        addClassName("menu");

        Button continuar = new Button("Continuar");

        continuar.setEnabled(csvSaveService.existeCampanha());

        continuar.addClickListener(event -> continuarCampanha(continuar));

        ComboBox<Dificuldade> comboDificuldade = new ComboBox<>("Dificuldade");
        comboDificuldade.setPlaceholder("Selecione a dificuldade");
        comboDificuldade.setItems(Dificuldade.values());
        comboDificuldade.addValueChangeListener(event -> {
            if (event.getValue() != null) {
                avisoDificuldade(event.getValue()).open();
            }
        });

        Button novoJogo = new Button("novo Jogo");
        novoJogo.setDisableOnClick(true);

        novoJogo.addClickListener(event -> novoJogo(novoJogo, comboDificuldade.getValue()));

        Button sair = new Button("Sair", event -> System.exit(0));
        sair.addThemeVariants(ButtonVariant.PRIMARY, ButtonVariant.ERROR);

        dimensionar(continuar);
        dimensionar(novoJogo);
        dimensionar(comboDificuldade);

        VerticalLayout mainLayout = new VerticalLayout(
                new H1("The Legend of Javelda!"),
                new Paragraph("Escolha uma opção para começar sua jornada!"),
                continuar, novoJogo, comboDificuldade, sair);
        mainLayout.setAlignItems(Alignment.CENTER);
        mainLayout.getElement().getStyle().setGap("50px");
        mainLayout.setSizeFull();
        add(mainLayout);
    }

    private void continuarCampanha(Button continuar) {
        try {
            if (csvSaveService.carregarCampanha().isEmpty()) {
                Notification.show("Não há campanha em andamento.");
                continuar.setEnabled(false);
                return;
            }
            irPara("jornada");
        } catch (UncheckedIOException | IllegalStateException e) {
            Notification.show("Erro ao carregar a campanha: " + e.getMessage());
            continuar.setEnabled(false);
        }
    }

    private void novoJogo(Button novoJogo, Dificuldade dificuldade) {
        if (dificuldade == null) {
            erroDificuldade().open();
            novoJogo.setEnabled(true);
            return;
        }

        if (!csvSaveService.existeCampanha()) {
            iniciarCampanha(novoJogo, dificuldade);
            return;
        }

        ConfirmDialog dialog = confirmaNovoJogo();
        dialog.addConfirmListener(e -> iniciarCampanha(novoJogo, dificuldade));
        dialog.addCancelListener(e -> novoJogo.setEnabled(true));
        dialog.open();
    }

    private void iniciarCampanha(Button novoJogo, Dificuldade dificuldade) {
        try {
            csvSaveService.iniciarNovaCampanha(String.valueOf(dificuldade));
            irPara("guilda");
        } catch (UncheckedIOException e) {
            Notification.show("Erro ao iniciar nova campanha: " + e.getMessage());
            novoJogo.setEnabled(true);
        }
    }

    private void irPara(String rota) {
        getUI().ifPresent(ui -> ui.navigate(rota));
    }

    private static void dimensionar(HasSize componente) {
        componente.setWidth(LARGURA);
        componente.setHeight(ALTURA);
    }

    private static Notification avisoDificuldade(Dificuldade dificuldade) {
        HorizontalLayout layout = new HorizontalLayout(
                VaadinIcon.INFO_CIRCLE.create(),
                new Text("Dificuldade selecionada: " + dificuldade));
        layout.setAlignItems(Alignment.CENTER);

        Notification aviso = new Notification(layout);
        aviso.setPosition(Position.BOTTOM_START);
        aviso.addThemeVariants(NotificationVariant.LUMO_PRIMARY);
        aviso.setDuration(2000);
        return aviso;
    }

    public static Notification erroDificuldade() {
        HorizontalLayout layout = new HorizontalLayout(
                VaadinIcon.WARNING.create(),
                new Text("Nenhuma dificuldade Selecionada!"));
        layout.setAlignItems(Alignment.CENTER);

        Notification erro = new Notification(layout);
        erro.addThemeVariants(NotificationVariant.ERROR);
        erro.getElement().getStyle().setTextAlign(TextAlign.CENTER);
        erro.setDuration(3000);
        erro.setPosition(Position.BOTTOM_STRETCH);
        return erro;
    }

    public static ConfirmDialog confirmaNovoJogo() {
        ConfirmDialog dialog = new ConfirmDialog();
        dialog.setHeader("Já existe uma campanha em andamento!");
        dialog.setText("Deseja realmente começar um novo jogo?");
        dialog.setCancelable(true);
        dialog.setConfirmText("Sim");
        dialog.setConfirmButtonTheme("error primary");
        return dialog;
    }
}