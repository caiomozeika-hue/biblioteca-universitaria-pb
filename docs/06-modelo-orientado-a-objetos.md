# Modelo orientado a objetos · TP2

**Aluno:** Caio Mozeika · **Disciplina:** 26E4_5 Projeto de Bloco · **Entrega:** TP2 · **Data:** 03/12/2026

## 1. O que mudou desde o TP1

| Feedback do TP1 | O que foi feito no TP2 |
|---|---|
| Evitar herança no diagrama de casos de uso | A generalização entre atores saiu do diagrama de casos de uso (`docs/uml/diagrama-casos-de-uso`). Os tipos de membro e o Bibliotecário viraram herança no diagrama de classes, que é onde esse conceito pertence. |
| Não colar código-fonte no PDF | Este documento traz só diagramas, tabelas e o caminho de cada arquivo. O código está apenas no repositório. |
| Organizar em estrutura padrão, sem concentrar tudo no `Main.java` | O código foi dividido em 6 pacotes (`dominio`, `regras`, `servico`, `excecao`, `ui`, `util`), 30 classes. O `Main.java` só monta os objetos e chama o menu. |

## 2. Como as classes saíram dos casos de uso

As cinco entidades da especificação (Livro, Exemplar, Membro, Empréstimo, Reserva) viraram classes do pacote `dominio`, com os atributos citados no TP1. As outras classes nasceram de algum requisito ou fluxo do TP1 que não cabia nelas:

| Origem no TP1 | Classe criada | Por quê |
|---|---|---|
| Membro "tipo: aluno, professor ou funcionário" e suposição S9 (Bibliotecário também é membro) | `Aluno`, `Professor`, `Funcionario`, `Bibliotecario` | Cada tipo tem um dado próprio (curso, departamento, setor) e o Bibliotecário tem comportamento próprio (pode administrar). |
| RF-21, RF-22, RF-24 (multa registrada e quitada) | `Multa` | Multa tem valor, dias de atraso e data de quitação: é um objeto, não só um número no membro. |
| S8 (estados de conservação) e RN-07 (retido por reserva) | `EstadoConservacao`, `SituacaoExemplar` | Separam o estado físico (bom, danificado) da situação de circulação (disponível, emprestado, retido). |
| Caso de uso incluído "Verificar regras de empréstimo" | `RegraEmprestimo` e 3 implementações | Cada regra (RN-03, RN-05, RN-06/07) é um objeto. A Biblioteca percorre a lista sem saber qual é qual. |
| Fluxos alternativos (recusas, não encontrado, duplicado) | `BibliotecaException` e 4 subclasses | Cada tipo de recusa é uma exceção com mensagem e, quando é regra, o código da regra (RNF-07). |
| UC-01 a UC-09 | `Biblioteca`, `Acervo`, `CadastroMembros` | A Biblioteca tem um método público por caso de uso; Acervo e CadastroMembros guardam as coleções indexadas por chave única. |
| UC-03 (devolução devolve multa e notificação) | `ResultadoDevolucao` (record) | Agrupa as três saídas da devolução num retorno só. |
| RNF-17 (parâmetros num único ponto) | `ParametrosEmprestimo` | Prazo de 14 dias, limite de 3 e multa de R$ 2,00 por dia. |

## 3. Herança e polimorfismo

- **`Membro` é abstrata.** Não existe membro "genérico": todo objeto é Aluno, Professor, Funcionário ou Bibliotecário. `getTipo()` e `descreverVinculo()` são abstratos e cada subclasse responde do seu jeito; a listagem de membros chama o mesmo método para todos.
- **`Bibliotecario extends Funcionario`.** O Bibliotecário é um funcionário da biblioteca: herda tudo de Membro (pode pegar livro emprestado) e sobrescreve `podeAdministrar()` para `true`. A `Biblioteca` checa a permissão das operações administrativas perguntando ao próprio objeto (`operador.podeAdministrar()`), sem `if` sobre o tipo.
- **`getPrazoEmprestimoDias()` e `getLimiteEmprestimos()`** ficam em `Membro` com o valor padrão. Hoje todos os tipos usam o mesmo valor (suposição S10 do TP1); se o professor confirmar regra diferente por tipo, basta uma subclasse sobrescrever, sem mudar o modelo.
- **`RegraEmprestimo` (interface).** `RegraLimiteEmprestimos`, `RegraMultaPendente` e `RegraExemplarDisponivel` implementam `verificar(membro, exemplar)`. A Biblioteca guarda uma `List<RegraEmprestimo>` e chama `verificar` em cada uma: é o polimorfismo que realiza o `<<include>>` "Verificar regras de empréstimo".
- **Exceções em hierarquia.** `BibliotecaException` é verificada (checked) e abstrata; o menu trata primeiro as específicas (`RegraNegocioException`, `OperacaoNaoPermitidaException`) e depois a genérica.

## 4. Encapsulamento e visibilidade

- Todos os atributos são `private`; os que não mudam depois de criados são `final`.
- Coleções internas saem só como lista somente leitura (`Collections.unmodifiableList`), então ninguém de fora altera a fila ou os empréstimos sem passar pelas regras.
- **Composição Livro/Exemplar no código:** o construtor de `Exemplar` tem visibilidade de pacote e só `Livro.adicionarExemplar()` o chama. Um exemplar não existe sem o livro.
- `Membro.adicionarEmprestimo`, `removerEmprestimo` e `adicionarMulta` são de pacote (`~` no diagrama): só `Emprestimo` mexe nessas listas.
- O construtor de `Membro` é `protected` (só as subclasses chamam).
- Construtores validam os dados obrigatórios e lançam `IllegalArgumentException` com mensagem clara.

## 5. Arrays e coleções

| Onde | Estrutura | Por que essa |
|---|---|---|
| `Livro.exemplares` | `ArrayList<Exemplar>` | Ordem de cadastro, percorrida para contar disponíveis. |
| `Livro.filaReservas` | `ArrayDeque<Reserva>` (como `Deque`) | Fila FIFO (RF-27): entra no fim, atende pelo começo; permite retirar do meio no cancelamento. |
| `Acervo.livrosPorIsbn`, `Acervo.exemplaresPorPatrimonio` | `HashMap` | Toda busca é por chave única e o mapa impede duplicidade (RF-02, RF-04). |
| `CadastroMembros.membrosPorMatricula` | `LinkedHashMap` | Chave única (RF-08) mantendo a ordem de cadastro na listagem. |
| `Membro.emprestimosAtivos`, `Membro.multas` | `ArrayList` | Contagem para o limite de 3 e soma das multas pendentes. |
| `Biblioteca.emprestimos` | `ArrayList<Emprestimo>` | Histórico de todos os empréstimos, ativos e encerrados (RF-31); base do relatório de atrasos (UC-09). |
| `Biblioteca.regrasEmprestimo` | `List.of(...)` (imutável) | Lista fixa de regras, criada no construtor. |
| `MenuConsole.OPCOES` | `String[]` (array) | Rótulos do menu: quantidade fixa, acesso por índice igual ao número da opção. |
| `EstadoConservacao.values()` | array do enum | Converte o texto digitado no estado correspondente. |

## 6. Tratamento de exceções nos pontos críticos

| Ponto crítico | Situação | Tratamento |
|---|---|---|
| Leitura da opção do menu | Texto não numérico | `NumberFormatException` capturada; pergunta de novo. |
| Leitura de data | Formato errado ou data inexistente (31/02) | `DateTimeParseException` (formatador em modo estrito); pergunta de novo. |
| Fim da entrada (Ctrl+Z / Ctrl+D) | `Scanner` sem linha | `NoSuchElementException` vira encerramento limpo, sem stack trace. |
| Regras de empréstimo, reserva e quitação | RN-03, RN-04, RN-05, RN-06, RN-07, RF-28, RF-24 | `RegraNegocioException` com o código da regra na mensagem. |
| Membro, livro, exemplar ou reserva inexistente | UC-02 A4, UC-03 A3 | `RegistroNaoEncontradoException`. |
| ISBN, patrimônio ou matrícula repetidos | RF-02, RF-04, RF-08 | `RegistroDuplicadoException`. |
| Membro comum tenta operação administrativa | RNF-14 | `OperacaoNaoPermitidaException`. |
| Dado obrigatório em branco, estado ou tipo inválido | Cadastros | `IllegalArgumentException` no construtor ou na conversão. |
| Operação repetida | Encerrar empréstimo já encerrado, quitar multa já quitada | `IllegalStateException`. |
| Data de devolução anterior à retirada ou no futuro | UC-03 | `RegraNegocioException` (RF-19). |
| Carga inicial e erro inesperado | `Main` | Falha na carga encerra com mensagem; `RuntimeException` não tratada é capturada no fim, sem derrubar o console com stack trace. |

**Atomicidade (RNF-12):** no empréstimo e na devolução, todas as verificações acontecem antes de qualquer alteração. Se uma regra recusa, nada muda.
