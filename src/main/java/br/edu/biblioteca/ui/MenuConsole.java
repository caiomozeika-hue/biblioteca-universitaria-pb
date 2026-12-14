/*
 * Projeto de Bloco 26E4_5 · TP2 · Sistema de Gestão de Biblioteca Universitária
 * Aluno: Caio Mozeika
 */
package br.edu.biblioteca.ui;

import br.edu.biblioteca.dominio.Aluno;
import br.edu.biblioteca.dominio.Bibliotecario;
import br.edu.biblioteca.dominio.Emprestimo;
import br.edu.biblioteca.dominio.EstadoConservacao;
import br.edu.biblioteca.dominio.Exemplar;
import br.edu.biblioteca.dominio.Funcionario;
import br.edu.biblioteca.dominio.Livro;
import br.edu.biblioteca.dominio.Membro;
import br.edu.biblioteca.dominio.Multa;
import br.edu.biblioteca.dominio.Professor;
import br.edu.biblioteca.dominio.Reserva;
import br.edu.biblioteca.excecao.BibliotecaException;
import br.edu.biblioteca.excecao.OperacaoNaoPermitidaException;
import br.edu.biblioteca.excecao.RegistroNaoEncontradoException;
import br.edu.biblioteca.excecao.RegraNegocioException;
import br.edu.biblioteca.servico.Biblioteca;
import br.edu.biblioteca.servico.ResultadoDevolucao;
import br.edu.biblioteca.util.Formatos;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Interface de console. Só lê, chama a Biblioteca e mostra o resultado: não
 * contém regra de negócio. É aqui que as exceções viram mensagens ao usuário.
 */
public class MenuConsole {

    private static final String[] OPCOES = {
            "Sair",
            "Consultar acervo (UC-01)",
            "Realizar empréstimo (UC-02) [bibliotecário]",
            "Registrar devolução (UC-03) [bibliotecário]",
            "Reservar livro (UC-04)",
            "Cancelar reserva (UC-04 A3)",
            "Cadastrar livro (UC-05) [bibliotecário]",
            "Cadastrar exemplar (UC-05) [bibliotecário]",
            "Cadastrar membro (UC-06) [bibliotecário]",
            "Quitar multa (UC-07) [bibliotecário]",
            "Empréstimos em atraso (UC-09) [bibliotecário]",
            "Consultar membro (RF-09)",
            "Trocar operador (UC-08 simplificado)",
            "Listar membros"
    };

    private final Biblioteca biblioteca;
    private final Scanner entrada;
    private Membro operador;

    public MenuConsole(Biblioteca biblioteca, Scanner entrada, Membro operadorInicial) {
        this.biblioteca = biblioteca;
        this.entrada = entrada;
        this.operador = operadorInicial;
    }

    public void executar() {
        imprimirCabecalho();
        boolean continuar = true;
        while (continuar) {
            try {
                imprimirMenu();
                int opcao = lerInteiro("Opção: ");
                continuar = despachar(opcao);
            } catch (EntradaEncerradaException e) {
                continuar = false;
            } catch (RegraNegocioException e) {
                System.out.println("RECUSADO " + e.getMessage());
            } catch (OperacaoNaoPermitidaException e) {
                System.out.println("ACESSO NEGADO: " + e.getMessage() + " Use a opção 12 para trocar o operador.");
            } catch (BibliotecaException e) {
                System.out.println("ERRO: " + e.getMessage());
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("DADO INVÁLIDO: " + e.getMessage());
            }
            System.out.println();
        }
        System.out.println("Programa encerrado.");
    }

    private boolean despachar(int opcao) throws BibliotecaException {
        switch (opcao) {
            case 0 -> {
                return false;
            }
            case 1 -> consultarAcervo();
            case 2 -> realizarEmprestimo();
            case 3 -> registrarDevolucao();
            case 4 -> reservarLivro();
            case 5 -> cancelarReserva();
            case 6 -> cadastrarLivro();
            case 7 -> cadastrarExemplar();
            case 8 -> cadastrarMembro();
            case 9 -> quitarMulta();
            case 10 -> listarAtrasados();
            case 11 -> consultarMembro();
            case 12 -> trocarOperador();
            case 13 -> listarMembros();
            default -> System.out.println("Opção inválida. Escolha um número de 0 a " + (OPCOES.length - 1) + ".");
        }
        return true;
    }

    // ======================= Casos de uso =======================

    private void consultarAcervo() throws RegistroNaoEncontradoException {
        System.out.println("--- Consultar acervo ---");
        String termo = lerTexto("Termo (título, autor ou ISBN; Enter lista tudo): ");
        List<Livro> livros = biblioteca.consultarAcervo(termo);
        if (livros.isEmpty()) {
            System.out.println("Nenhum livro encontrado para o termo informado. Tente um termo mais curto.");
            return;
        }
        for (Livro livro : livros) {
            System.out.printf("%-42s | %-18s | ISBN %s | disponíveis: %d | emprestados: %d | fila: %d%n",
                    livro.getTitulo(), livro.getAutor(), livro.getIsbn(),
                    livro.contarDisponiveis(), livro.contarEmprestados(), livro.tamanhoFila());
        }
        String isbn = lerTexto("ISBN para ver os exemplares (Enter para voltar): ");
        if (!isbn.isBlank()) {
            Livro livro = biblioteca.buscarLivro(isbn);
            System.out.println("Exemplares de " + livro.getTitulo() + ":");
            for (Exemplar exemplar : livro.getExemplares()) {
                System.out.println("  " + exemplar);
            }
        }
    }

    private void realizarEmprestimo() throws BibliotecaException {
        System.out.println("--- Realizar empréstimo ---");
        String matricula = lerTexto("Matrícula do membro: ");
        String patrimonio = lerTexto("Código de patrimônio do exemplar: ");
        Emprestimo emprestimo = biblioteca.realizarEmprestimo(operador, matricula, patrimonio);
        Membro membro = emprestimo.getMembro();
        System.out.println("Empréstimo registrado.");
        System.out.println("  Membro:       " + membro.getNome() + " (" + membro.getTipo() + ")");
        System.out.println("  Exemplar:     " + emprestimo.getExemplar().getCodigoPatrimonio()
                + " · " + emprestimo.getExemplar().getLivro().getTitulo());
        System.out.println("  Retirada:     " + Formatos.data(emprestimo.getDataRetirada()));
        System.out.println("  Devolver até: " + Formatos.data(emprestimo.getPrazoDevolucao()));
        System.out.println("  Empréstimos ativos: " + membro.quantidadeEmprestimosAtivos() + "/" + membro.getLimiteEmprestimos());
    }

    private void registrarDevolucao() throws BibliotecaException {
        System.out.println("--- Registrar devolução ---");
        String patrimonio = lerTexto("Código de patrimônio do exemplar: ");
        LocalDate data = lerDataOpcional("Data da devolução DD/MM/AAAA (Enter = hoje): ");
        EstadoConservacao estado = null;
        String danificado = lerTexto("O exemplar voltou com alteração de estado? (s/N): ");
        if (danificado.equalsIgnoreCase("s")) {
            estado = EstadoConservacao.deTexto(lerTexto("Novo estado (bom, regular, danificado, extraviado): "));
        }
        ResultadoDevolucao resultado = biblioteca.registrarDevolucao(operador, patrimonio, data, estado);
        Emprestimo emprestimo = resultado.emprestimo();
        System.out.println("Devolução registrada em " + Formatos.data(emprestimo.getDataDevolucao())
                + " (prazo era " + Formatos.data(emprestimo.getPrazoDevolucao()) + ").");
        resultado.multa().ifPresentOrElse(
                multa -> System.out.println("  Atraso de " + multa.getDiasAtraso() + " dia(s). Multa gerada: "
                        + Formatos.moeda(multa.getValor()) + " (pendente para " + emprestimo.getMembro().getNome() + ")."),
                () -> System.out.println("  Dentro do prazo. Nenhuma multa."));
        resultado.membroNotificado().ifPresentOrElse(
                membro -> System.out.println("  Exemplar RETIDO por reserva. Notificação enviada a "
                        + membro.getNome() + ": exemplar disponível para retirada."),
                () -> System.out.println("  Situação do exemplar: " + emprestimo.getExemplar()));
    }

    private void reservarLivro() throws BibliotecaException {
        System.out.println("--- Reservar livro ---");
        String matricula = matriculaDoMembroAlvo();
        String isbn = lerTexto("ISBN do livro: ");
        Reserva reserva = biblioteca.reservarLivro(matricula, isbn);
        System.out.println("Reserva registrada para \"" + reserva.getLivro().getTitulo() + "\" em "
                + Formatos.data(reserva.getDataReserva()) + ". Posição na fila: "
                + reserva.getLivro().posicaoNaFila(reserva.getMembro()) + ".");
    }

    private void cancelarReserva() throws BibliotecaException {
        System.out.println("--- Cancelar reserva ---");
        String matricula = matriculaDoMembroAlvo();
        String isbn = lerTexto("ISBN do livro: ");
        biblioteca.cancelarReserva(matricula, isbn);
        System.out.println("Reserva cancelada.");
    }

    private void cadastrarLivro() throws BibliotecaException {
        System.out.println("--- Cadastrar livro ---");
        Livro livro = biblioteca.cadastrarLivro(operador, lerTexto("ISBN: "), lerTexto("Título: "), lerTexto("Autor: "));
        System.out.println("Livro cadastrado: " + livro);
    }

    private void cadastrarExemplar() throws BibliotecaException {
        System.out.println("--- Cadastrar exemplar ---");
        String isbn = lerTexto("ISBN do livro: ");
        String patrimonio = lerTexto("Código de patrimônio: ");
        EstadoConservacao estado = EstadoConservacao.deTexto(lerTexto("Estado (bom, regular, danificado, extraviado): "));
        Exemplar exemplar = biblioteca.cadastrarExemplar(operador, isbn, patrimonio, estado);
        System.out.println("Exemplar cadastrado: " + exemplar + " · " + exemplar.getLivro().getTitulo());
    }

    private void cadastrarMembro() throws BibliotecaException {
        System.out.println("--- Cadastrar membro ---");
        System.out.println("Tipo: 1 Aluno · 2 Professor · 3 Funcionário · 4 Bibliotecário");
        int tipo = lerInteiro("Tipo: ");
        String matricula = lerTexto("Matrícula: ");
        String nome = lerTexto("Nome: ");
        Membro novo = switch (tipo) {
            case 1 -> new Aluno(matricula, nome, lerTexto("Curso: "));
            case 2 -> new Professor(matricula, nome, lerTexto("Departamento: "));
            case 3 -> new Funcionario(matricula, nome, lerTexto("Setor: "));
            case 4 -> new Bibliotecario(matricula, nome);
            default -> throw new IllegalArgumentException("Tipo de membro inválido: " + tipo);
        };
        biblioteca.cadastrarMembro(operador, novo);
        System.out.println("Membro cadastrado: " + novo);
    }

    private void quitarMulta() throws BibliotecaException {
        System.out.println("--- Quitar multa ---");
        String matricula = lerTexto("Matrícula do membro: ");
        System.out.println("Multas quitadas: " + Formatos.moeda(biblioteca.quitarMultas(operador, matricula))
                + ". Membro liberado para novos empréstimos.");
    }

    private void listarAtrasados() throws BibliotecaException {
        System.out.println("--- Empréstimos em atraso ---");
        List<Emprestimo> atrasados = biblioteca.listarEmprestimosEmAtraso(operador);
        if (atrasados.isEmpty()) {
            System.out.println("Nenhum empréstimo em atraso.");
        }
        for (Emprestimo e : atrasados) {
            System.out.printf("%s | %-28s | %-15s | prazo %s | %d dia(s) de atraso%n",
                    e.getExemplar().getCodigoPatrimonio(), e.getExemplar().getLivro().getTitulo(),
                    e.getMembro().getNome(), Formatos.data(e.getPrazoDevolucao()),
                    e.calcularDiasAtraso(biblioteca.hoje()));
        }
    }

    private void consultarMembro() throws BibliotecaException {
        System.out.println("--- Consultar membro ---");
        String matricula = operador.podeAdministrar() ? lerTexto("Matrícula: ") : operador.getMatricula();
        Membro membro = biblioteca.consultarMembro(operador, matricula);
        System.out.println(membro);
        System.out.println("  Empréstimos ativos (" + membro.quantidadeEmprestimosAtivos() + "/" + membro.getLimiteEmprestimos() + "):");
        for (Emprestimo e : membro.getEmprestimosAtivos()) {
            System.out.println("    " + e.getExemplar().getCodigoPatrimonio() + " · " + e.getExemplar().getLivro().getTitulo()
                    + " · devolver até " + Formatos.data(e.getPrazoDevolucao()));
        }
        System.out.println("  Reservas:");
        for (Livro livro : biblioteca.listarLivrosReservadosPor(membro)) {
            System.out.println("    " + livro.getTitulo() + " · posição " + livro.posicaoNaFila(membro));
        }
        System.out.println("  Multas pendentes: " + Formatos.moeda(membro.totalMultasPendentes()));
        for (Multa multa : membro.listarMultasPendentes()) {
            System.out.println("    " + multa.getDiasAtraso() + " dia(s) · " + Formatos.moeda(multa.getValor())
                    + " · " + multa.getEmprestimo().getExemplar().getLivro().getTitulo());
        }
    }

    private void trocarOperador() throws RegistroNaoEncontradoException {
        operador = biblioteca.identificar(lerTexto("Matrícula do novo operador: "));
        System.out.println("Operador atual: " + operador.getNome() + " (" + operador.getTipo() + ")");
    }

    private void listarMembros() {
        System.out.println("--- Membros ---");
        for (Membro membro : biblioteca.listarMembros()) {
            System.out.printf("%s | ativos: %d | multa pendente: %s%n",
                    membro, membro.quantidadeEmprestimosAtivos(), Formatos.moeda(membro.totalMultasPendentes()));
        }
    }

    /** Bibliotecário pode agir por qualquer membro; o membro comum age por si. */
    private String matriculaDoMembroAlvo() {
        if (operador.podeAdministrar()) {
            return lerTexto("Matrícula do membro: ");
        }
        System.out.println("Membro: " + operador.getNome());
        return operador.getMatricula();
    }

    // ======================= Leitura robusta =======================

    private String lerTexto(String rotulo) {
        System.out.print(rotulo);
        try {
            return entrada.nextLine().trim();
        } catch (NoSuchElementException e) {
            throw new EntradaEncerradaException();
        }
    }

    private int lerInteiro(String rotulo) {
        while (true) {
            String texto = lerTexto(rotulo);
            try {
                return Integer.parseInt(texto);
            } catch (NumberFormatException e) {
                System.out.println("Digite um número inteiro.");
            }
        }
    }

    private LocalDate lerDataOpcional(String rotulo) {
        while (true) {
            String texto = lerTexto(rotulo);
            if (texto.isEmpty()) {
                return null;
            }
            try {
                return Formatos.lerData(texto);
            } catch (DateTimeParseException e) {
                System.out.println("Data inválida. Use o formato DD/MM/AAAA.");
            }
        }
    }

    private void imprimirCabecalho() {
        System.out.println("==================================================================");
        System.out.println("  Sistema de Gestão de Biblioteca Universitária · TP2 (orientado a objetos)");
        System.out.println("  Projeto de Bloco 26E4_5 · Caio Mozeika · Java 21");
        System.out.println("  Hoje: " + Formatos.data(biblioteca.hoje()));
        System.out.println("==================================================================");
    }

    private void imprimirMenu() {
        System.out.println("Operador: " + operador.getNome() + " (" + operador.getTipo() + ")");
        for (int i = 1; i < OPCOES.length; i++) {
            System.out.printf("%2d - %s%n", i, OPCOES[i]);
        }
        System.out.printf("%2d - %s%n", 0, OPCOES[0]);
    }

    /** Fim da entrada padrão (Ctrl+D / Ctrl+Z): encerra o programa sem stack trace. */
    private static class EntradaEncerradaException extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }
}
