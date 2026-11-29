package campeonato.model;

import java.util.Comparator;

/**
 * Critério de ordenação da tabela de classificação.
 * Implementa a interface Comparator: compare() devolve negativo se "a" vem antes de "b",
 * positivo se vem depois e zero se empatam.
 *
 * Critérios, em ordem:
 * 1. mais pontos
 * 2. maior saldo de gols
 * 3. mais gols pró
 * 4. ordem alfabética do nome (para a tabela nunca ficar com ordem "aleatória")
 *
 * @author Gabriel Gomes, Lyan Gabriel e Vitor Marcelo
 */
public class ClassificacaoComparator implements Comparator<Time> {

    @Override
    public int compare(Time a, Time b) {
        // b antes de a: ordem decrescente (quem tem mais fica em cima)
        int resultado = Integer.compare(b.getPontos(), a.getPontos());
        if (resultado != 0) {
            return resultado;
        }
        resultado = Integer.compare(b.getSaldoGols(), a.getSaldoGols());
        if (resultado != 0) {
            return resultado;
        }
        resultado = Integer.compare(b.getGolsPro(), a.getGolsPro());
        if (resultado != 0) {
            return resultado;
        }
        // a antes de b: ordem crescente (A, B, C...)
        return a.getNome().compareToIgnoreCase(b.getNome());
    }
}
