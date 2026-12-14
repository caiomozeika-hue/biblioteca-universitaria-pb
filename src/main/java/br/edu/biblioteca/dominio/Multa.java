/*
 * Projeto de Bloco 26E4_5 · TP2 · Sistema de Gestão de Biblioteca Universitária
 * Aluno: Caio Mozeika
 */
package br.edu.biblioteca.dominio;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Multa por atraso: dias corridos × valor diário (RN-02, RF-21). Fica pendente
 * até a quitação (RF-22, RF-24).
 */
public class Multa {

    private final Emprestimo emprestimo;
    private final long diasAtraso;
    private final BigDecimal valor;
    private LocalDate dataQuitacao;

    Multa(Emprestimo emprestimo, long diasAtraso) {
        if (diasAtraso <= 0) {
            throw new IllegalArgumentException("Multa só existe com atraso maior que zero.");
        }
        this.emprestimo = emprestimo;
        this.diasAtraso = diasAtraso;
        this.valor = ParametrosEmprestimo.VALOR_MULTA_POR_DIA.multiply(BigDecimal.valueOf(diasAtraso));
    }

    public void quitar(LocalDate data) {
        if (isQuitada()) {
            throw new IllegalStateException("Esta multa já foi quitada.");
        }
        this.dataQuitacao = data;
    }

    public boolean isQuitada() {
        return dataQuitacao != null;
    }

    public Emprestimo getEmprestimo() {
        return emprestimo;
    }

    public long getDiasAtraso() {
        return diasAtraso;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public LocalDate getDataQuitacao() {
        return dataQuitacao;
    }
}
