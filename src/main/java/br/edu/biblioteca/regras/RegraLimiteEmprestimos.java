/*
 * Projeto de Bloco 26E4_5 · TP2 · Sistema de Gestão de Biblioteca Universitária
 * Aluno: Caio Mozeika
 */
package br.edu.biblioteca.regras;

import br.edu.biblioteca.dominio.Exemplar;
import br.edu.biblioteca.dominio.Membro;
import br.edu.biblioteca.excecao.RegraNegocioException;

/** RN-03 / RF-15 (UC-02 A1). */
public class RegraLimiteEmprestimos implements RegraEmprestimo {

    @Override
    public void verificar(Membro membro, Exemplar exemplar) throws RegraNegocioException {
        if (membro.atingiuLimiteEmprestimos()) {
            throw new RegraNegocioException("RN-03", "Limite de " + membro.getLimiteEmprestimos()
                    + " empréstimos simultâneos atingido. Devolva um exemplar para realizar um novo empréstimo.");
        }
    }
}
