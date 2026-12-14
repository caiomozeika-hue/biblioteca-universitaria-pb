/*
 * Projeto de Bloco 26E4_5 · TP2 · Sistema de Gestão de Biblioteca Universitária
 * Aluno: Caio Mozeika
 */
package br.edu.biblioteca.regras;

import br.edu.biblioteca.dominio.Exemplar;
import br.edu.biblioteca.dominio.Membro;
import br.edu.biblioteca.dominio.SituacaoExemplar;
import br.edu.biblioteca.excecao.RegraNegocioException;

import java.util.List;
import java.util.stream.Collectors;

/** RF-16, RN-06 e RN-07 (UC-02 A3). */
public class RegraExemplarDisponivel implements RegraEmprestimo {

    @Override
    public void verificar(Membro membro, Exemplar exemplar) throws RegraNegocioException {
        if (exemplar.podeSerEmprestadoPara(membro)) {
            return;
        }
        String codigo;
        String motivo;
        if (!exemplar.getEstado().permiteEmprestimo()) {
            codigo = "RN-06";
            motivo = "Exemplar " + exemplar.getCodigoPatrimonio() + " está " + exemplar.getEstado().getDescricao() + ".";
        } else if (exemplar.getSituacao() == SituacaoExemplar.RETIDO_RESERVA) {
            codigo = "RN-07";
            motivo = "Exemplar " + exemplar.getCodigoPatrimonio() + " está retido por reserva para outro membro.";
        } else {
            codigo = "RF-16";
            motivo = "Exemplar " + exemplar.getCodigoPatrimonio() + " já está emprestado.";
        }
        throw new RegraNegocioException(codigo, motivo + " " + sugerirAlternativa(exemplar));
    }

    private String sugerirAlternativa(Exemplar exemplar) {
        List<Exemplar> outros = exemplar.getLivro().listarExemplaresDisponiveis();
        if (outros.isEmpty()) {
            return "Nenhum outro exemplar disponível: o membro pode reservar o livro (UC-04).";
        }
        return "Exemplares disponíveis do mesmo livro: "
                + outros.stream().map(Exemplar::getCodigoPatrimonio).collect(Collectors.joining(", ")) + ".";
    }
}
