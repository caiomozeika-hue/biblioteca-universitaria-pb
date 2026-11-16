# Configuração do Ambiente — Trilha Java

**Aluno:** Caio Mozeika
**Disciplina:** 26E4_5 — Projeto de Bloco

## 1. Componentes instalados

| Componente | Versão | Fonte |
|---|---|---|
| JDK | 21 (LTS) — Eclipse Temurin | https://adoptium.net/temurin/releases/?version=21 |
| IDE | IntelliJ IDEA Community Edition | https://www.jetbrains.com/idea/download/ |
| Build | Maven (embutido no IntelliJ) | — |
| Versionamento | Git | https://git-scm.com/downloads |

## 2. Passos realizados

1. Download e instalação do JDK 21 (Temurin), marcando a opção de definir `JAVA_HOME` e adicionar ao `PATH`.
2. Verificação no terminal:
   ```
   java -version
   javac -version
   ```
   Ambos devem exibir `21.x`.
3. Download e instalação do IntelliJ IDEA Community Edition.
4. Abertura do projeto pela pasta raiz (`File > Open`). O IntelliJ detecta o `pom.xml` e configura o projeto Maven.
5. Em `File > Project Structure > Project`, confirmação de que o SDK aponta para o JDK 21 e o nível de linguagem é 21.
6. Em `File > Settings > Editor > File Encodings`, confirmação de UTF-8 para projeto e arquivos.
7. Execução de `Main.java` pelo botão ▶. O menu do programa aparece no console da IDE.

## 3. Validação

Programa compilado e executado com sucesso no ambiente configurado. Evidência: captura de tela do console do IntelliJ exibindo o cabeçalho do programa e o menu (ver vídeo de demonstração).

## 4. Observações

- A trilha Java foi escolhida pela ampla documentação, pela compatibilidade direta com Spring Boot nas etapas finais e pela leveza do IntelliJ Community.
- O projeto não usa nenhuma dependência externa nesta etapa (RNF-05); o `pom.xml` serve apenas para fixar Java 21 e UTF-8 e facilitar a abertura na IDE.
