/*
 * Projeto de Bloco 26E4_5 · TP2 · Sistema de Gestão de Biblioteca Universitária
 * Aluno: Caio Mozeika
 */
package br.edu.biblioteca;

import br.edu.biblioteca.dominio.Bibliotecario;
import br.edu.biblioteca.excecao.BibliotecaException;
import br.edu.biblioteca.servico.Biblioteca;
import br.edu.biblioteca.ui.DadosExemplo;
import br.edu.biblioteca.ui.MenuConsole;

import java.util.Scanner;

/** Ponto de entrada: só monta os objetos e entrega o controle ao menu. */
public class Main {

    public static void main(String[] args) {
        Biblioteca biblioteca = new Biblioteca();
        Bibliotecario operadorInicial;
        try {
            operadorInicial = DadosExemplo.popular(biblioteca);
        } catch (BibliotecaException e) {
            System.err.println("Falha ao carregar os dados de exemplo: " + e.getMessage());
            return;
        }

        try (Scanner entrada = new Scanner(System.in)) {
            new MenuConsole(biblioteca, entrada, operadorInicial).executar();
        } catch (RuntimeException e) {
            System.err.println("Erro inesperado: " + e.getMessage() + ". O programa será encerrado.");
        }
    }
}
