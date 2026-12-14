/*
 * Projeto de Bloco 26E4_5 · TP2 · Sistema de Gestão de Biblioteca Universitária
 * Aluno: Caio Mozeika
 */
package br.edu.biblioteca.dominio;

/**
 * Cópia física de um livro. Guarda o estado de conservação (RF-05) e a
 * situação de circulação (disponível, emprestado ou retido por reserva).
 */
public class Exemplar {

    private final String codigoPatrimonio;
    private final Livro livro;
    private EstadoConservacao estado;
    private SituacaoExemplar situacao = SituacaoExemplar.DISPONIVEL;
    private Membro retidoPara;

    /** Visibilidade de pacote: só o Livro cria exemplares (composição). */
    Exemplar(String codigoPatrimonio, Livro livro, EstadoConservacao estado) {
        this.codigoPatrimonio = Livro.exigirTexto(codigoPatrimonio, "código de patrimônio").toUpperCase();
        if (livro == null || estado == null) {
            throw new IllegalArgumentException("Exemplar precisa de livro e estado de conservação.");
        }
        this.livro = livro;
        this.estado = estado;
    }

    /** Disponível na prateleira para qualquer membro. */
    public boolean estaDisponivel() {
        return situacao == SituacaoExemplar.DISPONIVEL && estado.permiteEmprestimo();
    }

    /** RN-06 e RN-07: pode ser emprestado a este membro específico? */
    public boolean podeSerEmprestadoPara(Membro membro) {
        if (!estado.permiteEmprestimo()) {
            return false;
        }
        return situacao == SituacaoExemplar.DISPONIVEL
                || (situacao == SituacaoExemplar.RETIDO_RESERVA && membro.equals(retidoPara));
    }

    public void marcarEmprestado() {
        situacao = SituacaoExemplar.EMPRESTADO;
        retidoPara = null;
    }

    /** RN-07: na devolução, fica guardado para o primeiro da fila. */
    public void reterPara(Membro membro) {
        situacao = SituacaoExemplar.RETIDO_RESERVA;
        retidoPara = membro;
    }

    public void liberar() {
        situacao = SituacaoExemplar.DISPONIVEL;
        retidoPara = null;
    }

    public void atualizarEstado(EstadoConservacao novoEstado) {
        if (novoEstado == null) {
            throw new IllegalArgumentException("Estado de conservação obrigatório.");
        }
        this.estado = novoEstado;
    }

    public boolean estaRetidoPara(Membro membro) {
        return situacao == SituacaoExemplar.RETIDO_RESERVA && membro.equals(retidoPara);
    }

    public String getCodigoPatrimonio() {
        return codigoPatrimonio;
    }

    public Livro getLivro() {
        return livro;
    }

    public EstadoConservacao getEstado() {
        return estado;
    }

    public SituacaoExemplar getSituacao() {
        return situacao;
    }

    public Membro getRetidoPara() {
        return retidoPara;
    }

    @Override
    public String toString() {
        String texto = codigoPatrimonio + " | estado: " + estado.getDescricao() + " | " + situacao.getDescricao();
        if (retidoPara != null) {
            texto += " para " + retidoPara.getNome();
        }
        return texto;
    }
}
