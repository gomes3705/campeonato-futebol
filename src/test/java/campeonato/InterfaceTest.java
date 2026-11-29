package campeonato;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import javafx.application.Platform;
import javafx.css.PseudoClass;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.stage.Stage;
import javafx.stage.Window;

/**
 * Teste da interface: abre o aplicativo de verdade e o usa como um usuário (menu, digitação
 * tecla a tecla, botões e diálogos de confirmação). Os passos dependem um do outro e rodam em ordem.
 *
 * Uma janela do aplicativo aparece na tela durante alguns segundos.
 *
 * @author Gabriel Gomes, Lyan Gabriel e Vitor Marcelo
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class InterfaceTest {

    private static Stage stage;

    @BeforeAll
    static void abrirAplicativo() throws Exception {
        CountDownLatch pronto = new CountDownLatch(1);
        Platform.startup(() -> {
            try {
                stage = new Stage();
                new MainApp().start(stage);
            } catch (Exception e) {
                throw new IllegalStateException(e);
            } finally {
                pronto.countDown();
            }
        });
        assertTrue(pronto.await(15, TimeUnit.SECONDS), "o aplicativo não abriu");
    }

    @AfterAll
    static void fecharAplicativo() throws Exception {
        fx(() -> {
            stage.close();
            return null;
        });
        Platform.exit();
    }

    // ================================================================ passos

    @Test
    @Order(1)
    @DisplayName("1. Times: campos numéricos, cadastro e validações")
    void times() throws Exception {
        nav("Times");
        digitar("#txtIdadeTecnico", "4a5x");
        assertEquals("45", texto("#txtIdadeTecnico"), "a idade só deve aceitar dígitos");
        limpar("#txtIdadeTecnico");
        digitar("#txtIdadeTecnico", "123");
        assertEquals("12", texto("#txtIdadeTecnico"), "a idade deve ter no máximo 2 dígitos");

        cadastrarTime("Flamingos", "Renato", "50");
        assertEquals("Time cadastrado!", msg());
        cadastrarTime("Leões do Norte", "Abel", "45");
        cadastrarTime("Tubarões", "Dorival", "60");
        cadastrarTime("Falcões", "Tite", "62");
        assertEquals(4, tamanho("#tabelaTimes"));

        cadastrarTime("Velhos", "Zagallo", "90");
        assertTrue(msg().contains("entre 14 e 80"), msg());
        cadastrarTime("flamingos", "Outro", "40");
        assertTrue(msg().contains("Já existe"), msg());
        cadastrarTime("", "Sem nome", "40");
        assertTrue(msg().contains("vazio"), msg());
    }

    @Test
    @Order(2)
    @DisplayName("2. Jogadores: cadastro, validações, edição, remover com confirmação e defesas")
    void jogadores() throws Exception {
        nav("Jogadores");
        String[][] elencos = {
            {"Flamingos", "G:Rossi:30:1", "Pedro:22:Atacante:9", "Lucas:24:Meia:10"},
            {"Leões do Norte", "G:Santos:28:1", "Bruno:25:Atacante:9", "Caio:23:Meia:8"},
            {"Tubarões", "Diego:21:Atacante:11", "Rafael:26:Zagueiro:4"},
            {"Falcões", "Gabriel:20:Atacante:7", "Mateus:29:Volante:5"}};
        for (String[] elenco : elencos) {
            escolherTime(elenco[0]);
            for (int i = 1; i < elenco.length; i++) {
                String[] p = elenco[i].split(":");
                if (p[0].equals("G")) {
                    cadastrarJogador("Goleiro", p[1], p[2], p[3], null);
                } else {
                    cadastrarJogador("Jogador", p[0], p[1], p[3], p[2]);
                }
                assertEquals("Jogador cadastrado!", msg(), elenco[i]);
            }
        }

        escolherTime("Flamingos");
        assertEquals("Elenco: 3/30", lbl("#lblElenco"));
        cadastrarJogador("Jogador", "Zé", "20", "0", "Meia");
        assertTrue(msg().contains("entre 1 e 99"), msg());
        clicar("Limpar");
        digitar("#txtCamisa", "100");
        assertEquals("10", texto("#txtCamisa"), "a camisa deve ter no máximo 2 dígitos");
        cadastrarJogador("Jogador", "Zé", "20", "9", "Meia");
        assertTrue(msg().contains("já está em uso"), msg());
        cadastrarJogador("Jogador", "Zé", "13", "15", "Meia");
        assertTrue(msg().contains("entre 14 e 80"), msg());

        clicar("Limpar");
        fx(() -> {
            combo("#cbTipo").setValue("Goleiro");
            return null;
        });
        assertTrue(fx(() -> campo("#txtPosicao").isDisabled()), "goleiro deve travar a posição");
        assertEquals("Goleiro", texto("#txtPosicao"));
        clicar("Limpar");

        selecionarLinha("#tabelaElenco", 2);
        assertEquals("Lucas", texto("#txtNome"), "selecionar deve preencher o formulário");
        limpar("#txtNome");
        digitar("#txtNome", "Lucas Lima");
        clicar("Salvar");
        assertEquals("Jogador atualizado!", msg());

        cadastrarJogador("Jogador", "Reserva", "19", "20", "Lateral");
        selecionarLinha("#tabelaElenco", 3);
        DialogPane dialogo = clicarEsperandoDialogo("Remover");
        assertEquals("Remover Reserva do elenco?", dialogo.getHeaderText());
        responder(dialogo, "Cancelar");
        assertEquals(4, tamanho("#tabelaElenco"), "Cancelar deve manter o jogador");

        selecionarLinha("#tabelaElenco", 3);
        responder(clicarEsperandoDialogo("Remover"), "Remover");
        assertEquals(3, tamanho("#tabelaElenco"));
        assertEquals("Jogador removido do elenco!", msg());

        selecionarLinha("#tabelaElenco", 0);
        clicar("+1 defesa");
        assertTrue(lbl("#lblDetalhe").contains("1 defesas"), lbl("#lblDetalhe"));
        selecionarLinha("#tabelaElenco", 1);
        assertTrue(fx(() -> botao("+1 defesa").isDisabled()), "+1 defesa só vale para goleiro");
    }

    @Test
    @Order(3)
    @DisplayName("3. Partidas: fila, autores dos gols e desfazer com confirmação")
    void partidas() throws Exception {
        nav("Partidas");
        assertTrue(fx(() -> botao("Registrar resultado").isDisabled()));
        assertTrue(fx(() -> botao("Desfazer último resultado").isDisabled()));

        clicar("Gerar confrontos");
        assertEquals("6 confronto(s) gerado(s)!", msg());
        clicar("Gerar confrontos");
        assertTrue(msg().contains("já foram gerados"), msg());
        assertEquals("Flamingos x Leões do Norte", placar());

        digitar("#txtGolsCasa", "1");
        digitar("#txtGolsVisitante", "0");
        adicionarAutor("Pedro (Flamingos)");
        adicionarAutor("Lucas Lima (Flamingos)");
        clicar("Registrar resultado");
        assertTrue(msg().contains("placar dele é 1"), msg());
        assertEquals(0, tamanho("#tabelaHistorico"), "nada deve ser registrado depois do erro");

        fx(() -> {
            ((ListView<?>) no("#listaAutores")).getSelectionModel().select(1);
            return null;
        });
        clicar("Remover");
        clicar("Registrar resultado");
        assertEquals("Partida registrada: Flamingos 1 x 0 Leões do Norte", msg());
        assertEquals("Flamingos x Tubarões", placar(), "a fila deve andar");

        registrar("2", "2", "Pedro (Flamingos)", "Pedro (Flamingos)", "Diego (Tubarões)", "Diego (Tubarões)");
        registrar("0", "3", "Gabriel (Falcões)", "Gabriel (Falcões)", "Gabriel (Falcões)");
        assertEquals(3, tamanho("#tabelaHistorico"));
        assertEquals("Pedro (2), Diego (2)", celula("#tabelaHistorico", 1, 3));
        assertEquals("Último: Flamingos 0 x 3 Falcões", lbl("#lblUltimo"));

        DialogPane dialogo = clicarEsperandoDialogo("Desfazer último resultado");
        assertEquals("Desfazer o resultado Flamingos 0 x 3 Falcões?", dialogo.getHeaderText());
        responder(dialogo, "Cancelar");
        assertEquals(3, tamanho("#tabelaHistorico"), "Cancelar não deve desfazer");

        responder(clicarEsperandoDialogo("Desfazer último resultado"), "Desfazer");
        assertEquals(2, tamanho("#tabelaHistorico"));
        assertEquals("Flamingos x Falcões", placar(), "a partida desfeita volta para a frente da fila");

        registrar("0", "3", "Gabriel (Falcões)", "Gabriel (Falcões)", "Gabriel (Falcões)");
        registrar("2", "0", "Bruno (Leões do Norte)", "Bruno (Leões do Norte)");
        assertEquals("Selecione o jogador", fx(() -> combo("#cbAutor").getButtonCell().getText()),
                "o ComboBox de autores deve voltar a mostrar o texto de ajuda");
    }

    @Test
    @Order(4)
    @DisplayName("4. Classificação: ordem, desempate e destaque do líder e do artilheiro")
    void classificacao() throws Exception {
        nav("Classificação");
        assertEquals(List.of("Flamingos", "Falcões", "Leões do Norte", "Tubarões"), itens("#tabelaClassificacao"));
        assertEquals("4", celula("#tabelaClassificacao", 0, 2));   // pontos do líder
        assertEquals("3", celula("#tabelaClassificacao", 1, 9));   // saldo do Falcões
        assertEquals("1", celula("#tabelaClassificacao", 2, 9));   // saldo do Leões
        assertTrue(linhaLider("#tabelaClassificacao", 0));
        assertFalse(linhaLider("#tabelaClassificacao", 1));
        assertEquals("Gabriel", celula("#tabelaArtilharia", 0, 1));
        assertEquals("3", celula("#tabelaArtilharia", 0, 3));
        assertTrue(linhaLider("#tabelaArtilharia", 0));
    }

    @Test
    @Order(5)
    @DisplayName("5. Início: totais e cartões de destaque")
    void inicio() throws Exception {
        nav("Início");
        assertEquals("Flamingos", lbl("#lblLider"));
        assertEquals("Gabriel", lbl("#lblArtilheiro"));
        assertEquals("Leões do Norte x Falcões", lbl("#lblProxima"));
        assertEquals("4", lbl("#lblPartidasRealizadas"));
        assertEquals("2", lbl("#lblPartidasPendentes"));
        assertEquals("10", lbl("#lblTotalJogadores"));
    }

    @Test
    @Order(6)
    @DisplayName("6. Times: excluir com confirmação e renomear")
    void excluirERenomear() throws Exception {
        nav("Times");
        selecionarLinha("#tabelaTimes", 0);
        DialogPane dialogo = clicarEsperandoDialogo("Excluir time");
        assertEquals("Excluir o time Flamingos?", dialogo.getHeaderText());
        responder(dialogo, "Excluir");
        assertTrue(msg().contains("já disputou partidas"), msg());
        assertEquals(4, tamanho("#tabelaTimes"));

        cadastrarTime("Novatos", "Mano", "55");
        selecionarLinha("#tabelaTimes", 4);
        responder(clicarEsperandoDialogo("Excluir time"), "Excluir");
        assertEquals("Time excluído!", msg());
        assertEquals(4, tamanho("#tabelaTimes"));

        selecionarLinha("#tabelaTimes", 2);
        limpar("#txtNome");
        digitar("#txtNome", "Tubarões FC");
        clicar("Salvar alterações");
        assertEquals("Time atualizado!", msg());
        assertEquals("Tubarões FC", celula("#tabelaTimes", 2, 0));

        nav("Partidas");
        clicar("Gerar confrontos");
        assertTrue(msg().contains("já foram gerados"), "renomear não pode duplicar confrontos");
    }

    // ================================================================ ações

    private static void cadastrarTime(String nome, String tecnico, String idade) throws Exception {
        nav("Times");
        clicar("Limpar");
        digitar("#txtNome", nome);
        digitar("#txtTecnico", tecnico);
        digitar("#txtIdadeTecnico", idade);
        clicar("Cadastrar");
    }

    private static void escolherTime(String nome) throws Exception {
        fx(() -> {
            ComboBox<Object> cb = combo("#cbTime");
            for (Object o : cb.getItems()) {
                if (o.toString().equals(nome)) {
                    cb.setValue(o);
                }
            }
            return null;
        });
    }

    private static void cadastrarJogador(String tipo, String nome, String idade, String camisa, String posicao)
            throws Exception {
        clicar("Limpar");
        fx(() -> {
            combo("#cbTipo").setValue(tipo);
            return null;
        });
        digitar("#txtNome", nome);
        digitar("#txtIdade", idade);
        digitar("#txtCamisa", camisa);
        if (posicao != null) {
            digitar("#txtPosicao", posicao);
        }
        clicar("Cadastrar");
    }

    private static void adicionarAutor(String rotulo) throws Exception {
        fx(() -> {
            ComboBox<Object> cb = combo("#cbAutor");
            for (Object o : cb.getItems()) {
                if (cb.getConverter().toString(o).equals(rotulo)) {
                    cb.setValue(o);
                    return null;
                }
            }
            throw new IllegalStateException("autor não está no ComboBox: " + rotulo);
        });
        clicar("+ Gol");
    }

    private static void registrar(String golsCasa, String golsVisitante, String... autores) throws Exception {
        limpar("#txtGolsCasa");
        limpar("#txtGolsVisitante");
        digitar("#txtGolsCasa", golsCasa);
        digitar("#txtGolsVisitante", golsVisitante);
        for (String autor : autores) {
            adicionarAutor(autor);
        }
        clicar("Registrar resultado");
        assertTrue(msg().startsWith("Partida registrada:"), msg());
    }

    // =========================================================== utilitários

    private static Parent raiz() {
        return stage.getScene().getRoot();
    }

    private static Node no(String seletor) {
        return raiz().lookup(seletor);
    }

    private static TextField campo(String seletor) {
        return (TextField) no(seletor);
    }

    @SuppressWarnings("unchecked")
    private static <T> ComboBox<T> combo(String seletor) {
        return (ComboBox<T>) no(seletor);
    }

    private static String texto(String seletor) throws Exception {
        return fx(() -> campo(seletor).getText());
    }

    private static String lbl(String seletor) throws Exception {
        return fx(() -> ((Label) no(seletor)).getText());
    }

    private static String msg() throws Exception {
        return lbl("#lblMensagem");
    }

    private static String placar() throws Exception {
        return lbl("#lblGolsCasa") + " x " + lbl("#lblGolsVisitante");
    }

    private static int tamanho(String tabela) throws Exception {
        return fx(() -> ((TableView<?>) no(tabela)).getItems().size());
    }

    private static List<String> itens(String tabela) throws Exception {
        return fx(() -> {
            List<String> lista = new ArrayList<>();
            for (Object o : ((TableView<?>) no(tabela)).getItems()) {
                lista.add(o.toString());
            }
            return lista;
        });
    }

    private static String celula(String tabela, int linha, int coluna) throws Exception {
        return fx(() -> String.valueOf(((TableView<?>) no(tabela)).getColumns().get(coluna).getCellData(linha)));
    }

    private static Button botao(String texto) {
        for (Node n : raiz().lookupAll(".button")) {
            if (n instanceof Button && texto.equals(((Button) n).getText())) {
                return (Button) n;
            }
        }
        throw new IllegalStateException("botão não encontrado: " + texto);
    }

    private static void nav(String menu) throws Exception {
        fx(() -> {
            for (Node n : raiz().lookupAll(".botao-menu")) {
                if (((ToggleButton) n).getText().equals(menu)) {
                    ((ToggleButton) n).fire();
                }
            }
            return null;
        });
    }

    private static void clicar(String texto) throws Exception {
        fx(() -> {
            Button b = botao(texto);
            if (b.isDisabled()) {
                throw new IllegalStateException("botão desativado: " + texto);
            }
            b.fire();
            return null;
        });
    }

    /**
     * Digita caractere por caractere no fim do campo. Cada caractere é uma alteração separada,
     * então o TextFormatter decide um por um, como numa digitação de verdade.
     */
    private static void digitar(String seletor, String texto) throws Exception {
        fx(() -> {
            TextField campo = campo(seletor);   // busca na hora, na tela que está aberta
            campo.requestFocus();
            for (char c : texto.toCharArray()) {
                campo.insertText(campo.getLength(), String.valueOf(c));
            }
            return null;
        });
    }

    private static void limpar(String seletor) throws Exception {
        fx(() -> {
            campo(seletor).clear();
            return null;
        });
    }

    private static void selecionarLinha(String tabela, int linha) throws Exception {
        fx(() -> {
            ((TableView<?>) no(tabela)).getSelectionModel().select(linha);
            return null;
        });
    }

    private static boolean linhaLider(String tabela, int linha) throws Exception {
        return fx(() -> {
            for (Node n : ((TableView<?>) no(tabela)).lookupAll(".table-row-cell")) {
                TableRow<?> row = (TableRow<?>) n;
                if (row.getIndex() == linha && !row.isEmpty()) {
                    return row.getPseudoClassStates().contains(PseudoClass.getPseudoClass("lider"));
                }
            }
            return false;
        });
    }

    /**
     * Clica num botão que abre um Alert. O showAndWait() trava a thread do JavaFX até alguém responder,
     * então o clique é agendado (runLater) e o teste espera a janela do diálogo aparecer.
     */
    private static DialogPane clicarEsperandoDialogo(String texto) throws Exception {
        Platform.runLater(() -> botao(texto).fire());
        for (int i = 0; i < 50; i++) {
            DialogPane dialogo = fx(() -> {
                for (Window w : Window.getWindows()) {
                    if (w.isShowing() && w.getScene() != null && w.getScene().getRoot() instanceof DialogPane) {
                        return (DialogPane) w.getScene().getRoot();
                    }
                }
                return null;
            });
            if (dialogo != null) {
                return dialogo;
            }
            Thread.sleep(100);
        }
        String estado = fx(() -> "botão desativado=" + botao(texto).isDisabled()
                + ", mensagem na tela='" + ((Label) no("#lblMensagem")).getText() + "'");
        throw new AssertionError("o diálogo de confirmação não abriu ao clicar em " + texto + " (" + estado + ")");
    }

    private static void responder(DialogPane dialogo, String textoBotao) throws Exception {
        assertNotNull(dialogo);
        Window janela = fx(() -> dialogo.getScene().getWindow());   // ao fechar, o JavaFX desliga a Scene
        fx(() -> {
            for (ButtonType tipo : dialogo.getButtonTypes()) {
                if (tipo.getText().equals(textoBotao)) {
                    ((Button) dialogo.lookupButton(tipo)).fire();
                }
            }
            return null;
        });
        // espera o diálogo fechar e o JavaFX terminar a ação que ele disparou
        for (int i = 0; i < 50 && fx(janela::isShowing); i++) {
            Thread.sleep(100);
        }
        Thread.sleep(300);
        fx(() -> null);
    }

    /** Executa o código na thread do JavaFX e espera o resultado. */
    private static <T> T fx(Callable<T> codigo) throws Exception {
        FutureTask<T> tarefa = new FutureTask<>(codigo);
        Platform.runLater(tarefa);
        return tarefa.get(10, TimeUnit.SECONDS);
    }
}
