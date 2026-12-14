/*
 * Projeto de Bloco 26E4_5 · TP2 · Sistema de Gestão de Biblioteca Universitária
 * Aluno: Caio Mozeika
 */
package br.edu.biblioteca.dominio;

import java.math.BigDecimal;

/**
 * Ponto único de configuração das regras de negócio (RNF-17).
 */
public final class ParametrosEmprestimo {

    /** RN-01: prazo padrão de empréstimo, em dias corridos. */
    public static final int PRAZO_PADRAO_DIAS = 14;

    /** RN-03: limite de empréstimos simultâneos por membro. */
    public static final int LIMITE_EMPRESTIMOS_ATIVOS = 3;

    /** RN-02 e suposição S1: valor da multa por dia corrido de atraso. */
    public static final BigDecimal VALOR_MULTA_POR_DIA = new BigDecimal("2.00");

    private ParametrosEmprestimo() {
    }
}
