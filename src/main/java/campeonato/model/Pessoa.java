package campeonato.model;

/**
 * Classe abstrata que representa uma pessoa do campeonato (jogador ou técnico).
 *
 * @author Gabriel Gomes, Lyan Gabriel e Vitor Marcelo
 */
public abstract class Pessoa {

    public static final int IDADE_MINIMA = 14;
    public static final int IDADE_MAXIMA = 80;

    // ENCAPSULAMENTO
    private String nome;
    private int idade;

    // CONSTRUTOR
    public Pessoa(String nome, int idade) {
        this.nome = validarNome(nome);
        this.idade = validarIdade(idade);
    }

    public String getNome() {
        return nome;
    }

    public int getIdade() {
        return idade;
    }

    public void setNome(String nome) {
        this.nome = validarNome(nome);
    }

    public void setIdade(int idade) {
        this.idade = validarIdade(idade);
    }

    /** Regra de negócio: o nome não pode ficar vazio. Retorna o nome sem espaços nas pontas. */
    public static String validarNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome não pode ficar vazio!");
        }
        return nome.trim();
    }

    /** Regra de negócio: a idade deve estar entre IDADE_MINIMA e IDADE_MAXIMA. */
    public static int validarIdade(int idade) {
        if (idade < IDADE_MINIMA || idade > IDADE_MAXIMA) {
            throw new IllegalArgumentException(
                    "A idade deve estar entre " + IDADE_MINIMA + " e " + IDADE_MAXIMA + " anos!");
        }
        return idade;
    }

    // ABSTRAÇÃO
    // Retorna o texto de apresentação (antes era impresso no console, agora é exibido na tela).
    public abstract String apresentar();
}
