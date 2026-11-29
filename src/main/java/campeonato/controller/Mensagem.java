package campeonato.controller;

import java.util.Optional;

import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;

/**
 * Mostra mensagens de erro e de sucesso em um Label (as cores ficam no style.css)
 * e pede confirmação ao usuário antes de ações que apagam dados.
 *
 * @author Gabriel Gomes, Lyan Gabriel e Vitor Marcelo
 */
final class Mensagem {

    private Mensagem() {
    }

    static void erro(Label label, String texto) {
        exibir(label, texto, "msg-erro");
    }

    static void sucesso(Label label, String texto) {
        exibir(label, texto, "msg-sucesso");
    }

    static void limpar(Label label) {
        exibir(label, "", "msg-sucesso");
    }

    private static void exibir(Label label, String texto, String classeCss) {
        label.getStyleClass().removeAll("msg-erro", "msg-sucesso");
        label.getStyleClass().add(classeCss);
        label.setText(texto);
    }

    /**
     * Abre uma janela de confirmação (Alert) e espera a resposta.
     *
     * @param origem     qualquer componente da tela, usado para centralizar o diálogo na janela
     * @param pergunta   texto em destaque, ex.: "Excluir o time Flamingos?"
     * @param detalhe    explicação do que vai acontecer
     * @param textoAcao  texto do botão de confirmar, ex.: "Excluir"
     * @return true se o usuário confirmou
     */
    static boolean confirmar(Node origem, String pergunta, String detalhe, String textoAcao) {
        Alert alerta = criarConfirmacao(origem, pergunta, detalhe, textoAcao);
        ButtonType botaoConfirmar = alerta.getButtonTypes().get(0);

        // showAndWait() bloqueia até o usuário escolher; Optional fica vazio se ele fechar a janela
        Optional<ButtonType> resposta = alerta.showAndWait();
        return resposta.isPresent() && resposta.get() == botaoConfirmar;
    }

    /** Monta o Alert já com o visual do aplicativo (o primeiro botão é o de confirmar). */
    static Alert criarConfirmacao(Node origem, String pergunta, String detalhe, String textoAcao) {
        ButtonType botaoConfirmar = new ButtonType(textoAcao, ButtonBar.ButtonData.OK_DONE);
        ButtonType botaoCancelar = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);

        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, detalhe, botaoConfirmar, botaoCancelar);
        alerta.initOwner(origem.getScene().getWindow());
        alerta.setTitle("Confirmação");
        alerta.setHeaderText(pergunta);
        alerta.setGraphic(null);   // sem o ícone padrão de interrogação

        // O Alert abre em outra janela (outra Scene), então o CSS precisa ser vinculado nela também.
        // Reaproveitamos as folhas de estilo da tela que abriu o diálogo.
        DialogPane painel = alerta.getDialogPane();
        painel.getStylesheets().addAll(origem.getScene().getStylesheets());
        painel.getStyleClass().add("dialogo");
        painel.lookupButton(botaoConfirmar).getStyleClass().add("botao-perigo");
        painel.lookupButton(botaoCancelar).getStyleClass().add("botao-secundario");
        return alerta;
    }
}
