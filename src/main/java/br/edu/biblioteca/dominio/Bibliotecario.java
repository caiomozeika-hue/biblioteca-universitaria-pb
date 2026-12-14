/*
 * Projeto de Bloco 26E4_5 · TP2 · Sistema de Gestão de Biblioteca Universitária
 * Aluno: Caio Mozeika
 */
package br.edu.biblioteca.dominio;

/**
 * Funcionário lotado na biblioteca. Herda tudo de Membro (pode tomar livros
 * emprestados, suposição S9) e libera as operações administrativas.
 */
public class Bibliotecario extends Funcionario {

    public Bibliotecario(String matricula, String nome) {
        super(matricula, nome, "Biblioteca");
    }

    @Override
    public String getTipo() {
        return "Bibliotecário";
    }

    @Override
    public boolean podeAdministrar() {
        return true;
    }
}
