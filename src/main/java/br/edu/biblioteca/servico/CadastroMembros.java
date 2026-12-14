/*
 * Projeto de Bloco 26E4_5 · TP2 · Sistema de Gestão de Biblioteca Universitária
 * Aluno: Caio Mozeika
 */
package br.edu.biblioteca.servico;

import br.edu.biblioteca.dominio.Membro;
import br.edu.biblioteca.excecao.RegistroDuplicadoException;
import br.edu.biblioteca.excecao.RegistroNaoEncontradoException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Cadastro de membros indexado por matrícula (RF-07, RF-08). */
public class CadastroMembros {

    private final Map<String, Membro> membrosPorMatricula = new LinkedHashMap<>();

    public void cadastrar(Membro membro) throws RegistroDuplicadoException {
        if (membrosPorMatricula.containsKey(membro.getMatricula())) {
            throw new RegistroDuplicadoException("membro", membro.getMatricula());
        }
        membrosPorMatricula.put(membro.getMatricula(), membro);
    }

    public Membro buscar(String matricula) throws RegistroNaoEncontradoException {
        Membro membro = matricula == null ? null : membrosPorMatricula.get(matricula.trim());
        if (membro == null) {
            throw new RegistroNaoEncontradoException("Membro", matricula);
        }
        return membro;
    }

    public boolean estaVazio() {
        return membrosPorMatricula.isEmpty();
    }

    public List<Membro> listar() {
        return new ArrayList<>(membrosPorMatricula.values());
    }
}
