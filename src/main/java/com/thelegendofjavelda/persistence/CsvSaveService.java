package com.thelegendofjavelda.persistence;

import org.springframework.stereotype.Service;

import com.Batalha.Dificuldade;
import com.Personagens.Herois.Arqueiro;
import com.Personagens.Herois.Classe;
import com.Personagens.Herois.Clerigo;
import com.Personagens.Herois.Guerreiro;
import com.Personagens.Herois.Heroi;
import com.Personagens.Herois.Mago;
import com.vaadin.flow.component.notification.Notification;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.logging.Logger;

@Service
public class CsvSaveService {
    private static final Path DATA = Path.of("data");
    private static final Path HEROIS_CSV = DATA.resolve("heroes.csv");
    private static final Path GUILDA_CSV = DATA.resolve("guilda.csv");
    private static final Path INVENTARIO_CSV = DATA.resolve("inventario.csv");
    private static final Path BATALHA_CSV = DATA.resolve("batalha.csv");
    private static final Path INVENTARIO_HEROI_CSV = DATA.resolve("inventarioHeroi.csv");

    private static final String HEROIS_HEADER = "id,nome,classe,nivel,vidaMaxima,vidaAtual,ataque,defesa,experiencia";
    private static final String GUILDA_HEADER = "id,nome,classe,nivel,vidaMaxima,vidaAtual,ataque,defesa,experiencia";
    private static final String INVENTARIO_HEADER = "tipo,nome,ataque,defesa,cura,quantidade,durabilidade,heroi_id";
    private static final String BATALHA_HEADER = "ouro,tipo,dificuldade,mapa_atual,batalha_atual,campanha_concluida,id_batalha,resultado";
    private static final Set<String> DIFICULDADES = Set.of("FACIL", "MEDIO", "DIFICIL");
    private static final Logger LOGGER = Logger.getLogger(CsvSaveService.class.getName());
    private Notification n = new Notification();

    public boolean existeCampanha() {
        return Files.isRegularFile(HEROIS_CSV) && Files.isRegularFile(GUILDA_CSV) && Files.isRegularFile(INVENTARIO_CSV)
                && Files.isRegularFile(BATALHA_CSV) && Files.isRegularFile(INVENTARIO_HEROI_CSV);
    }

    public CampanhaSalva iniciarNovaCampanha(String dificuldade) {
        n.show("Iniciando nova campanha com dificuldade: " + dificuldade);
        if (dificuldade == null || !DIFICULDADES.contains(dificuldade)) {
            throw new IllegalArgumentException("Escolha uma dificuldade valida: facil, normal ou dificil");
        }

        String estadoInicial = BATALHA_HEADER
                + System.lineSeparator()
                + "0,CAMPANHA," + dificuldade + ",1,1,false,0,0"
                + System.lineSeparator();

        try {
            Files.createDirectories(DATA);
            Files.writeString(HEROIS_CSV, HEROIS_HEADER + System.lineSeparator());
            Files.writeString(GUILDA_CSV, GUILDA_HEADER + System.lineSeparator());
            Files.writeString(INVENTARIO_CSV, INVENTARIO_HEADER + System.lineSeparator());
            Files.writeString(INVENTARIO_HEROI_CSV, INVENTARIO_HEADER + System.lineSeparator());
            Files.writeString(BATALHA_CSV, estadoInicial);
            n.show("Arquivos criados com sucesso em " + DATA);
            return new CampanhaSalva(dificuldade, 1, 1, false);
        } catch (IOException erro) {
            throw new UncheckedIOException(
                    "Não foi possivel criar os arquivos da campanha em " + DATA, erro);
        }

    }

    public Optional<CampanhaSalva> carregarCampanha() { // codigo gerado por VSCODE, verificar se está correto
        if (!existeCampanha()) {
            return Optional.empty();
        }

        try {
            validarCabecalho(HEROIS_CSV, HEROIS_HEADER);
            validarCabecalho(GUILDA_CSV, GUILDA_HEADER);
            validarCabecalho(INVENTARIO_CSV, INVENTARIO_HEADER);
            validarCabecalho(INVENTARIO_HEROI_CSV, INVENTARIO_HEADER);
            List<String> linhas = Files.readAllLines(BATALHA_CSV, StandardCharsets.UTF_8);
            validarPrimeiraLinha(BATALHA_CSV, linhas, BATALHA_HEADER);
            return lerEstadoCampanha(linhas);
        } catch (IOException erro) {
            throw new UncheckedIOException(
                    "Não foi possivel ler os arquivos da campanha em " + DATA, erro);
        }
    }

    private void validarCabecalho(Path arquivo, String cabecalhoEsperado) throws IOException {
        List<String> linhas = Files.readAllLines(arquivo, StandardCharsets.UTF_8);
        validarPrimeiraLinha(arquivo, linhas, cabecalhoEsperado);
    }

    private void validarPrimeiraLinha(Path arquivo, List<String> linhas, String cabecalhoEsperado) {
        if (linhas.isEmpty() || !linhas.get(0).equals(cabecalhoEsperado)) {
            throw new IllegalStateException("Arquivo " + arquivo + " corrompido ou com cabeçalho inválido.");
        }
    }

    private Optional<CampanhaSalva> lerEstadoCampanha(List<String> linhas) {
        CampanhaSalva encontrada = null;

        for (int i = 1; i < linhas.size(); i++) {
            String linha = linhas.get(i);
            if (linha.isBlank()) {
                continue;
            }
            String[] campos = linha.split(",", -1);
            if (campos.length != 8) {
                throw new IllegalStateException("Arquivo " + BATALHA_CSV + " corrompido ou com formato inválido.");
            }
            if (!campos[1].equals("CAMPANHA")) {
                continue;
            }
            if (encontrada != null) {
                throw new IllegalStateException("Arquivo " + BATALHA_CSV + " corrompido ou com formato inválido.");
            }
            String dificuldade = campos[2];
            if (!DIFICULDADES.contains(dificuldade)) {
                throw new IllegalStateException("Arquivo " + BATALHA_CSV + " corrompido ou com formato inválido.");
            }
            int mapa = numPositivo(campos[3], "mapa atual", i);
            int batalha = numPositivo(campos[4], "batalha atual", i);
            boolean concluida = booleano(campos[5], i);
            encontrada = new CampanhaSalva(dificuldade, batalha, mapa, concluida);
        }
        return Optional.ofNullable(encontrada);
    }

    private int numPositivo(String valor, String campo, int linha) {
        try {
            int numero = Integer.parseInt(valor);
            if (numero < 1) {
                throw new NumberFormatException("Valor não é positivo");
            }
            return numero;
        } catch (NumberFormatException e) {
            throw new IllegalStateException(
                    "Campo " + campo + " inválido na linha " + (linha + 1) + " de " + BATALHA_CSV, e);
        }
    }

    private void validarCampoCsv(String campo) {
        if (campo == null || campo.contains(",") || campo.contains("\n") || campo.contains("\r")) {
            throw new IllegalArgumentException("Campo inválido para CSV: " + campo);
        }
    }

    public void salvarGuilda(List<Heroi> herois) throws IOException {
        if (herois == null) {
            throw new IllegalArgumentException("Lista de heróis não pode ser nula.");
        }

        List<String> linhas = new ArrayList<>();
        linhas.add(GUILDA_HEADER);

        for (Heroi heroi : herois) {
            validarCampoCsv(heroi.getNome());

            linhas.add(String.join(",",
                    Integer.toString(heroi.getId()),
                    heroi.getNome(),
                    heroi.getClasse().name(),
                    Integer.toString(heroi.getNivel()),
                    Double.toString(heroi.getVidaMaxima()),
                    Double.toString(heroi.getVidaAtual()),
                    Double.toString(heroi.getAtaque()),
                    Double.toString(heroi.getDefesa()),
                    Double.toString(heroi.getExperiencia())));
        }

        Files.write(GUILDA_CSV, linhas, StandardCharsets.UTF_8);
    }

    public List<Heroi> carregarGuilda() throws IOException {
        if (!Files.exists(GUILDA_CSV)) {
            return new ArrayList<>();
        }

        List<String> linhas = Files.readAllLines(GUILDA_CSV, StandardCharsets.UTF_8);

        if (linhas.isEmpty() || !linhas.get(0).equals(GUILDA_HEADER)) {
            throw new IOException("Arquivo " + GUILDA_CSV + " corrompido ou com cabeçalho inválido.");
        }

        List<Heroi> herois = new ArrayList<>();
        for (int i = 1; i < linhas.size(); i++) {
            if (linhas.get(i).isBlank()) {
                continue;
            }
            String[] campos = linhas.get(i).split(",", -1);
            if (campos.length != 9) {
                throw new IOException("Formato inválido na linha " + (i + 1) + " do arquivo: " + GUILDA_CSV);
            }
            Classe classe = Classe.valueOf(campos[2]);
            int nivel = Integer.parseInt(campos[3]);
            Heroi heroi = switch (classe) {
                case ARQUEIRO -> new Arqueiro(nivel);
                case CLERIGO -> new Clerigo(nivel);
                case MAGO -> new Mago(nivel);
                case GUERREIRO -> new Guerreiro(nivel);
            };
            heroi.setNome(campos[1]);
            heroi.setId(Integer.parseInt(campos[0]));
            heroi.setNivel(nivel);
            heroi.setVidaMaxima(Double.parseDouble(campos[4]));
            heroi.setVidaAtual(Double.parseDouble(campos[5]));
            heroi.setAtaque(Double.parseDouble(campos[6]));
            heroi.setDefesa(Double.parseDouble(campos[7]));
            heroi.setExperiencia(Double.parseDouble(campos[8]));
            herois.add(heroi);
        }

        return herois;
    }

    public List<Heroi> carregarHerois(Path arquivoCSV) throws IOException {
        if (!Files.exists(arquivoCSV)) {
            return List.of();
        }
        List<String> linhas = Files.readAllLines(arquivoCSV, StandardCharsets.UTF_8);
        validarCabecalho(arquivoCSV, HEROIS_HEADER);

        List<Heroi> membros = new ArrayList<>();

        for (int i = 1; i < linhas.size(); i++) {
            String linha = linhas.get(i);
            if (linha.isBlank()) {
                continue;
            }
            String[] campos = linha.split(",", -1);
            if (campos.length != 9) {
                throw new IOException("Formato inválido na linha " + (i + 1) + " do arquivo: " + arquivoCSV);
            }
            try {
                int id = Integer.parseInt(campos[0]);
                String nome = campos[1];
                String classe = campos[2];
                int nivel = Integer.parseInt(campos[3]);
                double vidaMaxima = Double.parseDouble(campos[4]);
                double vidaAtual = Double.parseDouble(campos[5]);
                double ataque = Double.parseDouble(campos[6]);
                double defesa = Double.parseDouble(campos[7]);
                double experiencia = Double.parseDouble(campos[8]);
                Heroi heroi = switch (classe) {
                    case "ARQUEIRO" -> new Arqueiro(nivel);
                    case "CLERIGO" -> new Clerigo(nivel);
                    case "MAGO" -> new Mago(nivel);
                    case "GUERREIRO" -> new Guerreiro(nivel);
                    default ->
                        throw new IllegalStateException("Classe inválida na linha " + (i + 1) + " de " + arquivoCSV);
                };
                heroi.setNome(nome);
                heroi.setNivel(nivel);
                heroi.setVidaMaxima(vidaMaxima);
                heroi.setVidaAtual(vidaAtual);
                heroi.setAtaque(ataque);
                heroi.setDefesa(defesa);
                heroi.setExperiencia(experiencia);
                heroi.setId(id);
                membros.add(heroi);
            } catch (NumberFormatException e) {
                LOGGER.warning("Linha " + (i + 1) + " ignorada em "
                        + arquivoCSV + ": " + e.getMessage());
            }
        }
        return membros;
    }

    private boolean booleano(String valor, int linha) {
        if (valor.equalsIgnoreCase("true")) {
            return true;
        }
        if (valor.equalsIgnoreCase("false")) {
            return false;
        }
        throw new IllegalStateException("campanha_concluida inválido na linha " + (linha + 1) + " de " + BATALHA_CSV);
    }

    // Ouro do jogador: primeira coluna da linha CAMPANHA do batalha.csv
    public synchronized int getOuro() {
        try {
            List<String> linhas = Files.readAllLines(BATALHA_CSV, StandardCharsets.UTF_8);
            for (int i = 1; i < linhas.size(); i++) {
                String[] campos = linhas.get(i).split(",", -1);
                if (campos.length == 8 && campos[1].equals("CAMPANHA")) {
                    return Integer.parseInt(campos[0].trim());
                }
            }
        } catch (IOException | NumberFormatException e) {
            LOGGER.warning("Não foi possível ler o ouro: " + e.getMessage());
        }
        return 0;
    }

    // Soma ouro ao saldo do jogador e grava no batalha.csv
    public synchronized void adicionarOuro(int quantidade) throws IOException {
        if (quantidade <= 0) {
            return;
        }
        List<String> linhas = new ArrayList<>(Files.readAllLines(BATALHA_CSV, StandardCharsets.UTF_8));
        for (int i = 1; i < linhas.size(); i++) {
            String[] campos = linhas.get(i).split(",", -1);
            if (campos.length == 8 && campos[1].equals("CAMPANHA")) {
                int atual;
                try {
                    atual = Integer.parseInt(campos[0].trim());
                } catch (NumberFormatException e) {
                    atual = 0;
                }
                campos[0] = Integer.toString(atual + quantidade);
                linhas.set(i, String.join(",", campos));
                Files.write(BATALHA_CSV, linhas, StandardCharsets.UTF_8);
                return;
            }
        }
        throw new IOException("Linha CAMPANHA não encontrada em " + BATALHA_CSV);
    }

    // Desconta ouro do saldo do jogador; retorna false se o saldo for insuficiente
    public synchronized boolean gastarOuro(int quantidade) throws IOException {
        if (quantidade <= 0) {
            return true;
        }
        List<String> linhas = new ArrayList<>(Files.readAllLines(BATALHA_CSV, StandardCharsets.UTF_8));
        for (int i = 1; i < linhas.size(); i++) {
            String[] campos = linhas.get(i).split(",", -1);
            if (campos.length == 8 && campos[1].equals("CAMPANHA")) {
                int atual;
                try {
                    atual = Integer.parseInt(campos[0].trim());
                } catch (NumberFormatException e) {
                    atual = 0;
                }
                if (atual < quantidade) {
                    return false;
                }
                campos[0] = Integer.toString(atual - quantidade);
                linhas.set(i, String.join(",", campos));
                Files.write(BATALHA_CSV, linhas, StandardCharsets.UTF_8);
                return true;
            }
        }
        throw new IOException("Linha CAMPANHA não encontrada em " + BATALHA_CSV);
    }

    public List<Heroi> getEquipe() {
        try {
            // return carregarHerois(HEROIS_CSV);
            return carregarGuilda();
        } catch (IOException e) {
            Notification.show("Erro ao carregar membros da equipe: " + e.getMessage());
            return List.of();
        }
    }

    public Dificuldade getDificuldade() {
        return carregarCampanha().map(c -> Dificuldade.valueOf(c.dificuldade())).orElse(Dificuldade.FACIL);
    }

}
