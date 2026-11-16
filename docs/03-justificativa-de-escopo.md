# Justificativa de Escopo — TP1

**Aluno:** Caio Mozeika
**Disciplina:** 26E4_5 — Projeto de Bloco

---

## 1. Como o problema foi recortado

A especificação descreve um sistema completo, que só vai existir de fato na apresentação final. O TP1 pede análise e modelagem, não implementação. Por isso, o recorte seguiu um critério simples: **tudo o que define o problema entra agora; tudo o que define a solução técnica fica para as próximas etapas.**

Na prática, isso significou:

1. Levantar os requisitos de todo o sistema, e não só dos fluxos que serão implementados primeiro. Um requisito que fica de fora do documento tende a ser esquecido; um que fica registrado com prioridade "Desejável" ou marcado como "etapas finais" pode ser retomado no momento certo. O documento de requisitos cobre, portanto, acervo, membros, empréstimo, devolução, reserva, multa, relatórios e autenticação.
2. Detalhar com fluxo principal e alternativos apenas os casos de uso que representam o **núcleo do negócio**: consultar acervo, realizar empréstimo, registrar devolução e reservar livro. São os quatro fluxos citados nominalmente na especificação ("ciclo de empréstimo, devolução, reserva e multa"), e é neles que as quatro regras de negócio de referência atuam.
3. Representar no diagrama os casos de uso de apoio (cadastros, multa, autenticação, relatório de atraso) para que o modelo seja completo, sem detalhar seus fluxos ainda.

## 2. O que está dentro do escopo do TP1

| Entrega | Conteúdo |
|---|---|
| Documento de requisitos | 32 requisitos funcionais (RF-01 a RF-32) e 18 não funcionais (RNF-01 a RNF-18), numerados, classificados por prioridade e com a origem indicada (especificação, derivado ou suposição). 7 regras de negócio catalogadas (RN-01 a RN-07). |
| Casos de uso | 2 atores primários (Membro e Bibliotecário/Administrador), com especialização do Membro em Aluno, Professor e Funcionário. 9 casos de uso no diagrama; 4 detalhados com fluxo principal e de 2 a 4 fluxos alternativos cada. |
| Ambiente | JDK 21 (LTS) e IntelliJ IDEA Community Edition instalados e validados com compilação e execução de um programa simples. |
| Programa standalone | Um único arquivo `Main.java`, sem classes de domínio, que simula o cálculo de prazo de devolução, a verificação do limite de 3 empréstimos, o cálculo de multa por atraso e a regra de reserva, usando apenas tipos primitivos, `String`, operadores, `if/else`, `switch`, `for` e `while`. |

## 3. O que foi deliberadamente deixado para depois

| Item | Por que ficou de fora | Quando entra |
|---|---|---|
| Classes de domínio (Livro, Exemplar, Membro, Empréstimo, Reserva) | O TP1 pede explicitamente um programa sem orientação a objetos. As entidades já estão modeladas no documento de requisitos; a modelagem em classes (diagrama de classes) é a etapa seguinte natural. | TP2 |
| Detalhamento dos UC-05 a UC-09 | São cadastros e consultas de apoio, com pouca regra de negócio. Detalhá-los agora aumentaria o volume sem agregar decisão de modelagem relevante. | TP2, junto com o diagrama de classes |
| Persistência de dados | Não faz sentido decidir esquema de banco antes de ter o modelo de classes estável. | Etapa de persistência |
| API REST e Spring Boot | Depende do modelo de domínio e da camada de persistência. | Etapa de serviço web |
| Autenticação e perfis (UC-08, RNF-14 a RNF-16) | O requisito está registrado para não ser esquecido, mas a implementação depende de haver uma API para proteger. | Etapa de autenticação |
| Diferenciação de regras por tipo de membro (ex.: prazo maior para professor) | A especificação define o tipo como atributo, mas não dá regra diferente para cada tipo. Assumi comportamento igual e deixei a especialização no diagrama para que a diferença possa ser introduzida sem refazer o modelo. | Se o professor confirmar que há diferença |
| Interface gráfica | A especificação prevê serviço web com API; não menciona interface. O programa standalone usa console. | Não previsto |

## 4. Suposições feitas ao interpretar a especificação

A especificação define quatro regras de referência, mas deixa lacunas que precisei preencher para que os fluxos fossem completos. Cada suposição abaixo está marcada como "Suposição" no documento de requisitos e **deve ser validada com o professor** antes de ser implementada.

| # | Lacuna | Suposição adotada | Alternativa descartada |
|---|---|---|---|
| S1 | A especificação diz que a multa é "por dia corrido", mas não informa o valor diário. | Valor diário parametrizável, com padrão de R$ 2,00 no programa standalone (RNF-17). | Valor fixo no código. |
| S2 | Não diz se um membro com multa pendente pode fazer novos empréstimos. | **Não pode** (RN-05). É o comportamento mais comum em bibliotecas e dá propósito à quitação de multa. | Permitir empréstimo e só bloquear acima de um teto de multa. |
| S3 | A regra de reserva fala em "exemplar emprestado", mas a entidade Reserva vincula **Livro** e Membro, não Exemplar. | Interpretei que a reserva é do **Livro** e só é permitida quando **todos** os exemplares daquele livro estão emprestados (RN-04, RF-26). Reservar um livro com exemplar na prateleira não faz sentido. | Reserva de exemplar específico. |
| S4 | Não diz o que acontece com um exemplar devolvido quando há reserva. | O exemplar fica **retido** para o primeiro membro da fila e não pode ser emprestado a outro (RN-07, RF-18, RF-23). Sem isso a reserva não teria efeito prático. | Devolver à prateleira e deixar a fila apenas informativa. |
| S5 | Não diz se há prazo para o membro retirar o exemplar reservado. | Não modelado no TP1. Registrado como ponto a definir. | Prazo de 48 h e passagem automática ao próximo da fila. |
| S6 | "Prazo padrão de 14 dias": não diz se são dias corridos ou úteis, nem se há renovação. | **Dias corridos**, contados a partir da data de retirada, sem renovação. | Dias úteis; renovação única. |
| S7 | "Dia corrido de atraso": não diz se o dia da devolução conta. | Conta-se a diferença em dias entre a data de devolução e o prazo; devolução no próprio dia do prazo não gera multa. | Contar o dia da devolução como atraso. |
| S8 | Os estados de conservação do exemplar não são enumerados. | Bom, regular, danificado e extraviado. Danificado e extraviado impedem empréstimo (RN-06). | Apenas "disponível/indisponível". |
| S9 | Não diz se o Bibliotecário também é um Membro. | Modelado como generalização: o Bibliotecário pode fazer tudo o que o Membro faz, mais as operações administrativas. | Dois atores sem relação. |
| S10 | O "limite de 3 empréstimos simultâneos" vale por membro, independentemente do tipo. | Mantido igual para aluno, professor e funcionário (ver item sobre diferenciação na seção 3). | Limites diferentes por tipo. |

## 5. Casos de borda identificados e tratados nos fluxos alternativos

- Membro ou exemplar inexistente no momento do empréstimo (UC-02 A4).
- Tentativa de devolver exemplar que não está emprestado (UC-03 A3).
- Exemplar devolvido com dano (UC-03 A4).
- Reserva duplicada do mesmo membro para o mesmo livro (UC-04 A2).
- Busca sem resultado e busca com termo vazio (UC-01 A1 e A2).
- Devolução exatamente no dia do prazo (sem multa, S7).

## 6. Pontos a confirmar com o professor

1. Valor diário da multa (S1).
2. Bloqueio de empréstimo por multa pendente (S2).
3. Reserva por Livro versus por Exemplar (S3).
4. Prazo e regras diferentes por tipo de membro (S10 e seção 3).
5. Existência de renovação de empréstimo (S6).
