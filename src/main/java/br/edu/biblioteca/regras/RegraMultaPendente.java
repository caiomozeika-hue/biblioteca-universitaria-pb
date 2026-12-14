/*
 * Projeto de Bloco 26E4_5 · TP2 · Sistema de Gestão de Biblioteca Universitária
 * Aluno: Caio Mozeika
 */
package br.edu.biblioteca.regras;

import br.edu.biblioteca.dominio.Exemplar;
import br.edu.biblioteca.dominio.Membro;
import br.edu.biblioteca.excecao.RegraNegocioException;
import br.edu.biblioteca.util.Formatos;

/** RN-05 / RF-17 (UC-02 A2). */
public class RegraMultaPendente implements RegraEmprestimo {

    @Override
    public void verificar(Membro membro, Exemplar exemplar) throws RegraNegocioException {
        if (membro.possuiMultaPendente()) {
            throw new RegraNegocioException("RN-05", "Empréstimo bloqueado: multa pendente de "
                    + Formatos.moeda(membro.totalMultasPendentes()) + ".");
        }
    }
}
