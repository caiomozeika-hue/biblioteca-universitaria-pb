/*
 * Projeto de Bloco 26E4_5 · TP2 · Sistema de Gestão de Biblioteca Universitária
 * Aluno: Caio Mozeika
 */
package br.edu.biblioteca.excecao;

/** Membro, livro ou exemplar inexistente (UC-02 A4, UC-03 A3). */
public class RegistroNaoEncontradoException extends BibliotecaException {

    private static final long serialVersionUID = 1L;

    public RegistroNaoEncontradoException(String entidade, String chave) {
        super(entidade + " não encontrado: " + chave);
    }
}
