/*
 * Projeto de Bloco 26E4_5 · TP2 · Sistema de Gestão de Biblioteca Universitária
 * Aluno: Caio Mozeika
 */
package br.edu.biblioteca.servico;

import br.edu.biblioteca.dominio.Bibliotecario;
import br.edu.biblioteca.dominio.Emprestimo;
import br.edu.biblioteca.dominio.EstadoConservacao;
import br.edu.biblioteca.dominio.Exemplar;
import br.edu.biblioteca.dominio.Livro;
import br.edu.biblioteca.dominio.Membro;
import br.edu.biblioteca.dominio.Multa;
import br.edu.biblioteca.dominio.Reserva;
import br.edu.biblioteca.excecao.BibliotecaException;
import br.edu.biblioteca.excecao.OperacaoNaoPermitidaException;
import br.edu.biblioteca.excecao.RegistroDuplicadoException;
import br.edu.biblioteca.excecao.RegistroNaoEncontradoException;
import br.edu.biblioteca.excecao.RegraNegocioException;
import br.edu.biblioteca.regras.RegraEmprestimo;
import br.edu.biblioteca.regras.RegraExemplarDisponivel;
import br.edu.biblioteca.regras.RegraLimiteEmprestimos;
import br.edu.biblioteca.regras.RegraMultaPendente;
import br.edu.biblioteca.util.Formatos;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Fachada dos casos de uso. Cada método público corresponde a um caso de uso
 * do TP1 e coordena os objetos de domínio; as regras ficam no domínio e nas
 * classes RegraEmprestimo.
 */
public class Biblioteca {

    private final Acervo acervo = new Acervo();
    private final CadastroMembros cadastroMembros = new CadastroMembros();
    /** Todos os empréstimos, ativos e encerrados: é o histórico (RF-31). */
    private final List<Emprestimo> emprestimos = new ArrayList<>();
    private final List<RegraEmprestimo> regrasEmprestimo;
    private final Clock relogio;

    public Biblioteca() {
        this(Clock.systemDefaultZone());
    }

    /** O relógio é injetável para que os testes controlem a data de hoje. */
    public Biblioteca(Clock relogio) {
        this.relogio = relogio;
        this.regrasEmprestimo = List.of(
                new RegraLimiteEmprestimos(),
                new RegraMultaPendente(),
                new RegraExemplarDisponivel());
    }

    public LocalDate hoje() {
        return LocalDate.now(relogio);
    }

    // ===================== UC-08 (simplificado) =====================

    public Membro identificar(String matricula) throws RegistroNaoEncontradoException {
        return cadastroMembros.buscar(matricula);
    }

    /** Primeiro cadastro do sistema: só é aceito com o cadastro de membros vazio. */
    public void registrarAdministradorInicial(Bibliotecario bibliotecario) throws RegistroDuplicadoException {
        if (!cadastroMembros.estaVazio()) {
            throw new IllegalStateException("O administrador inicial só pode ser registrado com o cadastro vazio.");
        }
        cadastroMembros.cadastrar(bibliotecario);
    }

    // ===================== UC-01 Consultar acervo =====================

    public List<Livro> consultarAcervo(String termo) {
        return acervo.pesquisar(termo);
    }

    public Livro buscarLivro(String isbn) throws RegistroNaoEncontradoException {
        return acervo.buscarLivro(isbn);
    }

    // ===================== UC-02 Realizar empréstimo =====================

    public Emprestimo realizarEmprestimo(Membro operador, String matricula, String patrimonio)
            throws BibliotecaException {
        return realizarEmprestimo(operador, matricula, patrimonio, hoje());
    }

    /**
     * Versão com data de retirada explícita, usada na carga de dados históricos.
     * Todas as verificações acontecem antes de qualquer alteração (RNF-12).
     */
    public Emprestimo realizarEmprestimo(Membro operador, String matricula, String patrimonio, LocalDate dataRetirada)
            throws BibliotecaException {
        exigirAdministrador(operador, "realizar empréstimo");
        Membro membro = cadastroMembros.buscar(matricula);
        Exemplar exemplar = acervo.buscarExemplar(patrimonio);

        for (RegraEmprestimo regra : regrasEmprestimo) {
            regra.verificar(membro, exemplar);
        }

        Livro livro = exemplar.getLivro();
        Emprestimo emprestimo = new Emprestimo(exemplar, membro, dataRetirada);
        emprestimos.add(emprestimo);

        Optional<Reserva> reservaAtendida = livro.buscarReservaDe(membro);
        reservaAtendida.ifPresent(livro::removerReserva);
        reservaAtendida.ifPresent(r -> repassarCopiaRetidaPara(livro, membro));
        return emprestimo;
    }

    // ===================== UC-03 Registrar devolução =====================

    /**
     * @param dataDevolucao     null para usar a data de hoje
     * @param estadoNaDevolucao null quando o exemplar volta sem alteração (A4)
     */
    public ResultadoDevolucao registrarDevolucao(Membro operador, String patrimonio, LocalDate dataDevolucao,
                                                 EstadoConservacao estadoNaDevolucao) throws BibliotecaException {
        exigirAdministrador(operador, "registrar devolução");
        Exemplar exemplar = acervo.buscarExemplar(patrimonio);
        Emprestimo emprestimo = buscarEmprestimoAtivo(exemplar);

        LocalDate data = dataDevolucao == null ? hoje() : dataDevolucao;
        if (data.isBefore(emprestimo.getDataRetirada())) {
            throw new RegraNegocioException("RF-19", "A data de devolução (" + Formatos.data(data)
                    + ") é anterior à retirada (" + Formatos.data(emprestimo.getDataRetirada()) + ").");
        }
        if (data.isAfter(hoje())) {
            throw new RegraNegocioException("RF-19", "A data de devolução não pode estar no futuro.");
        }

        Optional<Multa> multa = emprestimo.encerrar(data);
        if (estadoNaDevolucao != null) {
            exemplar.atualizarEstado(estadoNaDevolucao);
        }
        Optional<Membro> notificado = destinarExemplarDevolvido(exemplar);
        return new ResultadoDevolucao(emprestimo, multa, notificado);
    }

    private Emprestimo buscarEmprestimoAtivo(Exemplar exemplar) throws RegraNegocioException {
        return emprestimos.stream()
                .filter(e -> e.isAtivo() && e.getExemplar().equals(exemplar))
                .findFirst()
                .orElseThrow(() -> new RegraNegocioException("UC-03 A3",
                        "Este exemplar (" + exemplar.getCodigoPatrimonio() + ") não possui empréstimo ativo."));
    }

    /** RN-07: retém para o próximo da fila ou devolve à prateleira. */
    private Optional<Membro> destinarExemplarDevolvido(Exemplar exemplar) {
        Livro livro = exemplar.getLivro();
        if (exemplar.getEstado().permiteEmprestimo()) {
            Optional<Reserva> proxima = livro.proximaReservaAguardando();
            if (proxima.isPresent()) {
                Membro membro = proxima.get().getMembro();
                exemplar.reterPara(membro);
                return Optional.of(membro);
            }
        }
        exemplar.liberar();
        return Optional.empty();
    }

    /** Se o membro tinha outra cópia retida, ela passa para o próximo da fila. */
    private void repassarCopiaRetidaPara(Livro livro, Membro membro) {
        for (Exemplar exemplar : livro.getExemplares()) {
            if (exemplar.estaRetidoPara(membro)) {
                destinarExemplarDevolvido(exemplar);
            }
        }
    }

    // ===================== UC-04 Reservar livro =====================

    public Reserva reservarLivro(String matricula, String isbn) throws BibliotecaException {
        Membro membro = cadastroMembros.buscar(matricula);
        Livro livro = acervo.buscarLivro(isbn);

        if (livro.getExemplares().isEmpty()) {
            throw new RegraNegocioException("RN-04", "O livro não possui exemplares cadastrados.");
        }
        if (livro.possuiExemplarDisponivel()) {
            throw new RegraNegocioException("RN-04",
                    "Este livro possui exemplar disponível; solicite o empréstimo diretamente.");
        }
        if (livro.buscarReservaDe(membro).isPresent()) {
            throw new RegraNegocioException("RF-28", "O membro já possui reserva ativa para este livro (posição "
                    + livro.posicaoNaFila(membro) + " na fila).");
        }
        Reserva reserva = new Reserva(livro, membro, hoje());
        livro.adicionarReserva(reserva);
        return reserva;
    }

    /** UC-04 A3 (RF-29). */
    public void cancelarReserva(String matricula, String isbn) throws BibliotecaException {
        Membro membro = cadastroMembros.buscar(matricula);
        Livro livro = acervo.buscarLivro(isbn);
        Reserva reserva = livro.buscarReservaDe(membro)
                .orElseThrow(() -> new RegistroNaoEncontradoException("Reserva", matricula + " / " + isbn));
        livro.removerReserva(reserva);
        repassarCopiaRetidaPara(livro, membro);
    }

    public List<Livro> listarLivrosReservadosPor(Membro membro) {
        return acervo.pesquisar("").stream().filter(l -> l.buscarReservaDe(membro).isPresent()).toList();
    }

    // ===================== UC-05 e UC-06 Cadastros =====================

    public Livro cadastrarLivro(Membro operador, String isbn, String titulo, String autor) throws BibliotecaException {
        exigirAdministrador(operador, "cadastrar livro");
        return acervo.cadastrarLivro(isbn, titulo, autor);
    }

    public Exemplar cadastrarExemplar(Membro operador, String isbn, String patrimonio, EstadoConservacao estado)
            throws BibliotecaException {
        exigirAdministrador(operador, "cadastrar exemplar");
        return acervo.cadastrarExemplar(isbn, patrimonio, estado);
    }

    /** RF-05. */
    public void atualizarEstadoExemplar(Membro operador, String patrimonio, EstadoConservacao estado)
            throws BibliotecaException {
        exigirAdministrador(operador, "atualizar estado de exemplar");
        acervo.buscarExemplar(patrimonio).atualizarEstado(estado);
    }

    public void cadastrarMembro(Membro operador, Membro novoMembro) throws BibliotecaException {
        exigirAdministrador(operador, "cadastrar membro");
        cadastroMembros.cadastrar(novoMembro);
    }

    /** RF-09 e RNF-15: o membro comum só consulta a si mesmo. */
    public Membro consultarMembro(Membro operador, String matricula) throws BibliotecaException {
        Membro membro = cadastroMembros.buscar(matricula);
        if (!operador.podeAdministrar() && !operador.equals(membro)) {
            throw new OperacaoNaoPermitidaException("consultar outro membro");
        }
        return membro;
    }

    public List<Membro> listarMembros() {
        return cadastroMembros.listar();
    }

    // ===================== UC-07 Quitar multa =====================

    public BigDecimal quitarMultas(Membro operador, String matricula) throws BibliotecaException {
        exigirAdministrador(operador, "quitar multa");
        Membro membro = cadastroMembros.buscar(matricula);
        List<Multa> pendentes = membro.listarMultasPendentes();
        if (pendentes.isEmpty()) {
            throw new RegraNegocioException("RF-24", membro.getNome() + " não possui multa pendente.");
        }
        BigDecimal total = membro.totalMultasPendentes();
        for (Multa multa : pendentes) {
            multa.quitar(hoje());
        }
        return total;
    }

    // ===================== UC-09 Empréstimos em atraso =====================

    public List<Emprestimo> listarEmprestimosEmAtraso(Membro operador) throws BibliotecaException {
        exigirAdministrador(operador, "consultar empréstimos em atraso");
        LocalDate hoje = hoje();
        return emprestimos.stream()
                .filter(e -> e.isAtivo() && e.calcularDiasAtraso(hoje) > 0)
                .sorted(Comparator.comparingLong((Emprestimo e) -> e.calcularDiasAtraso(hoje)).reversed())
                .toList();
    }

    public List<Emprestimo> getHistoricoEmprestimos() {
        return Collections.unmodifiableList(emprestimos);
    }

    // ===================== Autorização (RNF-14) =====================

    /** Polimorfismo: quem decide se pode é o próprio objeto Membro. */
    private void exigirAdministrador(Membro operador, String operacao) throws OperacaoNaoPermitidaException {
        if (operador == null || !operador.podeAdministrar()) {
            throw new OperacaoNaoPermitidaException(operacao);
        }
    }
}
