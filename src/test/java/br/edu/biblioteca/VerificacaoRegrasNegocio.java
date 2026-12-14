/*
 * Projeto de Bloco 26E4_5 · TP2 · Sistema de Gestão de Biblioteca Universitária
 * Aluno: Caio Mozeika
 */
package br.edu.biblioteca;

import br.edu.biblioteca.dominio.Bibliotecario;
import br.edu.biblioteca.dominio.Emprestimo;
import br.edu.biblioteca.dominio.EstadoConservacao;
import br.edu.biblioteca.dominio.Membro;
import br.edu.biblioteca.dominio.SituacaoExemplar;
import br.edu.biblioteca.excecao.OperacaoNaoPermitidaException;
import br.edu.biblioteca.excecao.RegistroDuplicadoException;
import br.edu.biblioteca.excecao.RegistroNaoEncontradoException;
import br.edu.biblioteca.excecao.RegraNegocioException;
import br.edu.biblioteca.servico.Biblioteca;
import br.edu.biblioteca.servico.ResultadoDevolucao;
import br.edu.biblioteca.ui.DadosExemplo;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;

/**
 * Verificação automática das regras de negócio, sem biblioteca externa.
 * Cada cenário monta uma biblioteca nova com os dados de exemplo e data fixa.
 * Rodar: java -cp out br.edu.biblioteca.VerificacaoRegrasNegocio
 */
public class VerificacaoRegrasNegocio {

    private static final LocalDate HOJE = LocalDate.of(2026, 12, 3);
    private static int aprovados;
    private static int reprovados;

    public static void main(String[] args) throws Exception {
        cenario("UC-01 busca por termo e termo vazio", () -> {
            Biblioteca b = nova();
            confirmar(b.consultarAcervo("clean").size() == 1, "busca por título");
            confirmar(b.consultarAcervo("").size() == 4, "termo vazio lista tudo");
            confirmar(b.consultarAcervo("inexistente").isEmpty(), "sem resultado");
        });
        cenario("UC-02 empréstimo feliz e prazo de 14 dias (RN-01)", () -> {
            Biblioteca b = nova();
            Emprestimo e = b.realizarEmprestimo(marta(b), "2025010", "PAT-001");
            confirmar(e.getPrazoDevolucao().equals(HOJE.plusDays(14)), "prazo = hoje + 14");
            confirmar(e.getExemplar().getSituacao() == SituacaoExemplar.EMPRESTADO, "exemplar emprestado");
        });
        cenario("UC-02 A1 limite de 3 (RN-03)", () -> {
            Biblioteca b = nova();
            esperarRegra("RN-03", () -> b.realizarEmprestimo(marta(b), "2019777", "PAT-001"));
        });
        cenario("UC-02 A2 multa pendente (RN-05)", () -> {
            Biblioteca b = nova();
            esperarRegra("RN-05", () -> b.realizarEmprestimo(marta(b), "2023150", "PAT-001"));
        });
        cenario("UC-02 A3 exemplar danificado (RN-06) e emprestado (RF-16)", () -> {
            Biblioteca b = nova();
            esperarRegra("RN-06", () -> b.realizarEmprestimo(marta(b), "2025010", "PAT-005"));
            esperarRegra("RF-16", () -> b.realizarEmprestimo(marta(b), "2025010", "PAT-002"));
        });
        cenario("UC-02 A4 membro e exemplar inexistentes", () -> {
            Biblioteca b = nova();
            esperar(RegistroNaoEncontradoException.class, () -> b.realizarEmprestimo(marta(b), "999", "PAT-001"));
            esperar(RegistroNaoEncontradoException.class, () -> b.realizarEmprestimo(marta(b), "2025010", "X-9"));
        });
        cenario("RNF-14 membro comum não processa empréstimo (polimorfismo)", () -> {
            Biblioteca b = nova();
            Membro ana = b.identificar("2024001");
            esperar(OperacaoNaoPermitidaException.class, () -> b.realizarEmprestimo(ana, "2024001", "PAT-001"));
        });
        cenario("UC-03 A1 devolução com atraso gera multa (RN-02)", () -> {
            Biblioteca b = nova();
            ResultadoDevolucao r = b.registrarDevolucao(marta(b), "PAT-003", null, null);
            confirmar(r.multa().isPresent(), "multa gerada");
            confirmar(r.multa().get().getDiasAtraso() == 6, "6 dias de atraso");
            confirmar(r.multa().get().getValor().compareTo(new BigDecimal("12.00")) == 0, "R$ 12,00");
        });
        cenario("S7 devolução no dia do prazo não gera multa", () -> {
            Biblioteca b = nova();
            Emprestimo e = b.realizarEmprestimo(marta(b), "2025010", "PAT-001", HOJE.minusDays(14));
            ResultadoDevolucao r = b.registrarDevolucao(marta(b), "PAT-001", null, null);
            confirmar(r.multa().isEmpty(), "sem multa no dia do prazo");
            confirmar(!e.isAtivo(), "empréstimo encerrado");
        });
        cenario("UC-03 A2 e RN-07 exemplar retido para o primeiro da fila", () -> {
            Biblioteca b = nova();
            ResultadoDevolucao r = b.registrarDevolucao(marta(b), "PAT-006", null, null);
            confirmar(r.membroNotificado().map(Membro::getMatricula).orElse("").equals("2025010"), "Diego notificado");
            esperarRegra("RN-07", () -> b.realizarEmprestimo(marta(b), "2024001", "PAT-006"));
            b.realizarEmprestimo(marta(b), "2025010", "PAT-006");
            confirmar(b.buscarLivro("9788573076103").tamanhoFila() == 0, "reserva atendida sai da fila");
        });
        cenario("UC-03 A3 exemplar sem empréstimo ativo", () -> {
            Biblioteca b = nova();
            esperarRegra("UC-03 A3", () -> b.registrarDevolucao(marta(b), "PAT-001", null, null));
        });
        cenario("UC-03 A4 devolvido danificado não volta a ficar disponível", () -> {
            Biblioteca b = nova();
            b.registrarDevolucao(marta(b), "PAT-002", null, EstadoConservacao.DANIFICADO);
            confirmar(b.buscarLivro("9780132350884").contarDisponiveis() == 1, "só PAT-001 disponível");
        });
        cenario("UC-04 reserva, A1 com exemplar disponível e A2 duplicada", () -> {
            Biblioteca b = nova();
            b.reservarLivro("2024001", "9788543024974");
            confirmar(b.buscarLivro("9788543024974").posicaoNaFila(b.identificar("2024001")) == 1, "posição 1");
            esperarRegra("RN-04", () -> b.reservarLivro("2024001", "9780132350884"));
            esperarRegra("RF-28", () -> b.reservarLivro("2024001", "9788543024974"));
        });
        cenario("UC-04 A3 cancelamento libera exemplar retido", () -> {
            Biblioteca b = nova();
            b.registrarDevolucao(marta(b), "PAT-006", null, null);
            b.cancelarReserva("2025010", "9788573076103");
            confirmar(b.buscarLivro("9788573076103").contarDisponiveis() == 1, "volta à prateleira");
        });
        cenario("UC-05/06 duplicidade de ISBN, patrimônio e matrícula", () -> {
            Biblioteca b = nova();
            esperar(RegistroDuplicadoException.class, () -> b.cadastrarLivro(marta(b), "9780132350884", "X", "Y"));
            esperar(RegistroDuplicadoException.class,
                    () -> b.cadastrarExemplar(marta(b), "9780132350884", "pat-001", EstadoConservacao.BOM));
            esperar(RegistroDuplicadoException.class, () -> b.cadastrarMembro(marta(b), new Bibliotecario("2024001", "Z")));
            esperar(IllegalArgumentException.class, () -> b.cadastrarLivro(marta(b), " ", "Sem ISBN", "Autor"));
        });
        cenario("UC-07 quitar multa libera novo empréstimo", () -> {
            Biblioteca b = nova();
            confirmar(b.quitarMultas(marta(b), "2023150").compareTo(new BigDecimal("4.00")) == 0, "quitou R$ 4,00");
            b.realizarEmprestimo(marta(b), "2023150", "PAT-001");
            esperarRegra("RF-24", () -> b.quitarMultas(marta(b), "2023150"));
        });
        cenario("UC-09 lista de atrasados", () -> {
            Biblioteca b = nova();
            confirmar(b.listarEmprestimosEmAtraso(marta(b)).size() == 1, "1 atrasado (PAT-003)");
        });

        System.out.printf("%nResultado: %d cenário(s) aprovado(s), %d reprovado(s).%n", aprovados, reprovados);
        if (reprovados > 0) {
            System.exit(1);
        }
    }

    // ----------------------- infraestrutura mínima -----------------------

    interface Passo {
        void executar() throws Exception;
    }

    private static Biblioteca nova() throws Exception {
        Biblioteca b = new Biblioteca(Clock.fixed(HOJE.atStartOfDay(ZoneId.systemDefault()).toInstant(), ZoneId.systemDefault()));
        DadosExemplo.popular(b);
        return b;
    }

    private static Membro marta(Biblioteca b) throws Exception {
        return b.identificar(DadosExemplo.MATRICULA_BIBLIOTECARIA);
    }

    private static void cenario(String nome, Passo passo) {
        try {
            passo.executar();
            aprovados++;
            System.out.println("[OK]    " + nome);
        } catch (Throwable t) {
            reprovados++;
            System.out.println("[FALHA] " + nome + " -> " + t);
        }
    }

    private static void confirmar(boolean condicao, String descricao) {
        if (!condicao) {
            throw new AssertionError(descricao);
        }
    }

    private static void esperarRegra(String codigo, Passo passo) {
        try {
            passo.executar();
        } catch (RegraNegocioException e) {
            confirmar(e.getCodigoRegra().equals(codigo), "esperava " + codigo + ", veio " + e.getCodigoRegra());
            return;
        } catch (Exception e) {
            throw new AssertionError("esperava RegraNegocioException " + codigo + ", veio " + e);
        }
        throw new AssertionError("esperava recusa " + codigo + ", mas a operação passou");
    }

    private static void esperar(Class<? extends Exception> tipo, Passo passo) {
        try {
            passo.executar();
        } catch (Exception e) {
            confirmar(tipo.isInstance(e), "esperava " + tipo.getSimpleName() + ", veio " + e);
            return;
        }
        throw new AssertionError("esperava " + tipo.getSimpleName() + ", mas a operação passou");
    }
}
