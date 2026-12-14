/*
 * Projeto de Bloco 26E4_5 · TP2 · Sistema de Gestão de Biblioteca Universitária
 * Aluno: Caio Mozeika
 */
package br.edu.biblioteca.excecao;

/**
 * Operação recusada por uma regra de negócio. Carrega o código da regra
 * violada, para que a mensagem diga ao usuário qual foi (RNF-07).
 */
public class RegraNegocioException extends BibliotecaException {

    private static final long serialVersionUID = 1L;

    private final String codigoRegra;

    public RegraNegocioException(String codigoRegra, String mensagem) {
        super(mensagem);
        this.codigoRegra = codigoRegra;
    }

    public String getCodigoRegra() {
        return codigoRegra;
    }

    @Override
    public String getMessage() {
        return "[" + codigoRegra + "] " + super.getMessage();
    }
}
