# ⚽ Campeonato de Futebol (JavaFX)

Aplicação desktop em **JavaFX** para gerenciar um campeonato de futebol: times, jogadores, partidas e classificação.

Evolução do projeto em console da disciplina de Projeto de Programação. Agora usa o padrão **MVC**, telas em **FXML**, estilo em **CSS** externo e dados em **coleções Java**, tudo guardado em memória (nada é salvo em arquivo ou banco).

## Funcionalidades

- **Início**: menu de navegação, totais de times, jogadores, partidas realizadas e pendentes, e cartões de destaque com o **líder**, o **artilheiro** e a **próxima partida**.
- **Times**: cadastrar, editar, excluir e listar. Um time que já disputou partidas não pode ser excluído. Limite de 10 times e nomes únicos. Pede confirmação antes de excluir.
- **Jogadores**: cadastrar jogadores e goleiros em um time, editar, remover e consultar o elenco (limite de 30). Não permite camisa repetida no mesmo time. Idade de 14 a 80 anos e camisa de 1 a 99. Goleiros registram defesas (`+1 defesa`); os gols de cada jogador vêm das partidas.
- **Partidas**: gerar os confrontos (todos contra todos, turno único) sem repetir os já existentes, listar as pendentes na ordem de realização e registrar os resultados **na ordem da fila** (a primeira gerada é a primeira jogada), informando também os **autores dos gols** (opcional; não pode passar do placar de cada time), além de consultar o histórico com os autores e **desfazer o último resultado** (a partida volta a ser a próxima da fila). Uma partida só aceita resultado uma vez.
- **Classificação**: tabela com pontos, jogos, vitórias, empates, derrotas, gols pró, gols contra e saldo de gols, e a **artilharia** (jogadores com mais gols nas partidas).

### Regras de pontuação (mantidas do projeto original)

| Resultado | Pontos |
| --------- | -----: |
| Vitória   |      3 |
| Empate    |      1 |
| Derrota   |      0 |

Critério de classificação (`ClassificacaoComparator`): pontos → saldo de gols → gols pró → nome (ordem alfabética).

Artilharia: mais gols e, em caso de empate, nome.

## Estrutura MVC

```
src/main/java/
├── module-info.java
└── campeonato/
    ├── MainApp.java                 → Application: cria Stage, Scene, carrega o FXML e o CSS
    ├── model/                       → MODEL (não conhece View nem Controller)
    │   ├── Pessoa.java              (abstrata) nome e idade
    │   ├── Jogador.java             extends Pessoa
    │   ├── Goleiro.java             extends Jogador
    │   ├── Tecnico.java             extends Pessoa
    │   ├── Time.java                elenco e estatísticas
    │   ├── Partida.java             confronto entre dois times e autores dos gols
    │   ├── Artilheiro.java          linha da tabela de artilharia
    │   ├── Confronto.java           par de times com equals()/hashCode() (usado no Set)
    │   ├── ClassificacaoComparator.java  implements Comparator<Time> (critério da tabela)
    │   └── Campeonato.java          coleções e regras do campeonato
    └── controller/                  → CONTROLLER (eventos, Model e atualização da tela)
        ├── PrincipalController.java     menu e navegação entre telas
        ├── InicioController.java
        ├── TimesController.java
        ├── JogadoresController.java
        ├── PartidasController.java
        ├── ClassificacaoController.java
        └── Mensagem.java                exibe mensagens de erro/sucesso
src/main/resources/campeonato/
├── view/                            → VIEW (apenas estrutura, sem regra de negócio)
│   ├── principal.fxml  inicio.fxml  times.fxml
│   └── jogadores.fxml  partidas.fxml  classificacao.fxml
└── css/style.css                    → CSS (visual separado da estrutura e da lógica)
src/test/java/campeonato/            → TESTES (JUnit 5)
├── model/CampeonatoTest.java        regras de negócio, sem abrir janela
└── InterfaceTest.java               abre o aplicativo e usa as telas como um usuário
```

## Conteúdos utilizados

**JavaFX / MVC / FXML / CSS**

- `Application`, `Stage`, `Scene`, `Parent` e `FXMLLoader` (em `MainApp` e na navegação do `PrincipalController`).
- Arquivos FXML com `fx:controller`, `fx:id` e `onAction`; campos e métodos ligados por `@FXML`; método `initialize()`.
- `ObservableList` e `FXCollections` ligados à `TableView`/`TableColumn` e ao `ComboBox`.
- JavaFX Properties em `Time` (pontos, vitórias, gols...) e **Property Binding** (totais, botões habilitados conforme a seleção, contador do elenco).
- `Alert` de confirmação (com botões personalizados e `showAndWait()`) antes de excluir time, remover jogador e desfazer resultado. O diálogo abre em outra `Scene`, então recebe o mesmo CSS via `getDialogPane().getStylesheets()`.
- `TextFormatter` nos campos numéricos (idade, camisa e gols): só aceitam dígitos.
- Layouts `BorderPane`, `VBox`, `HBox`, `StackPane`; componentes `Button`, `ToggleButton`, `Label`, `TextField`, `ComboBox`, `TableView`.
- CSS externo vinculado com `scene.getStylesheets().add(...)`: seletores `.root`, por classe e por ID, pseudo-classes `:hover`, `:focused`, `:pressed`, `:selected` e `:disabled`, propriedades `-fx-*`, cores, gradientes, sombras (`-fx-effect`), fontes, bordas e cantos arredondados.
- **Pseudo-classe própria** `:lider` (`PseudoClass.getPseudoClass("lider")`), ligada por um `setRowFactory` com `TableRow` personalizado: destaca o 1º colocado e o artilheiro.

**Coleções Java** (todas dentro de `Campeonato`, a única fonte de dados compartilhada pelas telas)

| Coleção | Uso |
| ------- | --- |
| `ObservableList<Time>` (`FXCollections`) | times cadastrados, ligados às tabelas |
| `ObservableList<Jogador>` | elenco de cada time (antes era um array de 30 posições) |
| `Deque<Partida>` / `ArrayDeque` usada como **fila** | partidas pendentes (FIFO): `offer()` ao gerar, `peek()` para mostrar a próxima e `poll()` ao registrar; `offerFirst()` só ao desfazer |
| `Deque<Partida>` / `ArrayDeque` usada como **pilha** | resultados registrados (LIFO): `push()` ao registrar, `pop()` ao desfazer, `peek()` para mostrar o último |
| `List<Partida>` / `ArrayList` | histórico de partidas realizadas |
| `Set<Confronto>` / `HashSet` | confrontos já gerados (evita partidas duplicadas); `Confronto` sobrescreve `equals()` e `hashCode()` para que "A x B" e "B x A" sejam o mesmo elemento |
| `Map<String, Time>` / `HashMap` | busca do time pelo nome (evita nomes repetidos) |
| `Map<Jogador, Integer>` / `LinkedHashMap` | autores dos gols de cada partida, na ordem em que marcaram (`getOrDefault` para contar) |
| `Map<Jogador, Integer>` / `HashMap` | artilharia: soma os gols de cada jogador em todas as partidas, percorrendo `keySet()` |
| `Comparator` | `ClassificacaoComparator` (classe que implementa a interface) ordena a tabela; a artilharia usa `Comparator.comparingInt(...).reversed().thenComparing(...)` |

**POO (mantida do projeto original)**: abstração (`Pessoa`), herança em dois níveis (`Goleiro` → `Jogador` → `Pessoa`), encapsulamento, polimorfismo (`apresentar()` e `getTipo()` sobrescritos), implementação de interface (`ClassificacaoComparator implements Comparator<Time>`) e sobrecarga (`Partida.registrarGol(jogador)` e `registrarGol(jogador, quantidade)`, usadas ao registrar os autores dos gols).

## Como executar

Requisitos: **JDK 17 ou superior** e **IntelliJ IDEA** (o Maven já vem embutido). O JavaFX é baixado pelo Maven.

1. No IntelliJ: **File → Open** e selecione a pasta do projeto (ou o arquivo `pom.xml`). Aguarde o Maven carregar as dependências.
2. Confira em **File → Project Structure → Project** se o SDK é o JDK 17 ou superior.
3. Abra `src/main/java/campeonato/MainApp.java` e clique no botão ▶ ao lado do método `main`.

Alternativa pelo terminal (com Maven instalado):

```bash
mvn clean javafx:run
```

## Como rodar os testes

Os testes usam **JUnit 5**, que o Maven baixa sozinho (só é usado nos testes, não entra no aplicativo). São 26 testes em duas classes:

| Classe | O que testa | Abre janela? |
| ------ | ----------- | :----------: |
| `CampeonatoTest` (20 testes) | Regras do Model: nomes e limites (idade 14–80, camisa 1–99, 10 times), fila de partidas (FIFO), autores dos gols e artilharia (`Map`), classificação e desempate (`Comparator`), desfazer resultado (pilha LIFO) e `Confronto` (`equals`/`hashCode`). | Não |
| `InterfaceTest` (6 passos em ordem) | Abre o aplicativo e o usa como um usuário: navega pelo menu, digita nos campos (inclusive letras nos campos numéricos), clica nos botões e responde aos diálogos de confirmação (Cancelar e confirmar). Confere as mensagens, as tabelas, o destaque do líder e os cartões do Início. | Sim, por uns 5 segundos |

**No IntelliJ**

- Todos os testes: clique com o botão direito na pasta `src/test/java` → **Run 'All Tests'**.
- Uma classe ou um teste só: abra o arquivo e clique no ▶ verde ao lado do nome da classe ou do método.
- O resultado aparece na aba **Run**, com cada teste em verde (passou) ou vermelho (falhou).

**Pelo terminal** (com Maven instalado)

```bash
mvn test                          # todos os testes
mvn test -Dtest=CampeonatoTest    # só as regras de negócio (rápido, sem janela)
mvn test -Dtest=InterfaceTest     # só o teste da interface
```

No fim aparece `Tests run: 26, Failures: 0, Errors: 0` e `BUILD SUCCESS`. Se algo falhar, o detalhe fica em `target/surefire-reports/`.

> Durante o `InterfaceTest` não clique na janela do aplicativo nem nos diálogos que aparecem: o teste está controlando a tela e responde a eles sozinho.

## Autores

Gabriel Gomes, Lyan Gabriel e Vitor Marcelo

Projeto desenvolvido para a disciplina de Projeto de Programação.
