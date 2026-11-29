package campeonato.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Testes das regras de negócio (Model). Não abrem nenhuma janela.
 *
 * Cenário base: times A, B e C, com os confrontos gerados na ordem A x B, A x C, B x C.
 *
 * @author Gabriel Gomes, Lyan Gabriel e Vitor Marcelo
 */
class CampeonatoTest {

    private Campeonato campeonato;
    private Time a;
    private Time b;
    private Time c;
    private Jogador pedro;
    private Jogador lucas;
    private Jogador bruno;
    private Jogador caio;

    @BeforeEach
    void criarCenario() {
        campeonato = new Campeonato();
        a = campeonato.cadastrarTime("A", "Técnico A", 40);
        b = campeonato.cadastrarTime("B", "Técnico B", 40);
        c = campeonato.cadastrarTime("C", "Técnico C", 40);
        pedro = new Jogador("Pedro", 20, "Atacante", 9);
        lucas = new Jogador("Lucas", 22, "Meia", 10);
        bruno = new Jogador("Bruno", 25, "Atacante", 7);
        caio = new Jogador("Caio", 25, "Atacante", 11);
        a.adicionarJogador(pedro);
        a.adicionarJogador(lucas);
        b.adicionarJogador(bruno);
        c.adicionarJogador(caio);
        campeonato.gerarConfrontos();
    }

    private String nomes(List<?> lista) {
        List<String> nomes = new ArrayList<>();
        for (Object o : lista) {
            nomes.add(o.toString());
        }
        return String.join(" | ", nomes);
    }

    // ------------------------------------------------------------ times

    @Test
    @DisplayName("Times: nome repetido (ignorando maiúsculas) e vazio são recusados")
    void nomesDeTime() {
        assertThrows(IllegalArgumentException.class, () -> campeonato.cadastrarTime("a", "T", 40));
        assertThrows(IllegalArgumentException.class, () -> campeonato.cadastrarTime("  ", "T", 40));
    }

    @Test
    @DisplayName("Times: limite de 10 times")
    void limiteDeTimes() {
        for (int i = 4; i <= Campeonato.MAX_TIMES; i++) {
            campeonato.cadastrarTime("Time " + i, "T", 40);
        }
        assertThrows(IllegalStateException.class, () -> campeonato.cadastrarTime("Sobrando", "T", 40));
    }

    @Test
    @DisplayName("Times: quem já jogou não pode ser excluído")
    void excluirTimeQueJogou() {
        campeonato.registrarResultado(1, 0);
        assertThrows(IllegalStateException.class, () -> campeonato.excluirTime(a));
    }

    // ------------------------------------------------------- limites

    @Test
    @DisplayName("Limites: idade de 14 a 80 e camisa de 1 a 99")
    void limitesDeIdadeECamisa() {
        assertThrows(IllegalArgumentException.class, () -> new Jogador("X", 13, "Meia", 5));
        assertThrows(IllegalArgumentException.class, () -> new Jogador("X", 81, "Meia", 5));
        assertThrows(IllegalArgumentException.class, () -> new Jogador("X", 20, "Meia", 0));
        assertThrows(IllegalArgumentException.class, () -> new Jogador("X", 20, "Meia", 100));
        assertThrows(IllegalArgumentException.class, () -> campeonato.cadastrarTime("D", "Técnico", 90));
        new Jogador("X", 14, "Meia", 1);    // limites exatos são aceitos
        new Jogador("X", 80, "Meia", 99);
    }

    @Test
    @DisplayName("Elenco: camisa repetida no mesmo time é recusada")
    void camisaRepetida() {
        assertThrows(IllegalArgumentException.class, () -> a.adicionarJogador(new Jogador("Zé", 20, "Meia", 9)));
    }

    // --------------------------------------------------- fila (Queue)

    @Test
    @DisplayName("Fila: resultados são registrados na ordem em que os jogos foram gerados (FIFO)")
    void filaFifo() {
        assertEquals("A x B", campeonato.getProximaPartida().toString());
        Partida jogada = campeonato.registrarResultado(2, 1);
        assertEquals("A 2 x 1 B", jogada.toString());
        assertEquals("A x C", campeonato.getProximaPartida().toString());
        campeonato.registrarResultado(0, 0);
        campeonato.registrarResultado(1, 3);
        assertNull(campeonato.getProximaPartida());
        assertThrows(IllegalStateException.class, () -> campeonato.registrarResultado(1, 1));
    }

    @Test
    @DisplayName("Fila: placar negativo não tira a partida da fila")
    void placarNegativo() {
        assertThrows(IllegalArgumentException.class, () -> campeonato.registrarResultado(-1, 0));
        assertEquals(3, campeonato.getTotalPartidasPendentes());
    }

    @Test
    @DisplayName("Confrontos: gerar de novo não duplica")
    void gerarDeNovo() {
        assertEquals(0, campeonato.gerarConfrontos());
    }

    // ------------------------------------------ autores e artilharia (Map)

    @Test
    @DisplayName("Autores: contados por jogador e somados ao jogador")
    void autoresDosGols() {
        Partida p = campeonato.registrarResultado(2, 1, List.of(pedro, bruno, pedro));
        assertEquals("Pedro (2), Bruno", p.getAutoresTexto());
        assertEquals(2, pedro.getGolsMarcados());
        assertEquals(1, bruno.getGolsMarcados());
    }

    @Test
    @DisplayName("Autores: mais autores que gols é recusado e nada muda")
    void autoresDemais() {
        assertThrows(IllegalArgumentException.class,
                () -> campeonato.registrarResultado(1, 1, List.of(pedro, pedro)));
        assertEquals(3, campeonato.getTotalPartidasPendentes());
        assertEquals(0, pedro.getGolsMarcados());
    }

    @Test
    @DisplayName("Autores: jogador de outro time é recusado")
    void autorDeOutroTime() {
        assertThrows(IllegalArgumentException.class, () -> campeonato.registrarResultado(1, 0, List.of(caio)));
    }

    @Test
    @DisplayName("Artilharia: mais gols primeiro; empate em ordem alfabética")
    void artilharia() {
        campeonato.registrarResultado(2, 1, List.of(pedro, bruno, pedro));   // A x B
        campeonato.registrarResultado(1, 1, List.of(lucas));                 // A x C
        campeonato.registrarResultado(1, 3, List.of(bruno, caio, caio, caio)); // B x C
        List<String> linhas = new ArrayList<>();
        for (Artilheiro art : campeonato.getArtilharia()) {
            linhas.add(art.getNome() + "/" + art.getTime() + "=" + art.getGols());
        }
        assertEquals(List.of("Caio/C=3", "Bruno/B=2", "Pedro/A=2", "Lucas/A=1"), linhas);
    }

    @Test
    @DisplayName("Artilharia: jogador removido do elenco continua contando")
    void artilheiroRemovido() {
        campeonato.registrarResultado(0, 1, List.of(bruno));
        b.removerJogador(bruno);
        assertEquals("(fora do elenco)", campeonato.getArtilharia().get(0).getTime());
    }

    // ----------------------------------------- classificação (Comparator)

    @Test
    @DisplayName("Classificação: pontos, depois saldo, depois gols pró")
    void classificacao() {
        campeonato.registrarResultado(2, 1);   // A 2 x 1 B
        campeonato.registrarResultado(1, 1);   // A 1 x 1 C
        campeonato.registrarResultado(1, 3);   // B 1 x 3 C
        // A e C: 4 pontos e saldo 0; C fez mais gols (4 x 3)
        assertEquals("C | A | B", nomes(campeonato.getClassificacao()));
    }

    @Test
    @DisplayName("Classificação: tudo empatado fica em ordem alfabética")
    void classificacaoAlfabetica() {
        Campeonato outro = new Campeonato();
        outro.cadastrarTime("zeta", "T", 40);
        outro.cadastrarTime("Alfa", "T", 40);
        outro.cadastrarTime("beta", "T", 40);
        assertEquals("Alfa | beta | zeta", nomes(outro.getClassificacao()));
    }

    // ------------------------------------------------------- pilha (desfazer)

    @Test
    @DisplayName("Pilha: desfazer reverte tudo e a partida volta para a frente da fila")
    void desfazer() {
        campeonato.registrarResultado(2, 1, List.of(pedro, bruno, pedro));
        campeonato.registrarResultado(1, 3, List.of(lucas, caio, caio, caio));

        Partida desfeita = campeonato.desfazerUltimoResultado();
        assertEquals("A x C", desfeita.toString());
        assertFalse(desfeita.isRealizada());
        assertSame(desfeita, campeonato.getProximaPartida());
        assertEquals(0, c.getPontos());
        assertEquals(0, caio.getGolsMarcados());
        assertEquals(3, a.getPontos());          // o primeiro resultado continua valendo
        assertEquals(2, pedro.getGolsMarcados());
    }

    @Test
    @DisplayName("Pilha: desfaz do último para o primeiro (LIFO) e dá erro quando vazia")
    void desfazerLifo() {
        campeonato.registrarResultado(2, 1);
        campeonato.registrarResultado(0, 0);
        campeonato.desfazerUltimoResultado();
        campeonato.desfazerUltimoResultado();
        assertEquals("A x B | A x C | B x C", nomes(campeonato.getPartidasPendentes()));
        assertEquals(0, a.getJogos());
        assertThrows(IllegalStateException.class, () -> campeonato.desfazerUltimoResultado());
    }

    // ------------------------------------------- Confronto (equals/hashCode)

    @Test
    @DisplayName("Confronto: A x B é igual a B x A, com o mesmo hashCode")
    void confrontoEqualsHashCode() {
        Confronto ab = new Confronto(a, b);
        Confronto ba = new Confronto(b, a);
        assertEquals(ab, ba);
        assertEquals(ab.hashCode(), ba.hashCode());
        assertNotEquals(ab, new Confronto(a, c));
        Set<Confronto> conjunto = new HashSet<>(List.of(ab));
        assertTrue(conjunto.contains(ba));
    }

    @Test
    @DisplayName("Confronto: renomear um time não duplica os jogos")
    void renomearNaoDuplica() {
        campeonato.editarTime(c, "Corinthians", "Técnico C", 40);
        assertEquals(0, campeonato.gerarConfrontos());
    }

    @Test
    @DisplayName("Confronto: excluir e cadastrar de novo gera os jogos outra vez")
    void excluirERecadastrar() {
        campeonato.excluirTime(c);
        assertEquals(1, campeonato.getTotalPartidasPendentes());
        campeonato.cadastrarTime("C", "Técnico C", 40);
        assertEquals(2, campeonato.gerarConfrontos());
    }
}
