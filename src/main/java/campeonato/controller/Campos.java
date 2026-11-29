package campeonato.controller;

import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;

/**
 * Configurações reutilizáveis para campos de texto.
 *
 * @author Gabriel Gomes, Lyan Gabriel e Vitor Marcelo
 */
final class Campos {

    private Campos() {
    }

    /**
     * Faz o campo aceitar só dígitos, com no máximo {@code maxDigitos} caracteres.
     * O TextFormatter analisa cada alteração ANTES de ela acontecer: se o texto resultante
     * não for só números, a alteração é descartada (retornando null) e nada aparece no campo.
     */
    static void somenteNumeros(TextField campo, int maxDigitos) {
        String padrao = "\\d{0," + maxDigitos + "}";
        campo.setTextFormatter(new TextFormatter<String>(alteracao ->
                alteracao.getControlNewText().matches(padrao) ? alteracao : null));
    }
}
