/*
 * Projeto de Bloco 26E4_5 · TP2 · Sistema de Gestão de Biblioteca Universitária
 * Aluno: Caio Mozeika
 */
package br.edu.biblioteca.dominio;

public class Funcionario extends Membro {

    private final String setor;

    public Funcionario(String matricula, String nome, String setor) {
        super(matricula, nome);
        this.setor = Livro.exigirTexto(setor, "setor");
    }

    @Override
    public String getTipo() {
        return "Funcionário";
    }

    @Override
    public String descreverVinculo() {
        return "setor " + setor;
    }

    public String getSetor() {
        return setor;
    }
}
