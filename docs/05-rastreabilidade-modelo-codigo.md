# Relatório de rastreabilidade modelo-código · TP2

**Aluno:** Caio Mozeika · **Disciplina:** 26E4_5 Projeto de Bloco · **Data:** 03/12/2026

Caminhos relativos a `src/main/java/br/edu/biblioteca/`. Diagramas em `docs/uml/`.

## 1. Como a correspondência foi verificada

1. **Compilação** com `javac -Xlint:all` (todos os avisos ligados): zero erros e zero avisos na versão final.
2. **Checagem automática classe a classe:** um script lista, com `javap`, todas as classes e métodos do código compilado e procura cada nome no texto dos diagramas de classes (`.puml`). Tudo o que não aparecia virou divergência na seção 4.
3. **Execução dos cenários:** `src/test/java/br/edu/biblioteca/VerificacaoRegrasNegocio.java` roda 17 cenários com data fixa, um para cada fluxo principal e alternativo dos UC-01 a UC-04 e para UC-05, UC-06, UC-07 e UC-09. Resultado: 17 aprovados, 0 reprovados.
4. **Sequência contra código:** cada mensagem dos diagramas de sequência e de comunicação foi conferida contra a chamada real no método correspondente.

## 2. Classe do diagrama → implementação

| Classe no diagrama | Arquivo | Casos de uso e requisitos | Situação |
|---|---|---|---|
| `Livro` | `dominio/Livro.java` | UC-01, UC-04, UC-05 · RF-01, RF-10, RF-11, RF-27 | Corresponde |
| `Exemplar` | `dominio/Exemplar.java` | UC-02, UC-03, UC-05 · RF-03, RF-05, RF-16, RN-06, RN-07 | Corresponde |
| `EstadoConservacao` (enum) | `dominio/EstadoConservacao.java` | RF-05, RN-06, S8 | Corresponde |
| `SituacaoExemplar` (enum) | `dominio/SituacaoExemplar.java` | RN-07, RNF-11 | Corresponde |
| `Membro` (abstrata) | `dominio/Membro.java` | UC-06 · RF-07, RF-09, RN-03, RN-05 | Corresponde |
| `Aluno`, `Professor`, `Funcionario` | `dominio/Aluno.java`, `Professor.java`, `Funcionario.java` | UC-06 · RF-07 (tipo de membro) | Corresponde |
| `Bibliotecario` | `dominio/Bibliotecario.java` | UC-05, UC-06, UC-07, UC-09 · RNF-14, S9 | Corresponde |
| `Emprestimo` | `dominio/Emprestimo.java` | UC-02, UC-03 · RF-13, RF-14, RF-19, RF-20, RN-01 | Corresponde (ver D7) |
| `Multa` | `dominio/Multa.java` | UC-03 A1, UC-07 · RF-21, RF-22, RF-24, RN-02 | Corresponde |
| `Reserva` | `dominio/Reserva.java` | UC-04 · RF-25, RF-27 | Corresponde |
| `ParametrosEmprestimo` | `dominio/ParametrosEmprestimo.java` | RNF-17 | Corresponde |
| `RegraEmprestimo` (interface) | `regras/RegraEmprestimo.java` | Include "Verificar regras de empréstimo" | Corresponde |
| `RegraLimiteEmprestimos` | `regras/RegraLimiteEmprestimos.java` | UC-02 A1 · RN-03, RF-15 | Corresponde |
| `RegraMultaPendente` | `regras/RegraMultaPendente.java` | UC-02 A2 · RN-05, RF-17 | Corresponde |
| `RegraExemplarDisponivel` | `regras/RegraExemplarDisponivel.java` | UC-02 A3 · RF-16, RF-18, RN-06, RN-07 | Corresponde |
| `Biblioteca` | `servico/Biblioteca.java` | UC-01 a UC-09 (um método público por caso de uso) | Corresponde (ver D6) |
| `Acervo` | `servico/Acervo.java` | UC-01, UC-05 · RF-02, RF-04, RF-06 | Corresponde |
| `CadastroMembros` | `servico/CadastroMembros.java` | UC-06 · RF-08 | Corresponde (ver D6) |
| `ResultadoDevolucao` (record) | `servico/ResultadoDevolucao.java` | UC-03 A1 e A2 | Corresponde |
| `BibliotecaException` e 4 subclasses | `excecao/*.java` | Fluxos alternativos · RNF-06, RNF-07 | Corresponde |
| `MenuConsole` | `ui/MenuConsole.java` | Interface de todos os casos de uso · RNF-06, RNF-08 | Corresponde (métodos privados de tela omitidos, ver seção 5) |
| `DadosExemplo` | `ui/DadosExemplo.java` | Dados da demonstração | Corresponde |
| `Formatos` | `util/Formatos.java` | RNF-08 (DD/MM/AAAA), valores em reais | Corresponde (ver D5 e D6) |
| `Main` | `Main.java` | Ponto de entrada | Corresponde (ver D6) |

## 3. Caso de uso → operação no código

| Caso de uso (TP1) | Método de entrada | Colaboração principal | Diagramas |
|---|---|---|---|
| UC-01 Consultar acervo | `Biblioteca.consultarAcervo(termo)` | `Acervo.pesquisar` → `Livro.corresponde`, `contarDisponiveis`, `contarEmprestados` | seq e com UC-01 |
| UC-02 Realizar empréstimo | `Biblioteca.realizarEmprestimo(...)` | `RegraEmprestimo.verificar` (×3) → `new Emprestimo` → `Exemplar.marcarEmprestado`, `Membro.adicionarEmprestimo` | seq e com UC-02 |
| ↳ include Verificar regras | `List<RegraEmprestimo>` | 3 implementações polimórficas | seq e com UC-02 |
| UC-03 Registrar devolução | `Biblioteca.registrarDevolucao(...)` | `Emprestimo.encerrar` → `calcularDiasAtraso` → `new Multa` → `destinarExemplarDevolvido` | seq e com UC-03 |
| ↳ include Calcular multa | `Emprestimo.calcularDiasAtraso` | S7: no dia do prazo não há atraso | seq e com UC-03 |
| ↳ extend Aplicar multa | `new Multa` + `Membro.adicionarMulta` | só quando há atraso | seq e com UC-03 |
| ↳ extend Notificar reserva | `Exemplar.reterPara` + `ResultadoDevolucao.membroNotificado` | só quando o livro tem fila | seq e com UC-03 |
| UC-04 Reservar livro | `Biblioteca.reservarLivro(matricula, isbn)` | `Livro.possuiExemplarDisponivel`, `buscarReservaDe`, `new Reserva`, `adicionarReserva` | seq e com UC-04 |
| ↳ extend Cancelar reserva | `Biblioteca.cancelarReserva(...)` | `Livro.removerReserva` e repasse da cópia retida | classes |
| UC-05 Cadastrar livro e exemplar | `cadastrarLivro`, `cadastrarExemplar`, `atualizarEstadoExemplar` | `Acervo` → `Livro.adicionarExemplar` | classes |
| UC-06 Cadastrar membro | `cadastrarMembro(operador, novo)` | `CadastroMembros.cadastrar` | classes |
| UC-07 Quitar multa | `quitarMultas(operador, matricula)` | `Multa.quitar` | classes |
| UC-08 Identificar-se | `identificar(matricula)` | troca de operador no menu | classes (ver D8) |
| UC-09 Empréstimos em atraso | `listarEmprestimosEmAtraso(operador)` | filtro no histórico por `calcularDiasAtraso` | classes |

## 4. Divergências encontradas e decisões

| # | Divergência | Onde apareceu | Decisão |
|---|---|---|---|
| D1 | No TP1 o tipo do membro era um **atributo** (`tipo`); no modelo de classes virou **herança**. | Modelagem | Herança, porque cada tipo tem dado próprio e o Bibliotecário tem comportamento próprio. O atributo deixou de existir: o tipo é a própria classe (`getTipo()`). |
| D2 | O diagrama de casos de uso do TP1 tinha herança entre atores. | Feedback do TP1 | Generalização retirada do diagrama de casos de uso; a especialização ficou no diagrama de classes. Documento `02-casos-de-uso.md` ajustado. |
| D3 | Classes que não estão na especificação (`Multa`, enums, `Biblioteca`, `Acervo`, `CadastroMembros`, regras, exceções, `ResultadoDevolucao`). | Modelagem | Mantidas: cada uma sai de um requisito ou fluxo do TP1 (tabela da seção 2 do documento de modelo). |
| D4 | O rascunho do diagrama tinha `Livro.proximaReserva()`. Ao implementar, apareceu um caso que o modelo não cobria: se duas cópias fossem devolvidas, as duas ficariam retidas para o mesmo membro. | Implementação | Método trocado por `proximaReservaAguardando()`, que pula quem já tem cópia retida. Diagrama atualizado. |
| D5 | `Formatos` nasceu no pacote `ui` e era usado por `RegraMultaPendente`: uma regra de negócio dependia da interface. | Revisão de dependências | `Formatos` movido para o pacote `util`; o diagrama ganhou o pacote `util`. |
| D6 | A checagem com `javap` achou métodos do código fora do diagrama: `Livro.tamanhoFila()` e `Biblioteca.buscarEmprestimoAtivo()` (que já apareciam nos diagramas de sequência), `repassarCopiaRetidaPara`, `registrarAdministradorInicial`, `buscarLivro`, `listarLivrosReservadosPor`, `listarMembros`, `getHistoricoEmprestimos`, `CadastroMembros.estaVazio`, e as classes `Main` e `Formatos`. Achou também `Livro.possuiReservas()` no código, sem uso. | Checagem automática | Os métodos e classes que faltavam entraram no diagrama. `possuiReservas()` saiu do código (código morto). |
| D7 | O compilador avisou *this-escape* em `Emprestimo`: o construtor entrega `this` ao `Membro` antes de o objeto estar completo, o que seria perigoso se alguém criasse subclasse. | Compilação com `-Xlint:all` | `Emprestimo` virou `final` (não pode ter subclasse); o diagrama marca `<<final>>`. |
| D8 | UC-08 "Autenticar-se" pede autenticação; não há senha nesta etapa. | Implementação | Simplificado para "Identificar-se": o operador é escolhido pela matrícula. A autenticação real fica para a etapa de API (RNF-16). Diagrama de casos de uso renomeado. |
| D9 | UC-03 diz "data atual"; RF-19 diz "informando a data de devolução". | Implementação | Data opcional (Enter = hoje), validada: não pode ser anterior à retirada nem futura. |
| D10 | RN-04 diz "exemplar emprestado". Um livro cujo único exemplar está danificado não tem cópia emprestada nem disponível. | Implementação | O código aceita a reserva quando **não há exemplar disponível** (coerente com a suposição S3). Ponto a confirmar com o professor. |

## 5. Omissões intencionais no diagrama

Para o diagrama continuar legível, ficaram de fora (e isso não é divergência):

- *getters* simples, `toString`, `equals` e `hashCode`;
- os métodos privados de tela do `MenuConsole` (um por opção do menu, só leem e imprimem);
- a exceção interna `MenuConsole.EntradaEncerradaException`, usada só para encerrar o programa quando a entrada acaba;
- a classe de verificação `VerificacaoRegrasNegocio` (pasta `src/test`).
