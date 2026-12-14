/*
 * Projeto de Bloco 26E4_5 · TP2 · Sistema de Gestão de Biblioteca Universitária
 * Aluno: Caio Mozeika
 */
package br.edu.biblioteca.dominio;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Obra do catálogo (título de catálogo). Compõe seus exemplares (um exemplar
 * não existe sem o livro) e mantém a fila de reservas em ordem cronológica (RF-27).
 */
public class Livro {

    private final String isbn;
    private final String titulo;
    private final String autor;
    private final List<Exemplar> exemplares = new ArrayList<>();
    private final Deque<Reserva> filaReservas = new ArrayDeque<>();

    public Livro(String isbn, String titulo, String autor) {
        this.isbn = exigirTexto(isbn, "ISBN");
        this.titulo = exigirTexto(titulo, "título");
        this.autor = exigirTexto(autor, "autor");
    }

    /** Composição: o exemplar só é criado a partir do próprio livro (RF-03). */
    public Exemplar adicionarExemplar(String codigoPatrimonio, EstadoConservacao estado) {
        Exemplar exemplar = new Exemplar(codigoPatrimonio, this, estado);
        exemplares.add(exemplar);
        return exemplar;
    }

    /** RF-10: busca por título, autor ou ISBN, sem diferenciar maiúsculas. */
    public boolean corresponde(String termo) {
        String t = termo.toLowerCase(Locale.ROOT);
        return titulo.toLowerCase(Locale.ROOT).contains(t)
                || autor.toLowerCase(Locale.ROOT).contains(t)
                || isbn.contains(t);
    }

    public long contarDisponiveis() {
        return exemplares.stream().filter(Exemplar::estaDisponivel).count();
    }

    public long contarEmprestados() {
        return exemplares.stream().filter(e -> e.getSituacao() == SituacaoExemplar.EMPRESTADO).count();
    }

    public boolean possuiExemplarDisponivel() {
        return contarDisponiveis() > 0;
    }

    public List<Exemplar> listarExemplaresDisponiveis() {
        return exemplares.stream().filter(Exemplar::estaDisponivel).toList();
    }

    // ---------------- Fila de reservas ----------------

    public void adicionarReserva(Reserva reserva) {
        filaReservas.addLast(reserva);
    }

    /**
     * RN-07: primeira reserva da fila cujo membro ainda não tem um exemplar
     * retido para ele (evita reter duas cópias para a mesma pessoa).
     */
    public Optional<Reserva> proximaReservaAguardando() {
        return filaReservas.stream()
                .filter(r -> exemplares.stream().noneMatch(e -> e.estaRetidoPara(r.getMembro())))
                .findFirst();
    }

    public Optional<Reserva> buscarReservaDe(Membro membro) {
        return filaReservas.stream().filter(r -> r.getMembro().equals(membro)).findFirst();
    }

    public boolean removerReserva(Reserva reserva) {
        return filaReservas.remove(reserva);
    }

    /** Posição 1-based do membro na fila, ou 0 se ele não tiver reserva. */
    public int posicaoNaFila(Membro membro) {
        int posicao = 1;
        for (Reserva reserva : filaReservas) {
            if (reserva.getMembro().equals(membro)) {
                return posicao;
            }
            posicao++;
        }
        return 0;
    }

    public int tamanhoFila() {
        return filaReservas.size();
    }

    public String getIsbn() {
        return isbn;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getAutor() {
        return autor;
    }

    public List<Exemplar> getExemplares() {
        return Collections.unmodifiableList(exemplares);
    }

    static String exigirTexto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("O campo " + campo + " é obrigatório.");
        }
        return valor.trim();
    }

    @Override
    public String toString() {
        return titulo + " (" + autor + ", ISBN " + isbn + ")";
    }
}
