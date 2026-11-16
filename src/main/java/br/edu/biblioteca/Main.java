package br.edu.biblioteca;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Scanner;

/**
 * Sistema de Gestão de Biblioteca Universitária — TP1
 * Programa standalone inicial (sem orientação a objetos).
 *
 * Objetivo deste esboço: exercitar tipos primitivos, operadores e controle
 * de fluxo aplicando as regras de negócio de referência do domínio:
 *   RN-01  prazo padrão de empréstimo de 14 dias
 *   RN-02  multa por atraso cobrada por dia corrido
 *   RN-03  máximo de 3 empréstimos simultâneos por membro
 *   RN-04  reserva só é permitida quando todos os exemplares estão emprestados
 *
 * As entidades ainda não são classes: nesta etapa elas são representadas por
 * vetores paralelos. A modelagem orientada a objetos fica para o TP2.
 */
public class Main {

    // ---- Parâmetros de negócio (RNF-17: um único ponto de configuração) ----
    static final int PRAZO_EMPRESTIMO_DIAS = 14;
    static final int LIMITE_EMPRESTIMOS_ATIVOS = 3;
    static final double VALOR_MULTA_POR_DIA = 2.00;

    static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // ---- "Tabelas" em memória: vetores paralelos indexados pela mesma posição ----
    // Livros
    static String[] livroTitulo = {"Clean Code", "Engenharia de Software", "Estruturas de Dados em Java"};
    static String[] livroAutor  = {"Robert C. Martin", "Ian Sommerville", "Michael Goodrich"};
    static String[] livroIsbn   = {"9780132350884", "9788543024974", "9781118771334"};

    // Exemplares (cada exemplar aponta para o índice do livro)
    static String[]  exemplarPatrimonio = {"PAT-001", "PAT-002", "PAT-003", "PAT-004", "PAT-005"};
    static int[]     exemplarLivro      = {0, 0, 1, 1, 2};
    static char[]    exemplarEstado     = {'B', 'B', 'R', 'B', 'D'}; // B=bom, R=regular, D=danificado, E=extraviado
    static boolean[] exemplarEmprestado = {false, true, true, false, false};

    // Membros
    static String[] membroNome      = {"Ana Souza", "Carlos Lima", "Beatriz Rocha"};
    static String[] membroMatricula = {"2024001", "2019777", "2023150"};
    static char[]   membroTipo      = {'A', 'P', 'F'};              // A=aluno, P=professor, F=funcionário
    static int[]    membroEmprestimosAtivos = {1, 3, 0};
    static double[] membroMultaPendente     = {0.0, 0.0, 4.0};

    public static void main(String[] args) {
        Scanner entrada = new Scanner(System.in);
        boolean continuar = true;

        imprimirCabecalho();

        while (continuar) {
            imprimirMenu();
            int opcao = lerInteiro(entrada, "Opção: ");

            switch (opcao) {
                case 1 -> listarAcervo();
                case 2 -> simularEmprestimo(entrada);
                case 3 -> simularDevolucao(entrada);
                case 4 -> simularReserva(entrada);
                case 5 -> listarMembros();
                case 0 -> continuar = false;
                default -> System.out.println("Opção inválida. Tente novamente.");
            }
            System.out.println();
        }

        System.out.println("Programa encerrado.");
        entrada.close();
    }

    // ======================= Opções do menu =======================

    static void listarAcervo() {
        System.out.println("--- Acervo ---");
        for (int i = 0; i < livroTitulo.length; i++) {
            int disponiveis = 0;
            int emprestados = 0;
            for (int j = 0; j < exemplarPatrimonio.length; j++) {
                if (exemplarLivro[j] != i) {
                    continue;
                }
                if (exemplarEmprestado[j]) {
                    emprestados++;
                } else if (exemplarEstado[j] == 'B' || exemplarEstado[j] == 'R') {
                    disponiveis++;
                }
            }
            System.out.printf("[%d] %-30s | %-18s | ISBN %s | disponíveis: %d | emprestados: %d%n",
                    i, livroTitulo[i], livroAutor[i], livroIsbn[i], disponiveis, emprestados);
        }
        System.out.println();
        System.out.println("--- Exemplares ---");
        for (int j = 0; j < exemplarPatrimonio.length; j++) {
            String situacao = exemplarEmprestado[j] ? "EMPRESTADO" : "na prateleira";
            System.out.printf("%s | %-30s | estado: %-10s | %s%n",
                    exemplarPatrimonio[j], livroTitulo[exemplarLivro[j]],
                    descreverEstado(exemplarEstado[j]), situacao);
        }
    }

    static void listarMembros() {
        System.out.println("--- Membros ---");
        for (int i = 0; i < membroNome.length; i++) {
            System.out.printf("%s | %-15s | %-12s | empréstimos ativos: %d | multa pendente: R$ %.2f%n",
                    membroMatricula[i], membroNome[i], descreverTipo(membroTipo[i]),
                    membroEmprestimosAtivos[i], membroMultaPendente[i]);
        }
    }

    /** UC-02 — Realizar empréstimo (RN-01, RN-03, RN-05, RN-06). */
    static void simularEmprestimo(Scanner entrada) {
        System.out.println("--- Empréstimo ---");
        System.out.print("Matrícula do membro: ");
        String matricula = entrada.nextLine().trim();
        int m = localizarMembro(matricula);
        if (m < 0) {
            System.out.println("Recusado: membro não encontrado.");
            return;
        }

        System.out.print("Código de patrimônio do exemplar: ");
        String patrimonio = entrada.nextLine().trim().toUpperCase();
        int e = localizarExemplar(patrimonio);
        if (e < 0) {
            System.out.println("Recusado: exemplar não encontrado.");
            return;
        }

        // RN-03: limite de empréstimos simultâneos
        if (membroEmprestimosAtivos[m] >= LIMITE_EMPRESTIMOS_ATIVOS) {
            System.out.println("Recusado: limite de " + LIMITE_EMPRESTIMOS_ATIVOS
                    + " empréstimos simultâneos atingido. Devolva um exemplar para continuar.");
            return;
        }

        // RN-05 (suposição): multa pendente bloqueia novo empréstimo
        if (membroMultaPendente[m] > 0) {
            System.out.printf("Recusado: multa pendente de R$ %.2f.%n", membroMultaPendente[m]);
            return;
        }

        // RN-06 (suposição): estado de conservação
        if (exemplarEstado[e] == 'D' || exemplarEstado[e] == 'E') {
            System.out.println("Recusado: exemplar " + descreverEstado(exemplarEstado[e]) + ".");
            return;
        }

        // Exemplar já emprestado
        if (exemplarEmprestado[e]) {
            System.out.println("Recusado: exemplar já está emprestado.");
            return;
        }

        // RN-01: prazo = retirada + 14 dias
        LocalDate retirada = LocalDate.now();
        LocalDate prazo = retirada.plusDays(PRAZO_EMPRESTIMO_DIAS);

        exemplarEmprestado[e] = true;
        membroEmprestimosAtivos[m]++;

        System.out.println("Empréstimo registrado.");
        System.out.println("  Membro:    " + membroNome[m] + " (" + descreverTipo(membroTipo[m]) + ")");
        System.out.println("  Exemplar:  " + exemplarPatrimonio[e] + " — " + livroTitulo[exemplarLivro[e]]);
        System.out.println("  Retirada:  " + retirada.format(FORMATO_DATA));
        System.out.println("  Devolver até: " + prazo.format(FORMATO_DATA));
        System.out.println("  Empréstimos ativos do membro: " + membroEmprestimosAtivos[m] + "/" + LIMITE_EMPRESTIMOS_ATIVOS);
    }

    /** UC-03 — Registrar devolução (RN-02). */
    static void simularDevolucao(Scanner entrada) {
        System.out.println("--- Devolução ---");
        System.out.print("Matrícula do membro: ");
        String matricula = entrada.nextLine().trim();
        int m = localizarMembro(matricula);
        if (m < 0) {
            System.out.println("Recusado: membro não encontrado.");
            return;
        }

        System.out.print("Código de patrimônio do exemplar: ");
        String patrimonio = entrada.nextLine().trim().toUpperCase();
        int e = localizarExemplar(patrimonio);
        if (e < 0) {
            System.out.println("Recusado: exemplar não encontrado.");
            return;
        }
        if (!exemplarEmprestado[e]) {
            System.out.println("Recusado: este exemplar não possui empréstimo ativo.");
            return;
        }

        LocalDate prazo = lerData(entrada, "Prazo de devolução registrado (DD/MM/AAAA): ");
        LocalDate devolucao = lerData(entrada, "Data da devolução (DD/MM/AAAA): ");

        long diasAtraso = ChronoUnit.DAYS.between(prazo, devolucao);
        double multa = 0.0;

        if (diasAtraso > 0) {
            multa = diasAtraso * VALOR_MULTA_POR_DIA;          // RN-02
            membroMultaPendente[m] += multa;
            System.out.printf("Devolução com atraso de %d dia(s). Multa gerada: R$ %.2f.%n", diasAtraso, multa);
        } else {
            System.out.println("Devolução dentro do prazo. Nenhuma multa.");
        }

        exemplarEmprestado[e] = false;
        if (membroEmprestimosAtivos[m] > 0) {
            membroEmprestimosAtivos[m]--;
        }

        System.out.println("  Exemplar " + exemplarPatrimonio[e] + " devolvido em " + devolucao.format(FORMATO_DATA));
        System.out.printf("  Multa pendente total do membro: R$ %.2f%n", membroMultaPendente[m]);
    }

    /** UC-04 — Reservar livro (RN-04). */
    static void simularReserva(Scanner entrada) {
        System.out.println("--- Reserva ---");
        int indiceLivro = lerInteiro(entrada, "Índice do livro (ver opção 1): ");
        if (indiceLivro < 0 || indiceLivro >= livroTitulo.length) {
            System.out.println("Recusado: livro não encontrado.");
            return;
        }

        int totalExemplares = 0;
        int exemplaresDisponiveis = 0;
        int exemplaresEmprestados = 0;
        for (int j = 0; j < exemplarPatrimonio.length; j++) {
            if (exemplarLivro[j] != indiceLivro) {
                continue;
            }
            totalExemplares++;
            boolean emprestavel = exemplarEstado[j] == 'B' || exemplarEstado[j] == 'R';
            if (exemplarEmprestado[j]) {
                exemplaresEmprestados++;
            } else if (emprestavel) {
                exemplaresDisponiveis++;
            }
        }

        if (totalExemplares == 0) {
            System.out.println("Recusado: o livro não possui exemplares cadastrados.");
        } else if (exemplaresEmprestados == 0) {
            // RN-04: sem exemplar emprestado não há o que esperar (todos indisponíveis por conservação)
            System.out.println("Recusado: nenhum exemplar está emprestado; os existentes estão indisponíveis por conservação.");
        } else if (exemplaresDisponiveis > 0) {
            // RN-04: só reserva quando todos estão emprestados
            System.out.println("Recusado: há " + exemplaresDisponiveis
                    + " exemplar(es) disponível(is). Solicite o empréstimo diretamente.");
        } else {
            System.out.println("Reserva registrada para \"" + livroTitulo[indiceLivro] + "\" em "
                    + LocalDate.now().format(FORMATO_DATA) + ".");
            System.out.println("  Você será avisado quando um exemplar for devolvido.");
        }
    }

    // ======================= Funções auxiliares =======================

    static int localizarMembro(String matricula) {
        int i = 0;
        while (i < membroMatricula.length) {
            if (membroMatricula[i].equals(matricula)) {
                return i;
            }
            i++;
        }
        return -1;
    }

    static int localizarExemplar(String patrimonio) {
        for (int i = 0; i < exemplarPatrimonio.length; i++) {
            if (exemplarPatrimonio[i].equals(patrimonio)) {
                return i;
            }
        }
        return -1;
    }

    static String descreverEstado(char estado) {
        return switch (estado) {
            case 'B' -> "bom";
            case 'R' -> "regular";
            case 'D' -> "danificado";
            case 'E' -> "extraviado";
            default -> "desconhecido";
        };
    }

    static String descreverTipo(char tipo) {
        return switch (tipo) {
            case 'A' -> "aluno";
            case 'P' -> "professor";
            case 'F' -> "funcionário";
            default -> "desconhecido";
        };
    }

    static int lerInteiro(Scanner entrada, String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String texto = entrada.nextLine().trim();
            try {
                return Integer.parseInt(texto);
            } catch (NumberFormatException ex) {
                System.out.println("Digite um número inteiro.");
            }
        }
    }

    static LocalDate lerData(Scanner entrada, String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String texto = entrada.nextLine().trim();
            try {
                return LocalDate.parse(texto, FORMATO_DATA);
            } catch (Exception ex) {
                System.out.println("Data inválida. Use o formato DD/MM/AAAA.");
            }
        }
    }

    static void imprimirCabecalho() {
        System.out.println("==========================================================");
        System.out.println("  Sistema de Gestão de Biblioteca Universitária — TP1");
        System.out.println("  Programa standalone inicial (Java 21)");
        System.out.println("  Hoje: " + LocalDate.now().format(FORMATO_DATA));
        System.out.println("==========================================================");
        System.out.println();
    }

    static void imprimirMenu() {
        System.out.println("1 - Listar acervo");
        System.out.println("2 - Simular empréstimo");
        System.out.println("3 - Simular devolução");
        System.out.println("4 - Simular reserva");
        System.out.println("5 - Listar membros");
        System.out.println("0 - Sair");
    }
}
