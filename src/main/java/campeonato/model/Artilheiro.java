package campeonato.model;

/**
 * Linha da tabela de artilharia: um jogador, o time dele e quantos gols marcou nas partidas.
 * Os getters são usados pela TableView (PropertyValueFactory).
 *
 * @author Gabriel Gomes, Lyan Gabriel e Vitor Marcelo
 */
public class Artilheiro {

    private final Jogador jogador;
    private final String time;
    private final int gols;

    public Artilheiro(Jogador jogador, String time, int gols) {
        this.jogador = jogador;
        this.time = time;
        this.gols = gols;
    }

    public Jogador getJogador() {
        return jogador;
    }

    public String getNome() {
        return jogador.getNome();
    }

    public String getTime() {
        return time;
    }

    public int getGols() {
        return gols;
    }
}
