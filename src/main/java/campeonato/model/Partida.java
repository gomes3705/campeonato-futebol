package campeonato.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Confronto entre dois times. Nasce pendente e passa a "realizada" quando o resultado é registrado.
 *
 * @author Gabriel Gomes, Lyan Gabriel e Vitor Marcelo
 */
public class Partida {

    private final Time timeCasa;
    private final Time timeVisitante;
    private int golsCasa;
    private int golsVisitante;
    private boolean realizada;

    // Map: autor do gol -> quantos gols fez NESTA partida.
    // LinkedHashMap mantém a ordem de chegada (quem marcou primeiro aparece primeiro).
    private final Map<Jogador, Integer> autoresGols = new LinkedHashMap<>();

    // CONSTRUTOR
    public Partida(Time timeCasa, Time timeVisitante) {
        if (timeCasa == timeVisitante) {
            throw new IllegalArgumentException("Um time não pode jogar contra ele mesmo!");
        }
        this.timeCasa = timeCasa;
        this.timeVisitante = timeVisitante;
        this.realizada = false;
    }

    // SOBRECARGA
    public void registrarGol(Jogador jogador) {
        registrarGol(jogador, 1);
    }

    // SOBRECARGA
    public void registrarGol(Jogador jogador, int quantidadeDeGols) {
        if (!realizada) {
            throw new IllegalStateException("Registre o placar antes dos autores dos gols!");
        }
        if (!timeCasa.getElenco().contains(jogador) && !timeVisitante.getElenco().contains(jogador)) {
            throw new IllegalArgumentException(jogador.getNome() + " não joga em nenhum dos times da partida!");
        }
        if (quantidadeDeGols <= 0) {
            throw new IllegalArgumentException("A quantidade de gols deve ser maior que zero!");
        }
        // getOrDefault: se o jogador ainda não marcou nesta partida, começa do 0
        autoresGols.put(jogador, autoresGols.getOrDefault(jogador, 0) + quantidadeDeGols);
        for (int i = 0; i < quantidadeDeGols; i++) {
            jogador.marcarGol();
        }
    }

    /** Cópia do mapa autor -> gols desta partida. */
    public Map<Jogador, Integer> getAutoresGols() {
        return new LinkedHashMap<>(autoresGols);
    }

    /** Texto com os autores, ex.: "Pedro (2), Lucas". Percorre o Map pelas chaves (keySet). */
    public String getAutoresTexto() {
        List<String> partes = new ArrayList<>();
        for (Jogador jogador : autoresGols.keySet()) {
            int gols = autoresGols.get(jogador);
            partes.add(gols > 1 ? jogador.getNome() + " (" + gols + ")" : jogador.getNome());
        }
        return partes.isEmpty() ? "-" : String.join(", ", partes);
    }

    /** Registra o placar e atualiza as estatísticas dos dois times. Só pode ser feito uma vez. */
    public void finalizar(int golsCasa, int golsVisitante) {
        if (realizada) {
            throw new IllegalStateException("O resultado desta partida já foi registrado!");
        }
        if (golsCasa < 0 || golsVisitante < 0) {
            throw new IllegalArgumentException("O placar não pode ter gols negativos!");
        }
        this.golsCasa = golsCasa;
        this.golsVisitante = golsVisitante;
        this.realizada = true;
        timeCasa.atualizarEstatisticas(golsCasa, golsVisitante);
        timeVisitante.atualizarEstatisticas(golsVisitante, golsCasa);
    }

    /** Volta a partida para "pendente", desfazendo placar, estatísticas dos times e gols dos autores. */
    void desfazer() {
        if (!realizada) {
            throw new IllegalStateException("Esta partida ainda não foi realizada!");
        }
        for (Map.Entry<Jogador, Integer> entrada : autoresGols.entrySet()) {
            entrada.getKey().removerGols(entrada.getValue());
        }
        autoresGols.clear();
        timeCasa.desfazerEstatisticas(golsCasa, golsVisitante);
        timeVisitante.desfazerEstatisticas(golsVisitante, golsCasa);
        golsCasa = 0;
        golsVisitante = 0;
        realizada = false;
    }

    public boolean envolve(Time time) {
        return timeCasa == time || timeVisitante == time;
    }

    public Time getTimeCasa() {
        return timeCasa;
    }

    public Time getTimeVisitante() {
        return timeVisitante;
    }

    public boolean isRealizada() {
        return realizada;
    }

    public String getPlacar() {
        return realizada ? golsCasa + " x " + golsVisitante : "-";
    }

    @Override
    public String toString() {
        if (realizada) {
            return timeCasa.getNome() + " " + golsCasa + " x " + golsVisitante + " " + timeVisitante.getNome();
        }
        return timeCasa.getNome() + " x " + timeVisitante.getNome();
    }
}
