/*
 * Projeto de Bloco 26E4_5 · TP2 · Sistema de Gestão de Biblioteca Universitária
 * Aluno: Caio Mozeika
 */
package br.edu.biblioteca.excecao;

/** ISBN, patrimônio ou matrícula repetidos (RF-02, RF-04, RF-08). */
public class RegistroDuplicadoException extends BibliotecaException {

    private static final long serialVersionUID = 1L;

    public RegistroDuplicadoException(String entidade, String chave) {
        super("Já existe " + entidade + " com o identificador " + chave + ".");
    }
}
