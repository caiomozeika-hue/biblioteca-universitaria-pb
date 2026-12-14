/*
 * Projeto de Bloco 26E4_5 · TP2 · Sistema de Gestão de Biblioteca Universitária
 * Aluno: Caio Mozeika
 */
package br.edu.biblioteca.dominio;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Usuário da biblioteca. Classe abstrata: todo membro é Aluno, Professor ou
 * Funcionário (e o Bibliotecário é um Funcionário). O que muda por tipo é
 * resolvido por polimorfismo (getTipo, descreverVinculo, podeAdministrar).
 */
public abstract class Membro {

    private final String matricula;
    private final String nome;
    private final List<Emprestimo> emprestimosAtivos = new ArrayList<>();
    private final List<Multa> multas = new ArrayList<>();

    protected Membro(String matricula, String nome) {
        this.matricula = Livro.exigirTexto(matricula, "matrícula");
        this.nome = Livro.exigirTexto(nome, "nome");
    }

    /** Nome do tipo de membro, exibido nas telas. */
    public abstract String getTipo();

    /** Vínculo do membro com a universidade (curso, departamento ou setor). */
    public abstract String descreverVinculo();

    /**
     * Pode executar operações administrativas (RNF-14)? Por padrão não;
     * o Bibliotecário sobrescreve.
     */
    public boolean podeAdministrar() {
        return false;
    }

    /**
     * Prazo de empréstimo em dias (RN-01). Igual para todos os tipos (S10), mas
     * fica como método para que um tipo possa sobrescrever sem mudar o modelo.
     */
    public int getPrazoEmprestimoDias() {
        return ParametrosEmprestimo.PRAZO_PADRAO_DIAS;
    }

    /** Limite de empréstimos simultâneos (RN-03), mesma lógica do prazo. */
    public int getLimiteEmprestimos() {
        return ParametrosEmprestimo.LIMITE_EMPRESTIMOS_ATIVOS;
    }

    public boolean atingiuLimiteEmprestimos() {
        return emprestimosAtivos.size() >= getLimiteEmprestimos();
    }

    public int quantidadeEmprestimosAtivos() {
        return emprestimosAtivos.size();
    }

    void adicionarEmprestimo(Emprestimo emprestimo) {
        emprestimosAtivos.add(emprestimo);
    }

    void removerEmprestimo(Emprestimo emprestimo) {
        emprestimosAtivos.remove(emprestimo);
    }

    void adicionarMulta(Multa multa) {
        multas.add(multa);
    }

    public boolean possuiMultaPendente() {
        return multas.stream().anyMatch(m -> !m.isQuitada());
    }

    public BigDecimal totalMultasPendentes() {
        return multas.stream()
                .filter(m -> !m.isQuitada())
                .map(Multa::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public List<Multa> listarMultasPendentes() {
        return multas.stream().filter(m -> !m.isQuitada()).toList();
    }

    public List<Emprestimo> getEmprestimosAtivos() {
        return Collections.unmodifiableList(emprestimosAtivos);
    }

    public List<Multa> getMultas() {
        return Collections.unmodifiableList(multas);
    }

    public String getMatricula() {
        return matricula;
    }

    public String getNome() {
        return nome;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Membro outro)) {
            return false;
        }
        return matricula.equals(outro.matricula);
    }

    @Override
    public int hashCode() {
        return Objects.hash(matricula);
    }

    @Override
    public String toString() {
        return matricula + " | " + nome + " | " + getTipo() + " (" + descreverVinculo() + ")";
    }
}
