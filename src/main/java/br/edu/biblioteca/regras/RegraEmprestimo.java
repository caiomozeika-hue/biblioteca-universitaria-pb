/*
 * Projeto de Bloco 26E4_5 · TP2 · Sistema de Gestão de Biblioteca Universitária
 * Aluno: Caio Mozeika
 */
package br.edu.biblioteca.regras;

import br.edu.biblioteca.dominio.Exemplar;
import br.edu.biblioteca.dominio.Membro;
import br.edu.biblioteca.excecao.RegraNegocioException;

/**
 * Uma regra do caso de uso incluído "Verificar regras de empréstimo".
 * A Biblioteca percorre a lista de regras sem saber qual é qual (polimorfismo):
 * uma regra nova entra sem alterar o fluxo do empréstimo.
 */
public interface RegraEmprestimo {

    void verificar(Membro membro, Exemplar exemplar) throws RegraNegocioException;
}
