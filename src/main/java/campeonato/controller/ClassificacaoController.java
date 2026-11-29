package campeonato.controller;

import java.util.function.Predicate;

import campeonato.model.Artilheiro;
import campeonato.model.Campeonato;
import campeonato.model.Time;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.collections.FXCollections;
import javafx.css.PseudoClass;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

/**
 * Controller da tabela de classificação.
 *
 * @author Gabriel Gomes, Lyan Gabriel e Vitor Marcelo
 */
public class ClassificacaoController {

    @FXML
    private TableView<Time> tabelaClassificacao;

    @FXML
    private TableColumn<Time, Number> colPosicao;

    @FXML
    private TableColumn<Time, String> colTime;

    @FXML
    private TableColumn<Time, Number> colPontos;

    @FXML
    private TableColumn<Time, Number> colJogos;

    @FXML
    private TableColumn<Time, Number> colVitorias;

    @FXML
    private TableColumn<Time, Number> colEmpates;

    @FXML
    private TableColumn<Time, Number> colDerrotas;

    @FXML
    private TableColumn<Time, Number> colGolsPro;

    @FXML
    private TableColumn<Time, Number> colGolsContra;

    @FXML
    private TableColumn<Time, Number> colSaldo;

    @FXML
    private TableView<Artilheiro> tabelaArtilharia;

    @FXML
    private TableColumn<Artilheiro, Number> colArtPosicao;

    @FXML
    private TableColumn<Artilheiro, String> colArtNome;

    @FXML
    private TableColumn<Artilheiro, String> colArtTime;

    @FXML
    private TableColumn<Artilheiro, Number> colArtGols;

    // Pseudo-classe CSS própria: no style.css, ".table-row-cell:lider" pinta a linha do 1º colocado
    private static final PseudoClass LIDER = PseudoClass.getPseudoClass("lider");

    @FXML
    private void initialize() {
        // O líder só é destacado depois que ele jogou; o artilheiro sempre tem gols
        destacarPrimeiraLinha(tabelaClassificacao, time -> time.getJogos() > 0);
        destacarPrimeiraLinha(tabelaArtilharia, artilheiro -> true);

        colArtPosicao.setCellValueFactory(
                dados -> new SimpleIntegerProperty(tabelaArtilharia.getItems().indexOf(dados.getValue()) + 1));
        colArtNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colArtTime.setCellValueFactory(new PropertyValueFactory<>("time"));
        colArtGols.setCellValueFactory(new PropertyValueFactory<>("gols"));

        // A posição é a linha do time na tabela já ordenada
        colPosicao.setCellValueFactory(
                dados -> new SimpleIntegerProperty(tabelaClassificacao.getItems().indexOf(dados.getValue()) + 1));
        colTime.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colPontos.setCellValueFactory(new PropertyValueFactory<>("pontos"));
        colJogos.setCellValueFactory(new PropertyValueFactory<>("jogos"));
        colVitorias.setCellValueFactory(new PropertyValueFactory<>("vitorias"));
        colEmpates.setCellValueFactory(new PropertyValueFactory<>("empates"));
        colDerrotas.setCellValueFactory(new PropertyValueFactory<>("derrotas"));
        colGolsPro.setCellValueFactory(new PropertyValueFactory<>("golsPro"));
        colGolsContra.setCellValueFactory(new PropertyValueFactory<>("golsContra"));
        colSaldo.setCellValueFactory(new PropertyValueFactory<>("saldoGols"));
    }

    /**
     * Troca a fábrica de linhas da tabela: cada TableRow liga/desliga a pseudo-classe :lider
     * conforme a posição (índice 0 = primeira linha) e a condição recebida.
     */
    private static <T> void destacarPrimeiraLinha(TableView<T> tabela, Predicate<T> condicao) {
        tabela.setRowFactory(t -> new TableRow<T>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                boolean lider = !empty && item != null && getIndex() == 0 && condicao.test(item);
                pseudoClassStateChanged(LIDER, lider);
            }
        });
    }

    public void setCampeonato(Campeonato campeonato) {
        // Os valores de cada linha são Properties (atualizam sozinhos); a ordem vem do Campeonato
        tabelaClassificacao.setItems(FXCollections.observableArrayList(campeonato.getClassificacao()));
        tabelaArtilharia.setItems(FXCollections.observableArrayList(campeonato.getArtilharia()));
    }
}
