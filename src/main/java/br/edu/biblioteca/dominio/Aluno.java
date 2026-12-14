/*
 * Projeto de Bloco 26E4_5 · TP2 · Sistema de Gestão de Biblioteca Universitária
 * Aluno: Caio Mozeika
 */
package br.edu.biblioteca.dominio;

public class Aluno extends Membro {

    private final String curso;

    public Aluno(String matricula, String nome, String curso) {
        super(matricula, nome);
        this.curso = Livro.exigirTexto(curso, "curso");
    }

    @Override
    public String getTipo() {
        return "Aluno";
    }

    @Override
    public String descreverVinculo() {
        return "curso " + curso;
    }

    public String getCurso() {
        return curso;
    }
}
