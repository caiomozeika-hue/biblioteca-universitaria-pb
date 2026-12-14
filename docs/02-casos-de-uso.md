# Especificação de Casos de Uso — Sistema de Gestão de Biblioteca Universitária

**Aluno:** Caio Mozeika
**Disciplina:** 26E4_5 — Projeto de Bloco
**Entrega:** TP1 (revisado no TP2: herança retirada do diagrama de casos de uso, conforme feedback)

---

## 1. Atores

| Ator | Tipo | Responsabilidades |
|---|---|---|
| **Membro** | Primário | Consulta o acervo, solicita empréstimo, solicita devolução, reserva livros e cancela reservas próprias. Especializa-se em Aluno, Professor e Funcionário (mesmo comportamento no TP1; a distinção fica registrada para diferenciação futura de regras). |
| **Bibliotecário / Administrador** | Primário | Cadastra livros, exemplares e membros; processa empréstimos e devoluções; aplica e quita multas; consulta relatórios de atraso. |

O ator **Bibliotecário** também consulta o acervo e reserva livros, representado por associações diretas com esses casos de uso. A especialização (Aluno, Professor, Funcionário e Bibliotecário como tipo de Funcionário) passou a ser modelada como herança no diagrama de classes do TP2.

## 2. Diagrama de casos de uso

![Diagrama de casos de uso](uml/diagrama-casos-de-uso.png)

Fonte editável: `docs/uml/diagrama-casos-de-uso.puml` (PlantUML).

Relações utilizadas:

- **`<<include>>`**: *Realizar empréstimo* sempre inclui *Verificar regras de empréstimo* (limite de 3, exemplar disponível, multa pendente). *Registrar devolução* sempre inclui *Calcular multa por atraso* (que resulta em zero quando não há atraso).
- **`<<extend>>`**: *Notificar reserva* estende *Registrar devolução* apenas quando o livro devolvido tem fila de reserva. *Aplicar multa* estende *Registrar devolução* apenas quando há atraso.
- **Sem generalização entre atores** (revisão do TP2): a herança pertence ao diagrama de classes.

## 3. Cenários detalhados

### UC-01 — Consultar acervo

| Campo | Descrição |
|---|---|
| **Ator principal** | Membro (e Bibliotecário) |
| **Requisitos** | RF-10, RF-11 |
| **Pré-condições** | O acervo possui ao menos um livro cadastrado. |
| **Pós-condições** | Nenhuma alteração de estado; o membro visualiza o resultado da busca. |

**Fluxo principal**

1. O Membro informa um termo de busca (título, autor ou ISBN).
2. O sistema procura livros cujo título, autor ou ISBN contenham o termo.
3. O sistema exibe a lista de livros encontrados.
4. Para cada livro, o sistema exibe a quantidade de exemplares disponíveis e emprestados.
5. O Membro seleciona um livro para ver detalhes dos exemplares (código de patrimônio e estado de conservação).

**Fluxo alternativo A1 — Nenhum resultado** (no passo 2)

- 2a. Nenhum livro corresponde ao termo.
- 2b. O sistema informa "Nenhum livro encontrado para o termo informado" e sugere ampliar a busca.
- 2c. Retorna ao passo 1.

**Fluxo alternativo A2 — Termo vazio** (no passo 1)

- 1a. O Membro envia o termo em branco.
- 1b. O sistema lista todo o acervo em ordem alfabética de título. Continua no passo 4.

---

### UC-02 — Realizar empréstimo

| Campo | Descrição |
|---|---|
| **Ator principal** | Bibliotecário (processa) |
| **Ator secundário** | Membro (solicita) |
| **Requisitos** | RF-12 a RF-18 |
| **Regras** | RN-01, RN-03, RN-05, RN-06, RN-07 |
| **Pré-condições** | O Membro está cadastrado. O Exemplar está cadastrado. |
| **Pós-condições** | Um Empréstimo ativo é registrado com data de retirada e prazo; o Exemplar passa ao estado "emprestado"; o contador de empréstimos ativos do Membro aumenta em 1. |

**Fluxo principal**

1. O Membro apresenta o Exemplar e informa sua matrícula ao Bibliotecário.
2. O Bibliotecário informa ao sistema a matrícula do Membro e o código de patrimônio do Exemplar.
3. O sistema localiza o Membro e o Exemplar.
4. O sistema verifica que o Membro possui menos de 3 empréstimos ativos (RN-03).
5. O sistema verifica que o Membro não possui multa pendente (RN-05).
6. O sistema verifica que o Exemplar está disponível: não emprestado, não retido por reserva de outro membro (RN-07) e com estado de conservação que permite empréstimo (RN-06).
7. O sistema calcula o prazo de devolução como data atual + 14 dias (RN-01).
8. O sistema registra o Empréstimo e marca o Exemplar como emprestado.
9. O sistema exibe a confirmação com a data limite de devolução.

**Fluxo alternativo A1 — Limite de empréstimos atingido** (no passo 4)

- 4a. O Membro já possui 3 empréstimos ativos.
- 4b. O sistema recusa a operação e exibe "Limite de 3 empréstimos simultâneos atingido. Devolva um exemplar para realizar um novo empréstimo."
- 4c. O caso de uso é encerrado sem alteração de estado.

**Fluxo alternativo A2 — Multa pendente** (no passo 5)

- 5a. O Membro possui multa não quitada.
- 5b. O sistema recusa a operação e exibe o valor pendente: "Empréstimo bloqueado: multa pendente de R$ X,XX."
- 5c. O Bibliotecário pode acionar UC-07 (quitar multa) e retornar ao passo 2.

**Fluxo alternativo A3 — Exemplar indisponível** (no passo 6)

- 6a. O Exemplar está emprestado a outro membro, retido por reserva ou com estado "danificado"/"extraviado".
- 6b. O sistema recusa a operação, informa o motivo específico e, se o livro tiver outros exemplares disponíveis, lista-os.
- 6c. Se nenhum exemplar estiver disponível, o sistema sugere ao Membro acionar UC-04 (reservar livro).

**Fluxo alternativo A4 — Membro ou exemplar não encontrado** (no passo 3)

- 3a. A matrícula ou o código de patrimônio não existe.
- 3b. O sistema exibe "Membro não encontrado" ou "Exemplar não encontrado" e retorna ao passo 2.

---

### UC-03 — Registrar devolução

| Campo | Descrição |
|---|---|
| **Ator principal** | Bibliotecário |
| **Ator secundário** | Membro |
| **Requisitos** | RF-19 a RF-23 |
| **Regras** | RN-01, RN-02, RN-07 |
| **Pré-condições** | Existe um Empréstimo ativo para o Exemplar informado. |
| **Pós-condições** | O Empréstimo é encerrado com a data de devolução; o Exemplar volta a "disponível" (ou "retido por reserva"); se houver atraso, uma multa fica registrada como pendente para o Membro. |

**Fluxo principal**

1. O Membro entrega o Exemplar ao Bibliotecário.
2. O Bibliotecário informa ao sistema o código de patrimônio do Exemplar.
3. O sistema localiza o Empréstimo ativo correspondente.
4. O sistema registra a data de devolução como a data atual.
5. O sistema compara a data de devolução com o prazo de devolução.
6. Não havendo atraso, o sistema encerra o Empréstimo.
7. O sistema verifica se o Livro do Exemplar possui reservas pendentes.
8. Não havendo reservas, o sistema marca o Exemplar como disponível.
9. O sistema exibe a confirmação da devolução.

**Fluxo alternativo A1 — Devolução com atraso** (no passo 6)

- 6a. A data de devolução é posterior ao prazo.
- 6b. O sistema calcula os dias corridos de atraso e a multa (dias × valor diário) (RN-02).
- 6c. O sistema registra a multa como pendente no cadastro do Membro (UC-07, aplicar multa).
- 6d. O sistema exibe a quantidade de dias de atraso e o valor da multa. Continua no passo 7.

**Fluxo alternativo A2 — Livro com reserva na fila** (no passo 8)

- 8a. Existe ao menos uma reserva ativa para o Livro.
- 8b. O sistema marca o Exemplar como "retido por reserva" para o primeiro Membro da fila (RN-07).
- 8c. O sistema notifica esse Membro de que o exemplar está disponível para retirada. Continua no passo 9.

**Fluxo alternativo A3 — Nenhum empréstimo ativo para o exemplar** (no passo 3)

- 3a. O Exemplar não está emprestado.
- 3b. O sistema exibe "Este exemplar não possui empréstimo ativo" e encerra o caso de uso.

**Fluxo alternativo A4 — Exemplar devolvido danificado** (no passo 4)

- 4a. O Bibliotecário informa que o Exemplar foi devolvido com dano.
- 4b. O sistema atualiza o estado de conservação (RF-05) e, se o estado for "danificado", o Exemplar não volta a ficar disponível. Continua no passo 5.

---

### UC-04 — Reservar livro

| Campo | Descrição |
|---|---|
| **Ator principal** | Membro |
| **Requisitos** | RF-25 a RF-29 |
| **Regras** | RN-04 |
| **Pré-condições** | O Membro está cadastrado. O Livro está cadastrado e possui ao menos um exemplar. |
| **Pós-condições** | Uma Reserva com livro, membro e data é registrada ao final da fila daquele Livro. |

**Fluxo principal**

1. O Membro consulta o acervo (UC-01) e seleciona um Livro.
2. O Membro solicita a reserva do Livro.
3. O sistema verifica que todos os exemplares do Livro estão emprestados (RN-04).
4. O sistema verifica que o Membro não possui reserva ativa para o mesmo Livro (RF-28).
5. O sistema registra a Reserva com a data atual e a posiciona no final da fila.
6. O sistema exibe a confirmação com a posição do Membro na fila.

**Fluxo alternativo A1 — Há exemplar disponível** (no passo 3)

- 3a. Ao menos um exemplar do Livro está disponível.
- 3b. O sistema recusa a reserva e exibe "Este livro possui exemplar disponível; solicite o empréstimo diretamente" (RN-04).
- 3c. O caso de uso é encerrado; o Membro pode acionar UC-02.

**Fluxo alternativo A2 — Reserva duplicada** (no passo 4)

- 4a. O Membro já possui reserva ativa para este Livro.
- 4b. O sistema recusa e exibe a posição atual do Membro na fila.

**Fluxo alternativo A3 — Cancelamento de reserva**

- O Membro solicita o cancelamento de uma reserva própria (RF-29).
- O sistema remove a Reserva da fila e reposiciona os demais membros.
- Se o Exemplar estava retido para este Membro, o sistema o libera para o próximo da fila ou o marca como disponível.

---

## 4. Casos de uso de apoio (resumo)

Estes casos de uso estão no diagrama e serão detalhados nas próximas entregas.

| ID | Nome | Ator | Resumo |
|---|---|---|---|
| UC-05 | Cadastrar livro e exemplar | Bibliotecário | Registra um Livro (título, autor, ISBN único) e seus Exemplares (patrimônio único, estado de conservação). |
| UC-06 | Cadastrar membro | Bibliotecário | Registra um Membro com nome, matrícula única e tipo. |
| UC-07 | Aplicar / quitar multa | Bibliotecário | Registra multa gerada por atraso e sua quitação, liberando o Membro para novos empréstimos. |
| UC-08 | Autenticar-se | Membro, Bibliotecário | Identifica o usuário e determina seu perfil (etapas finais do bloco). |
| UC-09 | Consultar empréstimos em atraso | Bibliotecário | Lista empréstimos cujo prazo foi ultrapassado, com dias de atraso. |
