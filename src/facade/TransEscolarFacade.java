package facade;

import controller.AlunoController;
import controller.RotaController;
import dto.AlunoDTO;
import dto.RotaDTO;
import exception.AlunoDuplicadoException;
import exception.RotaLotadaException;
import mapper.DTOMapper;
import model.entities.Aluno;
import model.entities.Rota;
import model.enums.StatusAluno;
import model.enums.TurnoEscolar;
import observer.GerenciadorEventos;
import observer.LogConsole;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * PADRÃO ESTRUTURAL: FACADE (Fachada)
 * Oferece à tela (Menu) um ponto de entrada ÚNICO e simples para todo o sistema.
 * O Menu não precisa conhecer controllers, DAOs, mapeadores nem eventos;
 * ele só chama métodos da fachada e recebe DTOs prontos para exibir.
 */
public class TransEscolarFacade {

    private final AlunoController alunoController;
    private final RotaController rotaController;

    public TransEscolarFacade() {
        GerenciadorEventos eventos = new GerenciadorEventos();
        eventos.inscrever(new LogConsole());
        this.alunoController = new AlunoController(eventos);
        this.rotaController = new RotaController(eventos);
    }

    // ----------------- ALUNOS -----------------

    public void cadastrarAluno(Aluno aluno) throws AlunoDuplicadoException {
        alunoController.cadastrarAluno(aluno);
    }

    public List<AlunoDTO> listarAlunos() {
        return alunoController.listarAlunos().stream()
                .map(DTOMapper.ALUNO_PARA_DTO)
                .toList();
    }

    public Optional<AlunoDTO> buscarAluno(String nome) {
        return alunoController.buscarAluno(nome).map(DTOMapper.ALUNO_PARA_DTO);
    }

    public boolean removerAluno(String nome) {
        return alunoController.removerAluno(nome);
    }

    public boolean alterarStatusAluno(String nome, StatusAluno status) {
        return alunoController.alterarStatus(nome, status);
    }

    // ----------------- ROTAS -----------------

    public void cadastrarRota(Rota rota) {
        rotaController.cadastrarRota(rota);
    }

    public List<RotaDTO> listarRotas() {
        return rotaController.listarRotas().stream()
                .map(DTOMapper.ROTA_PARA_DTO)
                .toList();
    }

    public Optional<RotaDTO> buscarRota(String codigo) {
        return rotaController.buscarRota(codigo).map(DTOMapper.ROTA_PARA_DTO);
    }

    /** Busca rota e aluno pelo código/nome e faz o vínculo, validando as regras. */
    public void adicionarAlunoNaRota(String codigoRota, String nomeAluno) throws RotaLotadaException {
        Rota rota = rotaController.buscarRota(codigoRota)
                .orElseThrow(() -> new IllegalArgumentException("Rota não encontrada."));
        Aluno aluno = alunoController.buscarAluno(nomeAluno)
                .orElseThrow(() -> new IllegalArgumentException("Aluno não encontrado."));
        if (aluno.getStatus() == StatusAluno.INATIVO) {
            throw new IllegalStateException("Aluno inativo não pode ser adicionado a rotas.");
        }
        rotaController.adicionarAlunoNaRota(rota, aluno);
    }

    public boolean removerRota(String codigo) {
        return rotaController.removerRota(codigo);
    }

    // ----------------- RELATÓRIOS (STREAMS) -----------------

    /** Classe interna (record aninhado) que agrupa os números do relatório. */
    public record Relatorio(
            long totalAlunos,
            long alunosAtivos,
            Map<TurnoEscolar, Long> alunosPorTurno,
            Map<String, List<String>> alunosPorEscola,
            List<RotaDTO> rotasComVagas,
            OptionalDouble mediaOcupacao,
            Optional<RotaDTO> rotaMaisCheia) { }

    public Relatorio gerarRelatorio() {
        List<Aluno> alunos = alunoController.listarAlunos();
        List<RotaDTO> rotas = listarRotas();

        Predicate<Aluno> ativo = a -> a.getStatus() == StatusAluno.ATIVO;
        Predicate<RotaDTO> temVaga = r -> r.vagasRestantes() > 0;

        return new Relatorio(
                alunos.size(),
                alunos.stream().filter(ativo).count(),
                alunos.stream()
                        .filter(a -> a.getTurno() != null)
                        .collect(Collectors.groupingBy(Aluno::getTurno, Collectors.counting())),
                alunos.stream()
                        .collect(Collectors.groupingBy(
                                a -> Optional.ofNullable(a.getEscola()).orElse("(sem escola)"),
                                Collectors.mapping(Aluno::getNome, Collectors.toList()))),
                rotas.stream().filter(temVaga).toList(),
                rotas.stream()
                        .filter(r -> r.capacidade() > 0)
                        .mapToDouble(r -> r.ocupacao() * 100.0 / r.capacidade())
                        .average(),
                rotas.stream().max(Comparator.comparing(RotaDTO::ocupacao)));
    }
}
