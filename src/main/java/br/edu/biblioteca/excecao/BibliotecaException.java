/*
 * Projeto de Bloco 26E4_5 · TP2 · Sistema de Gestão de Biblioteca Universitária
 * Aluno: Caio Mozeika
 */
package br.edu.biblioteca.excecao;

/**
 * Raiz das exceções de negócio do sistema. É verificada (checked): quem chama
 * um caso de uso é obrigado pelo compilador a tratar a recusa.
 */
public abstract class BibliotecaException extends Exception {

    private static final long serialVersionUID = 1L;

    protected BibliotecaException(String mensagem) {
        super(mensagem);
    }
}
