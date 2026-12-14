/*
 * Projeto de Bloco 26E4_5 · TP2 · Sistema de Gestão de Biblioteca Universitária
 * Aluno: Caio Mozeika
 */
package br.edu.biblioteca.dominio;

/**
 * Estado físico de um exemplar (suposição S8). Danificado e extraviado
 * impedem o empréstimo (RN-06).
 */
public enum EstadoConservacao {
    BOM("bom", true),
    REGULAR("regular", true),
    DANIFICADO("danificado", false),
    EXTRAVIADO("extraviado", false);

    private final String descricao;
    private final boolean permiteEmprestimo;

    EstadoConservacao(String descricao, boolean permiteEmprestimo) {
        this.descricao = descricao;
        this.permiteEmprestimo = permiteEmprestimo;
    }

    public boolean permiteEmprestimo() {
        return permiteEmprestimo;
    }

    public String getDescricao() {
        return descricao;
    }

    /**
     * Converte o texto digitado pelo usuário (ex.: "bom", "Danificado") no enum.
     *
     * @throws IllegalArgumentException se o texto não corresponder a nenhum estado
     */
    public static EstadoConservacao deTexto(String texto) {
        if (texto != null) {
            String normalizado = texto.trim();
            for (EstadoConservacao estado : values()) {
                if (estado.descricao.equalsIgnoreCase(normalizado) || estado.name().equalsIgnoreCase(normalizado)) {
                    return estado;
                }
            }
        }
        throw new IllegalArgumentException("Estado de conservação inválido: \"" + texto
                + "\". Use bom, regular, danificado ou extraviado.");
    }
}
