# Documento de Requisitos — Sistema de Gestão de Biblioteca Universitária

**Aluno:** Caio Mozeika
**Disciplina:** 26E4_5 — Projeto de Bloco
**Entrega:** TP1 — Levantamento de requisitos, casos de uso e ambiente
**Trilha escolhida:** Java 21 (LTS) + IntelliJ IDEA Community Edition
**Data:** 16/11/2026

---

## 1. Introdução

### 1.1 Objetivo do documento

Este documento registra os requisitos do Sistema de Gestão de Biblioteca Universitária, levantados a partir da especificação fornecida pelo professor. Ele serve como referência para todas as entregas do bloco (do TP1 à Apresentação Final): cada requisito recebe um identificador único, que será usado para rastrear casos de uso, classes, testes e endpoints nas etapas seguintes.

### 1.2 Escopo do sistema

O sistema gerencia o acervo de uma biblioteca universitária (livros e seus exemplares físicos), os membros da comunidade acadêmica (alunos, professores e funcionários) e o ciclo de vida de empréstimos, devoluções, reservas e multas por atraso.

### 1.3 Convenções

- **RF-nn**: requisito funcional (o que o sistema faz).
- **RNF-nn**: requisito não funcional (qualidade, restrições técnicas, desempenho, usabilidade).
- **Prioridade**: *Essencial* (sem isso o sistema não cumpre seu propósito), *Importante* (agrega valor relevante) e *Desejável* (pode ser adiado sem prejuízo ao núcleo).
- **Origem**: *Espec.* quando o requisito vem diretamente da especificação do professor; *Derivado* quando foi inferido como necessário para que outro requisito funcione; *Suposição* quando preenche uma lacuna da especificação (ver documento de justificativa de escopo).

---

## 2. Visão geral do domínio

### 2.1 Entidades principais

| Entidade | Atributos citados na especificação | Observação |
|---|---|---|
| Livro | título, autor, ISBN | Representa a obra (o "título de catálogo"). |
| Exemplar | código de patrimônio, estado de conservação, vínculo a um Livro | Representa a cópia física. Um Livro pode ter N Exemplares. |
| Membro | nome, matrícula, tipo (aluno, professor ou funcionário) | Usuário que toma emprestado e reserva. |
| Empréstimo | exemplar, membro, data de retirada, prazo de devolução | Vincula um Exemplar a um Membro por um período. |
| Reserva | livro, membro, data da reserva | Fila de espera por um Livro cujos exemplares estão emprestados. |

### 2.2 Atores

| Ator | Descrição |
|---|---|
| Membro | Aluno, professor ou funcionário cadastrado. Consulta o acervo, solicita empréstimo, devolução e reserva. |
| Bibliotecário / Administrador | Mantém o cadastro de acervo e de membros, processa empréstimos e devoluções e aplica multas. |

### 2.3 Regras de negócio de referência

| ID | Regra | Origem |
|---|---|---|
| RN-01 | O prazo padrão de empréstimo é de 14 dias corridos a partir da data de retirada. | Espec. |
| RN-02 | A multa por atraso é cobrada por dia corrido de atraso, a partir do primeiro dia após o prazo. | Espec. |
| RN-03 | Um membro não pode ter mais de 3 empréstimos simultâneos ativos. | Espec. |
| RN-04 | Um exemplar só pode ser reservado se já estiver emprestado no momento da reserva. | Espec. |
| RN-05 | Um membro com multa pendente não pode realizar novos empréstimos até quitá-la. | Suposição |
| RN-06 | Um exemplar com estado de conservação "indisponível" (danificado ou extraviado) não pode ser emprestado. | Suposição |
| RN-07 | Quando um exemplar reservado é devolvido, ele fica retido para o primeiro membro da fila de reserva. | Suposição |

---

## 3. Requisitos funcionais

### 3.1 Gestão do acervo

| ID | Requisito | Prioridade | Origem |
|---|---|---|---|
| RF-01 | O sistema deve permitir ao Bibliotecário cadastrar um Livro com título, autor e ISBN. | Essencial | Espec. |
| RF-02 | O sistema deve impedir o cadastro de dois Livros com o mesmo ISBN. | Essencial | Derivado |
| RF-03 | O sistema deve permitir ao Bibliotecário cadastrar um Exemplar vinculado a um Livro existente, informando código de patrimônio e estado de conservação. | Essencial | Espec. |
| RF-04 | O sistema deve impedir o cadastro de dois Exemplares com o mesmo código de patrimônio. | Essencial | Derivado |
| RF-05 | O sistema deve permitir ao Bibliotecário atualizar o estado de conservação de um Exemplar (ex.: bom, regular, danificado, extraviado). | Importante | Derivado |
| RF-06 | O sistema deve permitir ao Bibliotecário consultar e listar os Livros e Exemplares cadastrados. | Essencial | Derivado |

### 3.2 Gestão de membros

| ID | Requisito | Prioridade | Origem |
|---|---|---|---|
| RF-07 | O sistema deve permitir ao Bibliotecário cadastrar um Membro com nome, matrícula e tipo (aluno, professor ou funcionário). | Essencial | Espec. |
| RF-08 | O sistema deve impedir o cadastro de dois Membros com a mesma matrícula. | Essencial | Derivado |
| RF-09 | O sistema deve permitir ao Bibliotecário consultar os dados de um Membro, incluindo empréstimos ativos, reservas e multas pendentes. | Importante | Derivado |

### 3.3 Consulta ao acervo

| ID | Requisito | Prioridade | Origem |
|---|---|---|---|
| RF-10 | O sistema deve permitir ao Membro consultar o acervo por título, autor ou ISBN. | Essencial | Espec. |
| RF-11 | O sistema deve exibir, para cada Livro consultado, a quantidade de Exemplares disponíveis e emprestados. | Essencial | Derivado |

### 3.4 Empréstimo

| ID | Requisito | Prioridade | Origem |
|---|---|---|---|
| RF-12 | O sistema deve permitir que um Membro solicite o empréstimo de um Exemplar disponível. | Essencial | Espec. |
| RF-13 | O sistema deve permitir ao Bibliotecário processar (efetivar) o empréstimo, registrando exemplar, membro, data de retirada e prazo de devolução. | Essencial | Espec. |
| RF-14 | O sistema deve calcular automaticamente o prazo de devolução como a data de retirada acrescida de 14 dias (RN-01). | Essencial | Espec. |
| RF-15 | O sistema deve recusar o empréstimo quando o Membro já possuir 3 empréstimos ativos (RN-03). | Essencial | Espec. |
| RF-16 | O sistema deve recusar o empréstimo quando o Exemplar não estiver disponível (já emprestado ou indisponível por conservação). | Essencial | Derivado |
| RF-17 | O sistema deve recusar o empréstimo quando o Membro tiver multa pendente (RN-05). | Importante | Suposição |
| RF-18 | O sistema deve recusar o empréstimo de um Exemplar retido para outro Membro por reserva (RN-07). | Importante | Suposição |

### 3.5 Devolução

| ID | Requisito | Prioridade | Origem |
|---|---|---|---|
| RF-19 | O sistema deve permitir ao Bibliotecário registrar a devolução de um Exemplar emprestado, informando a data de devolução. | Essencial | Espec. |
| RF-20 | O sistema deve, na devolução, comparar a data de devolução com o prazo e identificar atraso. | Essencial | Espec. |
| RF-21 | O sistema deve calcular a multa como (dias corridos de atraso) × (valor diário da multa) (RN-02). | Essencial | Espec. |
| RF-22 | O sistema deve registrar a multa no cadastro do Membro como pendente até a quitação. | Essencial | Derivado |
| RF-23 | O sistema deve, ao devolver um Exemplar cujo Livro possui reservas, notificar o primeiro Membro da fila e reter o Exemplar para ele (RN-07). | Importante | Suposição |
| RF-24 | O sistema deve permitir ao Bibliotecário registrar a quitação de uma multa. | Importante | Derivado |

### 3.6 Reserva

| ID | Requisito | Prioridade | Origem |
|---|---|---|---|
| RF-25 | O sistema deve permitir que um Membro reserve um Livro, registrando livro, membro e data da reserva. | Essencial | Espec. |
| RF-26 | O sistema deve recusar a reserva quando houver ao menos um Exemplar disponível do Livro (RN-04). | Essencial | Espec. |
| RF-27 | O sistema deve manter as reservas de um Livro em ordem cronológica (fila). | Importante | Derivado |
| RF-28 | O sistema deve impedir que um Membro tenha mais de uma reserva ativa para o mesmo Livro. | Importante | Suposição |
| RF-29 | O sistema deve permitir ao Membro cancelar uma reserva própria. | Desejável | Derivado |

### 3.7 Administração e relatórios

| ID | Requisito | Prioridade | Origem |
|---|---|---|---|
| RF-30 | O sistema deve listar os empréstimos em atraso, com membro, exemplar e dias de atraso. | Importante | Derivado |
| RF-31 | O sistema deve manter o histórico de empréstimos encerrados para consulta. | Desejável | Derivado |
| RF-32 | O sistema deve autenticar usuários e distinguir o perfil Membro do perfil Bibliotecário/Administrador. | Essencial (etapas finais) | Espec. (percurso do bloco) |

---

## 4. Requisitos não funcionais

### 4.1 Restrições técnicas e de plataforma

| ID | Requisito | Prioridade |
|---|---|---|
| RNF-01 | O sistema deve ser desenvolvido em Java 21 (LTS), mantendo a trilha até a apresentação final. | Essencial |
| RNF-02 | O ambiente de desenvolvimento oficial é o IntelliJ IDEA Community Edition; o projeto deve abrir e compilar nele sem configuração adicional. | Essencial |
| RNF-03 | O código-fonte deve ser versionado em repositório Git público no GitHub, com as pastas `docs/` e `src/`. | Essencial |
| RNF-04 | Nas etapas finais, o sistema deve ser exposto como serviço web com Spring Boot, com persistência em banco relacional e API REST. | Essencial (etapas finais) |
| RNF-05 | O sistema não deve depender de bibliotecas externas na etapa standalone (TP1); apenas a biblioteca padrão do Java. | Importante |

### 4.2 Usabilidade

| ID | Requisito | Prioridade |
|---|---|---|
| RNF-06 | Mensagens ao usuário (sucesso, erro, recusa de empréstimo ou reserva) devem ser em português, claras e indicar o motivo da recusa. | Importante |
| RNF-07 | Toda operação que recusa uma ação por regra de negócio deve informar qual regra foi violada (ex.: "limite de 3 empréstimos atingido"). | Importante |
| RNF-08 | Datas devem ser apresentadas no formato DD/MM/AAAA. | Importante |

### 4.3 Desempenho

| ID | Requisito | Prioridade |
|---|---|---|
| RNF-09 | Consultas ao acervo devem responder em até 2 segundos para um acervo de até 50.000 exemplares. | Desejável |
| RNF-10 | O cálculo de multa e a verificação de regras de empréstimo devem ocorrer de forma imediata (sem processamento em lote). | Importante |

### 4.4 Confiabilidade e integridade

| ID | Requisito | Prioridade |
|---|---|---|
| RNF-11 | Um Exemplar nunca pode estar vinculado a dois Empréstimos ativos simultaneamente. | Essencial |
| RNF-12 | Operações de empréstimo e devolução devem ser atômicas: ou são registradas por completo, ou não produzem efeito. | Importante |
| RNF-13 | Os dados devem ser persistidos de forma que sobrevivam ao reinício da aplicação (a partir da etapa de persistência). | Essencial (etapas finais) |

### 4.5 Segurança

| ID | Requisito | Prioridade |
|---|---|---|
| RNF-14 | Apenas usuários com perfil Bibliotecário/Administrador podem cadastrar acervo e membros, processar devoluções e aplicar ou quitar multas. | Essencial (etapas finais) |
| RNF-15 | Um Membro só pode consultar os próprios empréstimos, reservas e multas. | Importante (etapas finais) |
| RNF-16 | Senhas não devem ser armazenadas em texto puro. | Essencial (etapas finais) |

### 4.6 Manutenibilidade

| ID | Requisito | Prioridade |
|---|---|---|
| RNF-17 | As regras de negócio (prazo, limite de empréstimos, valor da multa) devem ser parametrizáveis em um único ponto do código, sem valores espalhados. | Importante |
| RNF-18 | O código deve seguir as convenções de nomenclatura Java (classes em PascalCase, métodos e variáveis em camelCase, constantes em UPPER_SNAKE_CASE). | Importante |

---

## 5. Matriz de rastreabilidade (requisitos × casos de uso)

| Caso de uso | Requisitos cobertos |
|---|---|
| UC-01 Consultar acervo | RF-10, RF-11 |
| UC-02 Realizar empréstimo | RF-12 a RF-18, RN-01, RN-03, RN-05, RN-06, RN-07 |
| UC-03 Registrar devolução | RF-19 a RF-23, RN-02, RN-07 |
| UC-04 Reservar livro | RF-25 a RF-29, RN-04 |
| UC-05 Cadastrar livro e exemplar | RF-01 a RF-06 |
| UC-06 Cadastrar membro | RF-07 a RF-09 |
| UC-07 Aplicar / quitar multa | RF-21, RF-22, RF-24 |
| UC-08 Autenticar-se | RF-32, RNF-14 a RNF-16 |

Os casos de uso UC-01 a UC-04 estão detalhados com fluxo principal e fluxos alternativos no documento de casos de uso. Os demais estão modelados no diagrama e serão detalhados nas próximas entregas.
