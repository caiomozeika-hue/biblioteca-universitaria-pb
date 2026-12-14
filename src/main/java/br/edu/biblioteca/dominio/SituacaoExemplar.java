/*
 * Projeto de Bloco 26E4_5 · TP2 · Sistema de Gestão de Biblioteca Universitária
 * Aluno: Caio Mozeika
 */
package br.edu.biblioteca.dominio;

/**
 * Situação de circulação de um exemplar, independente do estado de conservação.
 */
public enum SituacaoExemplar {
    DISPONIVEL("disponível"),
    EMPRESTADO("emprestado"),
    RETIDO_RESERVA("retido por reserva");

    private final String descricao;

    SituacaoExemplar(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
