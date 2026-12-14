# Sistema de Gestão de Biblioteca Universitária

**Aluno:** Caio Mozeika
**Disciplina:** 26E4_5 · Projeto de Bloco
**Trilha:** Java 21 (LTS) + IntelliJ IDEA Community Edition

O sistema gerencia o acervo de uma biblioteca (livros e exemplares), os membros (alunos, professores, funcionários e bibliotecários) e o ciclo de empréstimo, devolução, reserva e multa por atraso.

## Entrega atual: TP2 · modelagem e implementação orientada a objetos

| Onde | O quê |
|---|---|
| `docs/uml/diagrama-classes-dominio.*` | Diagrama de classes 1/2: domínio (Livro, Exemplar, Membro e subclasses, Emprestimo, Multa, Reserva) |
| `docs/uml/diagrama-classes-servico.*` | Diagrama de classes 2/2: serviço, regras de empréstimo, exceções e interface |
| `docs/uml/seq-uc0N-*.*` | Diagramas de sequência dos cenários UC-01 a UC-04 |
| `docs/uml/com-uc0N-*.*` | Diagramas de comunicação equivalentes, UC-01 a UC-04 |
| `docs/uml/diagrama-casos-de-uso.*` | Casos de uso revisado (sem herança entre atores, feedback do TP1) |
| `docs/05-rastreabilidade-modelo-codigo.md` | Relatório de rastreabilidade classe a classe, divergências e decisões |
| `docs/01` a `04` | Documentos do TP1 (requisitos, casos de uso, escopo, ambiente) |
| `src/main/java/br/edu/biblioteca/` | Código-fonte orientado a objetos |
| `src/test/java/br/edu/biblioteca/` | Verificação automática das regras de negócio (17 cenários, sem biblioteca externa) |

Cada diagrama tem a fonte PlantUML (`.puml`) e as imagens geradas (`.png` e `.svg`).

## Estrutura do código

```
src/main/java/br/edu/biblioteca/
├── Main.java              ponto de entrada (só monta os objetos)
├── dominio/               entidades e regras que pertencem a elas
│   ├── Membro.java        abstrata · Aluno, Professor, Funcionario, Bibliotecario
│   ├── Livro.java         compõe Exemplar e mantém a fila de Reserva
│   ├── Exemplar.java, Emprestimo.java, Multa.java, Reserva.java
│   ├── EstadoConservacao.java, SituacaoExemplar.java (enums)
│   └── ParametrosEmprestimo.java (prazo, limite e multa num único ponto)
├── regras/                RegraEmprestimo (interface) e 3 implementações
├── servico/               Biblioteca (casos de uso), Acervo, CadastroMembros
├── excecao/               BibliotecaException e subclasses
├── ui/                    MenuConsole e DadosExemplo
└── util/                  Formatos (datas DD/MM/AAAA e reais)
```

## Como executar

### IntelliJ IDEA

1. `File > Open` na pasta do projeto (o IntelliJ reconhece o `pom.xml`).
2. Abra `src/main/java/br/edu/biblioteca/Main.java` e clique no ▶ (ou `Shift+F10`).
3. Para a verificação automática, rode `src/test/java/br/edu/biblioteca/VerificacaoRegrasNegocio.java` do mesmo jeito.

### Terminal

```bash
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out br.edu.biblioteca.Main
java -cp out br.edu.biblioteca.VerificacaoRegrasNegocio
```

No Windows (PowerShell): `javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName`

## Dados de exemplo

O programa abre com a bibliotecária **Marta Dias** (matrícula `B0001`) como operadora. A opção 12 troca o operador.

| Matrícula | Membro | Situação inicial |
|---|---|---|
| `2024001` | Ana Souza (Aluno) | 1 empréstimo no prazo |
| `2019777` | Carlos Lima (Professor) | no limite de 3, um deles com 6 dias de atraso (PAT-003) |
| `2023150` | Beatriz Rocha (Funcionário) | multa pendente de R$ 4,00 |
| `2025010` | Diego Alves (Aluno) | 1º da fila de reserva de "Padrões de Projeto" |

Exemplares `PAT-001` a `PAT-006`; `PAT-005` está danificado.

## Roteiro do bloco

| Etapa | Conteúdo |
|---|---|
| TP1 | Requisitos, casos de uso, ambiente e programa standalone |
| TP2 | Diagrama de classes, sequência e comunicação; implementação OO com herança, polimorfismo, exceções e coleções (esta entrega) |
| Etapas seguintes | Persistência, API REST com Spring Boot, autenticação |
