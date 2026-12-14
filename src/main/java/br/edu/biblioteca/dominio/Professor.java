/*
 * Projeto de Bloco 26E4_5 · TP2 · Sistema de Gestão de Biblioteca Universitária
 * Aluno: Caio Mozeika
 */
package br.edu.biblioteca.dominio;

public class Professor extends Membro {

    private final String departamento;

    public Professor(String matricula, String nome, String departamento) {
        super(matricula, nome);
        this.departamento = Livro.exigirTexto(departamento, "departamento");
    }

    @Override
    public String getTipo() {
        return "Professor";
    }

    @Override
    public String descreverVinculo() {
        return "departamento " + departamento;
    }

    public String getDepartamento() {
        return departamento;
    }
}
