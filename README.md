# Sistema de Gestão de Biblioteca Universitária

**Aluno:** Caio Mozeika
**Disciplina:** 26E4_5 — Projeto de Bloco
**Trilha:** Java 21 (LTS) + IntelliJ IDEA Community Edition

Projeto desenvolvido ao longo do bloco, do TP1 até a Apresentação Final. O sistema gerencia o acervo de uma biblioteca (livros e exemplares), os membros (alunos, professores e funcionários) e o ciclo de empréstimo, devolução, reserva e multa por atraso.

## Entrega atual: TP1

- `docs/01-requisitos.md` — requisitos funcionais (RF) e não funcionais (RNF), regras de negócio (RN) e matriz de rastreabilidade
- `docs/02-casos-de-uso.md` — atores, diagrama e casos de uso detalhados (fluxo principal + alternativos)
- `docs/03-justificativa-de-escopo.md` — recorte do TP1, o que ficou para depois e suposições feitas
- `docs/04-ambiente.md` — configuração do ambiente de desenvolvimento
- `docs/diagrama-casos-de-uso.puml` — fonte PlantUML do diagrama (`.png` e `.svg` gerados a partir dela)
- `docs/TP1-documento.pdf` — PDF consolidado enviado no Moodle
- `src/main/java/br/edu/biblioteca/Main.java` — programa standalone inicial (sem orientação a objetos)

## Como executar

### Pelo IntelliJ IDEA

1. `File > Open` e selecione a pasta do projeto (o IntelliJ reconhece o `pom.xml`).
2. Abra `src/main/java/br/edu/biblioteca/Main.java`.
3. Clique no botão verde ▶ ao lado de `public static void main` (ou `Shift+F10`).

### Pelo terminal

```bash
javac -encoding UTF-8 -d out src/main/java/br/edu/biblioteca/Main.java
java -Dfile.encoding=UTF-8 -cp out br.edu.biblioteca.Main
```

## O que o programa faz

Menu em console que simula as quatro regras de negócio de referência com dados fixos em memória:

| Opção | Regra exercitada |
|---|---|
| Listar acervo / membros | Visualização dos dados de exemplo |
| Simular empréstimo | RN-01 (prazo de 14 dias), RN-03 (limite de 3 empréstimos), bloqueio por multa e por estado de conservação |
| Simular devolução | RN-02 (multa por dia corrido de atraso) |
| Simular reserva | RN-04 (reserva só quando todos os exemplares estão emprestados) |

Dados de teste úteis: matrículas `2024001` (1 empréstimo ativo), `2019777` (já no limite de 3) e `2023150` (multa pendente); exemplares `PAT-001` a `PAT-005`.

## Roteiro do bloco

| Etapa | Conteúdo |
|---|---|
| TP1 | Requisitos, casos de uso, ambiente e programa standalone (esta entrega) |
| TP2 | Modelagem orientada a objetos (diagrama de classes) e implementação do domínio |
| Etapas seguintes | Persistência, API REST com Spring Boot, autenticação |
| Apresentação final | Serviço web completo |
