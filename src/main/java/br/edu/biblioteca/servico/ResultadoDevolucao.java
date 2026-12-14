/*
 * Projeto de Bloco 26E4_5 · TP2 · Sistema de Gestão de Biblioteca Universitária
 * Aluno: Caio Mozeika
 */
package br.edu.biblioteca.servico;

import br.edu.biblioteca.dominio.Emprestimo;
import br.edu.biblioteca.dominio.Membro;
import br.edu.biblioteca.dominio.Multa;

import java.util.Optional;

/**
 * O que a devolução produziu (UC-03): o empréstimo encerrado, a multa se houve
 * atraso (A1) e o membro notificado se o exemplar ficou retido (A2).
 */
public record ResultadoDevolucao(Emprestimo emprestimo, Optional<Multa> multa, Optional<Membro> membroNotificado) {
}
