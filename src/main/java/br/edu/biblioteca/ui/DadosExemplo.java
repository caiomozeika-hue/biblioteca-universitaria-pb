/*
 * Projeto de Bloco 26E4_5 · TP2 · Sistema de Gestão de Biblioteca Universitária
 * Aluno: Caio Mozeika
 */
package br.edu.biblioteca.ui;

import br.edu.biblioteca.dominio.Aluno;
import br.edu.biblioteca.dominio.Bibliotecario;
import br.edu.biblioteca.dominio.EstadoConservacao;
import br.edu.biblioteca.dominio.Funcionario;
import br.edu.biblioteca.dominio.Professor;
import br.edu.biblioteca.excecao.BibliotecaException;
import br.edu.biblioteca.servico.Biblioteca;

import java.time.LocalDate;

/**
 * Carga inicial de dados fictícios para a demonstração. Passa pelos mesmos
 * casos de uso do sistema, então as regras também valem aqui.
 */
public final class DadosExemplo {

    public static final String MATRICULA_BIBLIOTECARIA = "B0001";

    private DadosExemplo() {
    }

    public static Bibliotecario popular(Biblioteca biblioteca) throws BibliotecaException {
        Bibliotecario marta = new Bibliotecario(MATRICULA_BIBLIOTECARIA, "Marta Dias");
        biblioteca.registrarAdministradorInicial(marta);

        biblioteca.cadastrarMembro(marta, new Aluno("2024001", "Ana Souza", "Análise e Desenvolvimento de Sistemas"));
        biblioteca.cadastrarMembro(marta, new Professor("2019777", "Carlos Lima", "Computação"));
        biblioteca.cadastrarMembro(marta, new Funcionario("2023150", "Beatriz Rocha", "Secretaria Acadêmica"));
        biblioteca.cadastrarMembro(marta, new Aluno("2025010", "Diego Alves", "Engenharia de Software"));

        biblioteca.cadastrarLivro(marta, "9780132350884", "Clean Code", "Robert C. Martin");
        biblioteca.cadastrarLivro(marta, "9788543024974", "Engenharia de Software", "Ian Sommerville");
        biblioteca.cadastrarLivro(marta, "9781118771334", "Estruturas de Dados e Algoritmos em Java", "Michael Goodrich");
        biblioteca.cadastrarLivro(marta, "9788573076103", "Padrões de Projeto", "Erich Gamma");

        biblioteca.cadastrarExemplar(marta, "9780132350884", "PAT-001", EstadoConservacao.BOM);
        biblioteca.cadastrarExemplar(marta, "9780132350884", "PAT-002", EstadoConservacao.BOM);
        biblioteca.cadastrarExemplar(marta, "9788543024974", "PAT-003", EstadoConservacao.REGULAR);
        biblioteca.cadastrarExemplar(marta, "9788543024974", "PAT-004", EstadoConservacao.BOM);
        biblioteca.cadastrarExemplar(marta, "9781118771334", "PAT-005", EstadoConservacao.DANIFICADO);
        biblioteca.cadastrarExemplar(marta, "9788573076103", "PAT-006", EstadoConservacao.BOM);

        LocalDate hoje = biblioteca.hoje();

        // Beatriz devolveu com 2 dias de atraso: fica com multa pendente de R$ 4,00.
        biblioteca.realizarEmprestimo(marta, "2023150", "PAT-001", hoje.minusDays(20));
        biblioteca.registrarDevolucao(marta, "PAT-001", hoje.minusDays(4), null);

        // Carlos no limite de 3 empréstimos, um deles atrasado.
        biblioteca.realizarEmprestimo(marta, "2019777", "PAT-003", hoje.minusDays(20));
        biblioteca.realizarEmprestimo(marta, "2019777", "PAT-006", hoje.minusDays(5));
        biblioteca.realizarEmprestimo(marta, "2019777", "PAT-004", hoje.minusDays(1));

        // Ana com 1 empréstimo dentro do prazo.
        biblioteca.realizarEmprestimo(marta, "2024001", "PAT-002", hoje.minusDays(3));

        // Diego na fila de "Padrões de Projeto" (único exemplar está com Carlos).
        biblioteca.reservarLivro("2025010", "9788573076103");

        return marta;
    }
}
