/*
 * Projeto de Bloco 26E4_5 · TP2 · Sistema de Gestão de Biblioteca Universitária
 * Aluno: Caio Mozeika
 */
package br.edu.biblioteca.excecao;

/** Operação administrativa tentada por quem não é Bibliotecário (RNF-14). */
public class OperacaoNaoPermitidaException extends BibliotecaException {

    private static final long serialVersionUID = 1L;

    public OperacaoNaoPermitidaException(String operacao) {
        super("Operação \"" + operacao + "\" exclusiva do Bibliotecário.");
    }
}
