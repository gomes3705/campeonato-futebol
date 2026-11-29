package campeonato.model;

/**
 * Par de times que se enfrentam, sem importar quem é mandante: "A x B" é o mesmo confronto que "B x A".
 * Sobrescreve equals() e hashCode() para poder ser guardado num Set (HashSet) sem repetir.
 *
 * Regra do Java: se dois objetos são iguais pelo equals(), o hashCode() deles TEM que ser igual.
 * O HashSet usa primeiro o hashCode() para achar a "gaveta" e depois o equals() para comparar.
 *
 * @author Gabriel Gomes, Lyan Gabriel e Vitor Marcelo
 */
public final class Confronto {

    private final Time timeA;
    private final Time timeB;

    public Confronto(Time timeA, Time timeB) {
        this.timeA = timeA;
        this.timeB = timeB;
    }

    public boolean envolve(Time time) {
        return timeA == time || timeB == time;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Confronto)) {
            return false;
        }
        Confronto outro = (Confronto) obj;
        // Mesmo par em qualquer ordem. Os times são comparados pela referência (==):
        // cada time cadastrado é um objeto único, mesmo que mude de nome.
        return (timeA == outro.timeA && timeB == outro.timeB)
                || (timeA == outro.timeB && timeB == outro.timeA);
    }

    @Override
    public int hashCode() {
        // A soma não depende da ordem: A x B e B x A dão o mesmo hashCode, como o equals exige
        return timeA.hashCode() + timeB.hashCode();
    }

    @Override
    public String toString() {
        return timeA.getNome() + " x " + timeB.getNome();
    }
}
