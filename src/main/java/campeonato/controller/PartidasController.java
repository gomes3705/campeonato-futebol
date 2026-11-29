package campeonato.controller;

import campeonato.model.Campeonato;
import campeonato.model.Jogador;
import campeonato.model.Partida;
import campeonato.model.Time;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.cell.TextFieldListCell;
import javafx.util.StringConverter;

/**
 * Controller das partidas: gerar confrontos, registrar resultados (com os autores dos gols)
 * e consultar o histórico.
 *
 * @author Gabriel Gomes, Lyan Gabriel e Vitor Marcelo
 */
public class PartidasController {

    @FXML
    private Label lblPendentes;

    @FXML
    private Label lblRealizadas;

    @FXML
    private Label lblSelecionada;

    @FXML
    private Label lblGolsCasa;

    @FXML
    private Label lblGolsVisitante;

    @FXML
    private TextField txtGolsCasa;

    @FXML
    private TextField txtGolsVisitante;

    @FXML
    private ComboBox<Jogador> cbAutor;

    @FXML
    private Button btnAdicionarGol;

    @FXML
    private ListView<Jogador> listaAutores;

    @FXML
    private Button btnRemoverGol;

    @FXML
    private Button btnRegistrar;

    @FXML
    private Button btnDesfazer;

    @FXML
    private Label lblUltimo;

    @FXML
    private Label lblMensagem;

    @FXML
    private TableView<Partida> tabelaPendentes;

    @FXML
    private TableColumn<Partida, Number> colPendOrdem;

    @FXML
    private TableColumn<Partida, Time> colPendCasa;

    @FXML
    private TableColumn<Partida, Time> colPendVisitante;

    @FXML
    private TableView<Partida> tabelaHistorico;

    @FXML
    private TableColumn<Partida, Time> colHistCasa;

    @FXML
    private TableColumn<Partida, String> colHistPlacar;

    @FXML
    private TableColumn<Partida, Time> colHistVisitante;

    @FXML
    private TableColumn<Partida, String> colHistAutores;

    // Listas exibidas nas tabelas (cópias das coleções do Campeonato, recarregadas a cada mudança)
    private final ObservableList<Partida> pendentes = FXCollections.observableArrayList();
    private final ObservableList<Partida> realizadas = FXCollections.observableArrayList();

    // Autores dos gols da próxima partida: um item por gol (o mesmo jogador pode repetir)
    private final ObservableList<Jogador> autores = FXCollections.observableArrayList();

    private Campeonato campeonato;

    @FXML
    private void initialize() {
        // Posição na fila: 1 é a próxima partida a ser jogada
        colPendOrdem.setCellValueFactory(dados -> new SimpleIntegerProperty(pendentes.indexOf(dados.getValue()) + 1));
        // O Time é exibido pelo nome (toString)
        colPendCasa.setCellValueFactory(new PropertyValueFactory<>("timeCasa"));
        colPendVisitante.setCellValueFactory(new PropertyValueFactory<>("timeVisitante"));
        colHistCasa.setCellValueFactory(new PropertyValueFactory<>("timeCasa"));
        colHistPlacar.setCellValueFactory(new PropertyValueFactory<>("placar"));
        colHistVisitante.setCellValueFactory(new PropertyValueFactory<>("timeVisitante"));
        colHistAutores.setCellValueFactory(new PropertyValueFactory<>("autoresTexto"));

        // O jogador aparece como "Nome (Time)" no ComboBox e na lista de autores
        StringConverter<Jogador> conversor = new StringConverter<>() {
            @Override
            public String toString(Jogador jogador) {
                return jogador == null ? "" : jogador.getNome() + " (" + nomeDoTime(jogador) + ")";
            }

            @Override
            public Jogador fromString(String texto) {
                return null;   // o ComboBox não é editável
            }
        };
        cbAutor.setConverter(conversor);
        // O JavaFX não mostra de novo o promptText depois que o valor volta a null,
        // então a célula do botão exibe o texto de ajuda quando não há jogador escolhido
        cbAutor.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Jogador jogador, boolean empty) {
                super.updateItem(jogador, empty);
                setText(empty || jogador == null ? cbAutor.getPromptText() : conversor.toString(jogador));
            }
        });
        listaAutores.setCellFactory(TextFieldListCell.forListView(conversor));
        listaAutores.setItems(autores);

        btnAdicionarGol.disableProperty().bind(cbAutor.valueProperty().isNull());
        btnRemoverGol.disableProperty().bind(listaAutores.getSelectionModel().selectedItemProperty().isNull());

        tabelaPendentes.setItems(pendentes);
        tabelaHistorico.setItems(realizadas);

        lblPendentes.textProperty().bind(Bindings.size(pendentes).asString("Pendentes: %d"));
        lblRealizadas.textProperty().bind(Bindings.size(realizadas).asString("Realizadas: %d"));

        Campos.somenteNumeros(txtGolsCasa, 2);
        Campos.somenteNumeros(txtGolsVisitante, 2);

        // A fila não permite escolher uma partida do meio: a tabela só mostra a ordem
        tabelaPendentes.setSelectionModel(null);
        tabelaPendentes.setFocusTraversable(false);
        btnRegistrar.disableProperty().bind(Bindings.isEmpty(pendentes));
        // Só dá para desfazer se já houver algum resultado registrado
        btnDesfazer.disableProperty().bind(Bindings.isEmpty(realizadas));
    }

    public void setCampeonato(Campeonato campeonato) {
        this.campeonato = campeonato;
        atualizarListas();
    }

    @FXML
    private void gerarConfrontos() {
        try {
            int novos = campeonato.gerarConfrontos();
            atualizarListas();
            if (novos == 0) {
                Mensagem.sucesso(lblMensagem, "Todos os confrontos já foram gerados.");
            } else {
                Mensagem.sucesso(lblMensagem, novos + " confronto(s) gerado(s)!");
            }
        } catch (IllegalStateException e) {
            Mensagem.erro(lblMensagem, e.getMessage());
        }
    }

    @FXML
    private void registrarResultado() {
        try {
            int golsCasa = Integer.parseInt(txtGolsCasa.getText().trim());
            int golsVisitante = Integer.parseInt(txtGolsVisitante.getText().trim());
            Partida partida = campeonato.registrarResultado(golsCasa, golsVisitante, autores);

            txtGolsCasa.clear();
            txtGolsVisitante.clear();
            atualizarListas();
            Mensagem.sucesso(lblMensagem, "Partida registrada: " + partida);
        } catch (NumberFormatException e) {
            Mensagem.erro(lblMensagem, "Preencha os gols dos dois times!");
        } catch (IllegalArgumentException | IllegalStateException e) {
            Mensagem.erro(lblMensagem, e.getMessage());
        }
    }

    @FXML
    private void desfazerUltimoResultado() {
        Partida ultimo = campeonato.getUltimoResultado();
        if (ultimo == null) {
            return;
        }
        boolean confirmou = Mensagem.confirmar(tabelaHistorico, "Desfazer o resultado " + ultimo + "?",
                "Os pontos, gols e autores desta partida serão retirados e ela volta a ser a próxima da fila.",
                "Desfazer");
        if (!confirmou) {
            return;
        }
        try {
            Partida partida = campeonato.desfazerUltimoResultado();
            atualizarListas();
            Mensagem.sucesso(lblMensagem, "Resultado desfeito: " + partida + " voltou a ser a próxima partida.");
        } catch (IllegalStateException e) {
            Mensagem.erro(lblMensagem, e.getMessage());
        }
    }

    @FXML
    private void adicionarAutor() {
        autores.add(cbAutor.getValue());
        Mensagem.limpar(lblMensagem);
    }

    @FXML
    private void removerAutor() {
        // remove só o gol selecionado (pela posição), não todos os gols do jogador
        autores.remove(listaAutores.getSelectionModel().getSelectedIndex());
    }

    private String nomeDoTime(Jogador jogador) {
        for (Time time : campeonato.getTimes()) {
            if (time.getElenco().contains(jogador)) {
                return time.getNome();
            }
        }
        return "?";
    }

    // Recarrega as tabelas a partir do Campeonato; a primeira da fila é a próxima partida
    private void atualizarListas() {
        pendentes.setAll(campeonato.getPartidasPendentes());
        realizadas.setAll(campeonato.getHistorico());
        tabelaPendentes.refresh();   // recalcula a coluna de ordem
        mostrarProxima(campeonato.getProximaPartida());
        Partida ultimo = campeonato.getUltimoResultado();   // topo da pilha
        lblUltimo.setText(ultimo == null ? "" : "Último: " + ultimo);
    }

    private void mostrarProxima(Partida partida) {
        autores.clear();
        cbAutor.setValue(null);
        if (partida == null) {
            cbAutor.setItems(FXCollections.observableArrayList());
            lblSelecionada.setText("Nenhuma partida pendente.");
            lblGolsCasa.setText("Mandante");
            lblGolsVisitante.setText("Visitante");
            return;
        }
        lblSelecionada.setText("Próxima partida da fila (" + pendentes.size() + " pendente(s)):");
        // Possíveis autores: jogadores dos dois times
        ObservableList<Jogador> jogadores = FXCollections.observableArrayList(partida.getTimeCasa().getElenco());
        jogadores.addAll(partida.getTimeVisitante().getElenco());
        cbAutor.setItems(jogadores);
        lblGolsCasa.setText(partida.getTimeCasa().getNome());
        lblGolsVisitante.setText(partida.getTimeVisitante().getNome());
    }
}
