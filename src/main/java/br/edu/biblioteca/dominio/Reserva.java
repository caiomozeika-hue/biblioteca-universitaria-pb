/*
 * Projeto de Bloco 26E4_5 · TP2 · Sistema de Gestão de Biblioteca Universitária
 * Aluno: Caio Mozeika
 */
package br.edu.biblioteca.dominio;

import java.time.LocalDate;

/**
 * Pedido de espera de um membro por um livro (RF-25). A ordem da fila fica no
 * próprio Livro (RF-27).
 */
public class Reserva {

    private final Livro livro;
    private final Membro membro;
    private final LocalDate dataReserva;

    public Reserva(Livro livro, Membro membro, LocalDate dataReserva) {
        if (livro == null || membro == null || dataReserva == null) {
            throw new IllegalArgumentException("Reserva precisa de livro, membro e data.");
        }
        this.livro = livro;
        this.membro = membro;
        this.dataReserva = dataReserva;
    }

    public Livro getLivro() {
        return livro;
    }

    public Membro getMembro() {
        return membro;
    }

    public LocalDate getDataReserva() {
        return dataReserva;
    }
}
