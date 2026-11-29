package campeonato.model;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * Guarda todos os dados do campeonato em memória e aplica as regras de negócio.
 * É a única fonte de dados: todas as telas usam a mesma instância.
 *
 * @author Gabriel Gomes, Lyan Gabriel e Vitor Marcelo
 */
public class Campeonato {

    // O array do projeto original comportava no máximo 10 times
    public static final int MAX_TIMES = 10;

    // List (observável, para a TableView): times cadastrados
    private final ObservableList<Time> times = FXCollections.observableArrayList();

    // Map: busca de time pelo nome (garante nomes únicos)
    private final Map<String, Time> timesPorNome = new HashMap<>();

    // Queue (fila): partidas pendentes, na ordem em que devem acontecer.
    // O tipo é Deque, uma Queue que também permite mexer no começo: no dia a dia ela é usada
    // como fila (offer/peek/poll); só ao desfazer um resultado a partida volta para a frente (offerFirst).
    private final Deque<Partida> partidasPendentes = new ArrayDeque<>();

    // List: histórico das partidas já realizadas
    private final List<Partida> historico = new ArrayList<>();

    // Pilha: resultados registrados. O último a entrar é o primeiro a sair (LIFO),
    // como o "desfazer" de um editor: push ao registrar, pop ao desfazer.
    private final Deque<Partida> pilhaResultados = new ArrayDeque<>();

    // Set: confrontos já gerados (evita gerar o mesmo jogo duas vezes)
    private final Set<String> confrontos = new HashSet<>();

    // ---------------------------------------------------------------- times

    public Time cadastrarTime(String nomeTime, String nomeTecnico, int idadeTecnico) {
        if (times.size() >= MAX_TIMES) {
            throw new IllegalStateException("Limite de " + MAX_TIMES + " times atingido!");
        }
        String nome = Time.validarNome(nomeTime);
        if (timesPorNome.containsKey(chave(nome))) {
            throw new IllegalArgumentException("Já existe um time com esse nome!");
        }
        Tecnico tecnico = new Tecnico(nomeTecnico, idadeTecnico, nome);
        Time time = new Time(nome, tecnico);
        times.add(time);
        timesPorNome.put(chave(nome), time);
        return time;
    }

    public void editarTime(Time time, String novoNome, String nomeTecnico, int idadeTecnico) {
        String nome = Time.validarNome(novoNome);
        Time existente = timesPorNome.get(chave(nome));
        if (existente != null && existente != time) {
            throw new IllegalArgumentException("Já existe um time com esse nome!");
        }
        String nomeTecnicoValido = Pessoa.validarNome(nomeTecnico);
        int idadeValida = Pessoa.validarIdade(idadeTecnico);

        timesPorNome.remove(chave(time.getNome()));
        time.setNome(nome);
        timesPorNome.put(chave(nome), time);
        time.getTecnico().setNome(nomeTecnicoValido);
        time.getTecnico().setIdade(idadeValida);
        reconstruirConfrontos();
    }

    /** Um time que já disputou partidas não pode ser excluído, para não bagunçar a classificação. */
    public void excluirTime(Time time) {
        for (Partida p : historico) {
            if (p.envolve(time)) {
                throw new IllegalStateException(
                        "Não é possível excluir um time que já disputou partidas.");
            }
        }
        times.remove(time);
        timesPorNome.remove(chave(time.getNome()));
        partidasPendentes.removeIf(p -> p.envolve(time));
        reconstruirConfrontos();
    }

    // -------------------------------------------------------------- partidas

    /** Gera os confrontos que ainda não existem (todos contra todos, turno único). Retorna quantos foram criados. */
    public int gerarConfrontos() {
        if (times.size() < 2) {
            throw new IllegalStateException("Cadastre pelo menos 2 times!");
        }
        int novos = 0;
        for (int i = 0; i < times.size(); i++) {
            for (int j = i + 1; j < times.size(); j++) {
                Time casa = times.get(i);
                Time visitante = times.get(j);
                // add() devolve false se o confronto já estava no Set
                if (confrontos.add(chaveConfronto(casa, visitante))) {
                    partidasPendentes.offer(new Partida(casa, visitante));
                    novos++;
                }
            }
        }
        return novos;
    }

    /** Próxima partida da fila, sem retirá-la (peek). Retorna null se a fila estiver vazia. */
    public Partida getProximaPartida() {
        return partidasPendentes.peek();
    }

    /**
     * Registra o resultado da PRÓXIMA partida da fila (FIFO): a primeira gerada é a primeira jogada.
     * Só mexe nas pontas da fila: peek() para olhar e poll() para retirar.
     */
    public Partida registrarResultado(int golsCasa, int golsVisitante) {
        return registrarResultado(golsCasa, golsVisitante, new ArrayList<>());
    }

    /**
     * Registra o resultado da próxima partida e os autores dos gols.
     * A lista de autores pode ter o mesmo jogador repetido (um item por gol) e pode ser menor
     * que o placar (gol contra ou autor não cadastrado), mas nunca maior.
     */
    public Partida registrarResultado(int golsCasa, int golsVisitante, List<Jogador> autores) {
        if (golsCasa < 0 || golsVisitante < 0) {
            throw new IllegalArgumentException("O placar não pode ter gols negativos!");
        }
        Partida proxima = partidasPendentes.peek();
        if (proxima == null) {
            throw new IllegalStateException("Não há partidas pendentes!");
        }

        // Conta os gols de cada autor (padrão "contar coisas" com getOrDefault)
        Map<Jogador, Integer> golsPorJogador = new LinkedHashMap<>();
        int autoresCasa = 0;
        int autoresVisitante = 0;
        for (Jogador autor : autores) {
            if (proxima.getTimeCasa().getElenco().contains(autor)) {
                autoresCasa++;
            } else if (proxima.getTimeVisitante().getElenco().contains(autor)) {
                autoresVisitante++;
            } else {
                throw new IllegalArgumentException(autor.getNome() + " não joga em nenhum dos times da partida!");
            }
            golsPorJogador.put(autor, golsPorJogador.getOrDefault(autor, 0) + 1);
        }
        validarAutores(proxima.getTimeCasa(), autoresCasa, golsCasa);
        validarAutores(proxima.getTimeVisitante(), autoresVisitante, golsVisitante);

        // Tudo validado: agora sim altera o estado
        proxima.finalizar(golsCasa, golsVisitante);
        partidasPendentes.poll();   // só sai da fila depois que o placar foi aceito
        historico.add(proxima);
        pilhaResultados.push(proxima);
        for (Map.Entry<Jogador, Integer> entrada : golsPorJogador.entrySet()) {
            // SOBRECARGA: um gol usa registrarGol(jogador); mais de um, registrarGol(jogador, quantidade)
            if (entrada.getValue() == 1) {
                proxima.registrarGol(entrada.getKey());
            } else {
                proxima.registrarGol(entrada.getKey(), entrada.getValue());
            }
        }
        return proxima;
    }

    /**
     * Desfaz o último resultado registrado (pop na pilha): a partida perde o placar, os times e
     * os jogadores voltam às estatísticas anteriores e ela volta a ser a PRÓXIMA da fila.
     */
    public Partida desfazerUltimoResultado() {
        if (pilhaResultados.isEmpty()) {
            throw new IllegalStateException("Não há resultado para desfazer!");
        }
        Partida ultima = pilhaResultados.pop();
        ultima.desfazer();
        historico.remove(ultima);
        partidasPendentes.offerFirst(ultima);
        return ultima;
    }

    /** Último resultado registrado, sem tirá-lo da pilha (peek). Null se não houver. */
    public Partida getUltimoResultado() {
        return pilhaResultados.peek();
    }

    private void validarAutores(Time time, int autores, int gols) {
        if (autores > gols) {
            throw new IllegalArgumentException("Foram informados " + autores + " gol(s) para o " + time.getNome()
                    + ", mas o placar dele é " + gols + "!");
        }
    }

    /** Cópia das partidas pendentes, na ordem de realização. */
    public List<Partida> getPartidasPendentes() {
        return new ArrayList<>(partidasPendentes);
    }

    /** Cópia do histórico de partidas realizadas. */
    public List<Partida> getHistorico() {
        return new ArrayList<>(historico);
    }

    // ---------------------------------------------------------- classificação

    // Comparator usado na tabela: pontos, saldo, gols pró e nome
    private static final Comparator<Time> CRITERIO_CLASSIFICACAO = new ClassificacaoComparator();

    // Mesma ideia escrita com os métodos prontos de Comparator (encadeando critérios):
    // mais gols primeiro e, em caso de empate, nome em ordem alfabética
    private static final Comparator<Artilheiro> CRITERIO_ARTILHARIA = Comparator
            .comparingInt(Artilheiro::getGols).reversed()
            .thenComparing(Artilheiro::getNome, String.CASE_INSENSITIVE_ORDER);

    /** Cópia dos times ordenada pelo ClassificacaoComparator. */
    public List<Time> getClassificacao() {
        List<Time> tabela = new ArrayList<>(times);
        tabela.sort(CRITERIO_CLASSIFICACAO);
        return tabela;
    }

    /**
     * Artilharia montada a partir do histórico: soma os gols de cada jogador em todas as partidas.
     * Ordem: mais gols primeiro; empate, ordem alfabética.
     */
    public List<Artilheiro> getArtilharia() {
        // Map: jogador -> total de gols no campeonato
        Map<Jogador, Integer> totalPorJogador = new HashMap<>();
        for (Partida partida : historico) {
            Map<Jogador, Integer> golsDaPartida = partida.getAutoresGols();
            for (Jogador jogador : golsDaPartida.keySet()) {
                int atual = totalPorJogador.getOrDefault(jogador, 0);
                totalPorJogador.put(jogador, atual + golsDaPartida.get(jogador));
            }
        }

        List<Artilheiro> artilharia = new ArrayList<>();
        for (Jogador jogador : totalPorJogador.keySet()) {
            artilharia.add(new Artilheiro(jogador, nomeDoTime(jogador), totalPorJogador.get(jogador)));
        }
        artilharia.sort(CRITERIO_ARTILHARIA);
        return artilharia;
    }

    // Procura em qual elenco o jogador está (ele pode ter sido removido depois de marcar)
    private String nomeDoTime(Jogador jogador) {
        for (Time time : times) {
            if (time.getElenco().contains(jogador)) {
                return time.getNome();
            }
        }
        return "(fora do elenco)";
    }

    // ----------------------------------------------------------------- totais

    public ObservableList<Time> getTimes() {
        return times;
    }

    public int getTotalJogadores() {
        int total = 0;
        for (Time t : times) {
            total += t.getElenco().size();
        }
        return total;
    }

    public int getTotalPartidasRealizadas() {
        return historico.size();
    }

    public int getTotalPartidasPendentes() {
        return partidasPendentes.size();
    }

    // ------------------------------------------------------------ auxiliares

    private String chave(String nome) {
        return nome.trim().toLowerCase();
    }

    // O confronto A x B é o mesmo que B x A, então a chave não depende da ordem
    private String chaveConfronto(Time a, Time b) {
        String nomeA = chave(a.getNome());
        String nomeB = chave(b.getNome());
        if (nomeA.compareTo(nomeB) <= 0) {
            return nomeA + "|" + nomeB;
        }
        return nomeB + "|" + nomeA;
    }

    // Refaz o Set depois que um time é renomeado ou excluído
    private void reconstruirConfrontos() {
        confrontos.clear();
        for (Partida p : partidasPendentes) {
            confrontos.add(chaveConfronto(p.getTimeCasa(), p.getTimeVisitante()));
        }
        for (Partida p : historico) {
            confrontos.add(chaveConfronto(p.getTimeCasa(), p.getTimeVisitante()));
        }
    }
}
