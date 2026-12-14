/*
 * Projeto de Bloco 26E4_5 · TP2 · Sistema de Gestão de Biblioteca Universitária
 * Aluno: Caio Mozeika
 */
package br.edu.biblioteca.dominio;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

/**
 * Vínculo de um exemplar a um membro por um período (RF-13).
 */
public final class Emprestimo {

    private static int proximoId = 1;

    private final int id;
    private final Exemplar exemplar;
    private final Membro membro;
    private final LocalDate dataRetirada;
    private final LocalDate prazoDevolucao;
    private LocalDate dataDevolucao;
    private Multa multa;

    /**
     * Cria o empréstimo, calcula o prazo (RN-01) e atualiza membro e exemplar.
     * As regras de negócio já foram verificadas antes, pelas RegraEmprestimo.
     */
    public Emprestimo(Exemplar exemplar, Membro membro, LocalDate dataRetirada) {
        if (exemplar == null || membro == null || dataRetirada == null) {
            throw new IllegalArgumentException("Empréstimo precisa de exemplar, membro e data de retirada.");
        }
        this.id = proximoId++;
        this.exemplar = exemplar;
        this.membro = membro;
        this.dataRetirada = dataRetirada;
        this.prazoDevolucao = dataRetirada.plusDays(membro.getPrazoEmprestimoDias());
        exemplar.marcarEmprestado();
        membro.adicionarEmprestimo(this);
    }

    public boolean isAtivo() {
        return dataDevolucao == null;
    }

    /** S7: devolução no próprio dia do prazo não gera atraso. */
    public long calcularDiasAtraso(LocalDate referencia) {
        long dias = ChronoUnit.DAYS.between(prazoDevolucao, referencia);
        return Math.max(0, dias);
    }

    /**
     * Encerra o empréstimo (UC-03). Se houver atraso, gera a multa (RN-02) e a
     * registra como pendente no membro (RF-22).
     *
     * @throws IllegalStateException    se o empréstimo já estiver encerrado
     * @throws IllegalArgumentException se a data for anterior à retirada
     */
    public Optional<Multa> encerrar(LocalDate dataDevolucao) {
        if (!isAtivo()) {
            throw new IllegalStateException("O empréstimo " + id + " já foi encerrado.");
        }
        if (dataDevolucao == null || dataDevolucao.isBefore(dataRetirada)) {
            throw new IllegalArgumentException("A data de devolução não pode ser anterior à retirada.");
        }
        this.dataDevolucao = dataDevolucao;
        membro.removerEmprestimo(this);
        long diasAtraso = calcularDiasAtraso(dataDevolucao);
        if (diasAtraso > 0) {
            multa = new Multa(this, diasAtraso);
            membro.adicionarMulta(multa);
        }
        return Optional.ofNullable(multa);
    }

    public int getId() {
        return id;
    }

    public Exemplar getExemplar() {
        return exemplar;
    }

    public Membro getMembro() {
        return membro;
    }

    public LocalDate getDataRetirada() {
        return dataRetirada;
    }

    public LocalDate getPrazoDevolucao() {
        return prazoDevolucao;
    }

    public LocalDate getDataDevolucao() {
        return dataDevolucao;
    }

    public Optional<Multa> getMulta() {
        return Optional.ofNullable(multa);
    }
}
