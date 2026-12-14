/*
 * Projeto de Bloco 26E4_5 · TP2 · Sistema de Gestão de Biblioteca Universitária
 * Aluno: Caio Mozeika
 */
package br.edu.biblioteca.servico;

import br.edu.biblioteca.dominio.EstadoConservacao;
import br.edu.biblioteca.dominio.Exemplar;
import br.edu.biblioteca.dominio.Livro;
import br.edu.biblioteca.excecao.RegistroDuplicadoException;
import br.edu.biblioteca.excecao.RegistroNaoEncontradoException;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Catálogo de livros e índice de exemplares. Usa mapas porque toda busca do
 * sistema é por chave única (ISBN, patrimônio) e precisa impedir duplicidade.
 */
public class Acervo {

    private final Map<String, Livro> livrosPorIsbn = new HashMap<>();
    private final Map<String, Exemplar> exemplaresPorPatrimonio = new HashMap<>();

    /** RF-01, RF-02. */
    public Livro cadastrarLivro(String isbn, String titulo, String autor) throws RegistroDuplicadoException {
        Livro livro = new Livro(isbn, titulo, autor);
        if (livrosPorIsbn.containsKey(livro.getIsbn())) {
            throw new RegistroDuplicadoException("livro", livro.getIsbn());
        }
        livrosPorIsbn.put(livro.getIsbn(), livro);
        return livro;
    }

    /** RF-03, RF-04. */
    public Exemplar cadastrarExemplar(String isbn, String patrimonio, EstadoConservacao estado)
            throws RegistroNaoEncontradoException, RegistroDuplicadoException {
        Livro livro = buscarLivro(isbn);
        String chave = patrimonio == null ? "" : patrimonio.trim().toUpperCase();
        if (exemplaresPorPatrimonio.containsKey(chave)) {
            throw new RegistroDuplicadoException("exemplar", chave);
        }
        Exemplar exemplar = livro.adicionarExemplar(patrimonio, estado);
        exemplaresPorPatrimonio.put(exemplar.getCodigoPatrimonio(), exemplar);
        return exemplar;
    }

    public Livro buscarLivro(String isbn) throws RegistroNaoEncontradoException {
        Livro livro = isbn == null ? null : livrosPorIsbn.get(isbn.trim());
        if (livro == null) {
            throw new RegistroNaoEncontradoException("Livro", isbn);
        }
        return livro;
    }

    public Exemplar buscarExemplar(String patrimonio) throws RegistroNaoEncontradoException {
        Exemplar exemplar = patrimonio == null ? null : exemplaresPorPatrimonio.get(patrimonio.trim().toUpperCase());
        if (exemplar == null) {
            throw new RegistroNaoEncontradoException("Exemplar", patrimonio);
        }
        return exemplar;
    }

    /** UC-01: termo vazio lista tudo (A2); resultado em ordem alfabética de título. */
    public List<Livro> pesquisar(String termo) {
        String t = termo == null ? "" : termo.trim();
        return livrosPorIsbn.values().stream()
                .filter(livro -> t.isEmpty() || livro.corresponde(t))
                .sorted(Comparator.comparing(Livro::getTitulo, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }
}
