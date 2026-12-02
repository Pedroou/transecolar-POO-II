package view;

import dto.AlunoDTO;
import dto.RotaDTO;
import exception.AlunoDuplicadoException;
import exception.RotaLotadaException;
import facade.TransEscolarFacade;
import model.dao.DAOException;
import model.entities.Aluno;
import model.entities.Endereco;
import model.entities.Motorista;
import model.entities.Rota;
import model.entities.Veiculo;
import model.enums.StatusAluno;
import model.enums.TurnoEscolar;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Menu {

    private final Scanner scanner = new Scanner(System.in);

    // A tela só conversa com a FACHADA (padrão Facade)
    private final TransEscolarFacade sistema = new TransEscolarFacade();

    // Inner class (classe interna NÃO estática): representa uma opção do menu.
    // Por ser interna, ela enxerga os atributos da classe Menu.
    private class Opcao {
        final String descricao;
        final Runnable acao; // interface funcional -> recebe uma lambda/method reference

        Opcao(String descricao, Runnable acao) {
            this.descricao = descricao;
            this.acao = acao;
        }
    }

    // Mapa "número digitado" -> opção. Integer é wrapper class (Map não aceita int).
    private final Map<Integer, Opcao> opcoes = new LinkedHashMap<>();

    public Menu() {
        opcoes.put(1, new Opcao("Cadastrar aluno", this::cadastrarAluno));
        opcoes.put(2, new Opcao("Listar alunos", this::listarAlunos));
        opcoes.put(3, new Opcao("Buscar aluno", this::buscarAluno));
        opcoes.put(4, new Opcao("Remover aluno", this::removerAluno));
        opcoes.put(5, new Opcao("Cadastrar rota", this::cadastrarRota));
        opcoes.put(6, new Opcao("Listar rotas", this::listarRotas));
        opcoes.put(7, new Opcao("Adicionar aluno à rota", this::adicionarAlunoRota));
        opcoes.put(8, new Opcao("Listar alunos por rota", this::listarAlunosPorRota));
        opcoes.put(9, new Opcao("Remover rota", this::removerRota));
        opcoes.put(10, new Opcao("Ativar/Inativar aluno", this::alterarStatusAluno));
        opcoes.put(11, new Opcao("Relatório geral", this::relatorio));
    }

    public void exibir() {
        Integer opcao;
        do {
            System.out.println("\n===== TRANSESCOLAR =====");
            opcoes.forEach((num, op) -> System.out.println(num + " - " + op.descricao));
            System.out.println("0 - Sair");
            System.out.print("Escolha uma opção: ");

            opcao = lerInteiro();
            if (opcao == null) {
                System.out.println("Digite apenas números.");
                continue;
            }
            if (opcao == 0) {
                System.out.println("Sistema encerrado.");
                break;
            }
            Opcao escolhida = opcoes.get(opcao);
            if (escolhida == null) {
                System.out.println("Opção inválida.");
                continue;
            }
            try {
                escolhida.acao.run();
            } catch (DAOException e) {
                System.out.println("Erro no banco de dados: " + e.getMessage());
            }
        } while (true);

        scanner.close();
    }

    // Lê um número; devolve null (possível graças ao wrapper Integer) se não for número
    private Integer lerInteiro() {
        try {
            return Integer.valueOf(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String ler(String rotulo) {
        System.out.print(rotulo);
        return scanner.nextLine();
    }

    // =========================
    // CADASTRO DE ALUNO
    // =========================

    private void cadastrarAluno() {
        try {
            Aluno.Builder builder = new Aluno.Builder()
                    .nome(ler("Nome: "))
                    .dataNascimento(LocalDate.parse(ler("Data de nascimento (AAAA-MM-DD): ")))
                    .responsavel(ler("Responsável: "))
                    .telefone(ler("Telefone: "))
                    .escola(ler("Escola: "));

            System.out.println("\nTurno:");
            TurnoEscolar[] turnos = TurnoEscolar.values();
            for (int i = 0; i < turnos.length; i++) {
                System.out.println((i + 1) + " - " + turnos[i]);
            }
            System.out.print("Escolha: ");
            Integer t = lerInteiro();
            if (t == null || t < 1 || t > turnos.length) {
                System.out.println("Turno inválido. Definido como MANHA.");
                t = 1;
            }
            builder.turno(turnos[t - 1])
                   .status(StatusAluno.ATIVO)
                   .necessidadesEspeciais(ler("Necessidades especiais: "));

            Endereco endereco = new Endereco(
                    ler("Rua: "), ler("Número: "), ler("Bairro: "),
                    ler("Cidade: "), ler("CEP: "), ler("Referência: "));

            sistema.cadastrarAluno(builder.endereco(endereco).build());
            System.out.println("\nAluno cadastrado com sucesso!");

        } catch (AlunoDuplicadoException | IllegalArgumentException e) {
            System.out.println(e.getMessage());
        } catch (DateTimeParseException e) {
            System.out.println("Data inválida. Use o formato AAAA-MM-DD.");
        }
    }

    // =========================
    // LISTAR / BUSCAR / REMOVER ALUNO
    // =========================

    private void listarAlunos() {
        List<AlunoDTO> alunos = sistema.listarAlunos();
        if (alunos.isEmpty()) {
            System.out.println("Nenhum aluno cadastrado.");
            return;
        }
        System.out.println("\n===== ALUNOS CADASTRADOS =====");
        alunos.forEach(a -> {
            System.out.println("----------------------------");
            System.out.println("Nome: " + a.nome());
            System.out.println("Escola: " + a.escola());
            System.out.println("Turno: " + a.turno());
            System.out.println("Status: " + a.status());
        });
    }

    private void buscarAluno() {
        sistema.buscarAluno(ler("Nome do aluno: ")).ifPresentOrElse(a -> {
            System.out.println("\n===== DADOS DO ALUNO =====");
            System.out.println("Nome: " + a.nome());
            System.out.println("Idade: " + (a.idade() == null ? "-" : a.idade() + " anos"));
            System.out.println("Escola: " + a.escola());
            System.out.println("Telefone: " + a.telefone());
            System.out.println("Responsável: " + a.responsavel());
            System.out.println("Endereço: " + a.endereco());
        }, () -> System.out.println("Aluno não encontrado."));
    }

    private void removerAluno() {
        boolean ok = sistema.removerAluno(ler("Nome do aluno: "));
        System.out.println(ok ? "Aluno removido com sucesso." : "Aluno não encontrado.");
    }

    private void alterarStatusAluno() {
        String nome = ler("Nome do aluno: ");
        System.out.print("1 - ATIVO | 2 - INATIVO: ");
        Integer s = lerInteiro();
        if (s == null || (s != 1 && s != 2)) {
            System.out.println("Opção inválida.");
            return;
        }
        boolean ok = sistema.alterarStatusAluno(nome, s == 1 ? StatusAluno.ATIVO : StatusAluno.INATIVO);
        System.out.println(ok ? "Status atualizado." : "Aluno não encontrado.");
    }

    // =========================
    // ROTAS
    // =========================

    private void cadastrarRota() {
        String codigo = ler("Código da rota: ");
        String nome = ler("Nome da rota: ");
        String horario = ler("Horário de saída: ");

        Motorista motorista = new Motorista(
                ler("Nome do motorista: "), ler("Telefone do motorista: "), ler("CNH do motorista: "));

        String modelo = ler("Modelo do veículo: ");
        String placa = ler("Placa do veículo: ");
        System.out.print("Capacidade máxima: ");
        Integer capacidade = lerInteiro();
        if (capacidade == null || capacidade <= 0) {
            System.out.println("Capacidade inválida.");
            return;
        }

        try {
            sistema.cadastrarRota(new Rota(codigo, nome, horario, motorista,
                    new Veiculo(placa, modelo, capacidade)));
            System.out.println("Rota cadastrada com sucesso!");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private void listarRotas() {
        List<RotaDTO> rotas = sistema.listarRotas();
        if (rotas.isEmpty()) {
            System.out.println("Nenhuma rota cadastrada.");
            return;
        }
        System.out.println("\n===== ROTAS =====");
        rotas.forEach(r -> {
            System.out.println("----------------------------");
            System.out.println("Código: " + r.codigo());
            System.out.println("Nome: " + r.nome());
            System.out.println("Horário: " + r.horarioSaida());
            System.out.println("Motorista: " + r.motorista());
            System.out.println("Veículo: " + r.veiculo());
            System.out.println("Alunos: " + r.ocupacao() + "/" + r.capacidade());
        });
    }

    private void adicionarAlunoRota() {
        try {
            sistema.adicionarAlunoNaRota(ler("Código da rota: "), ler("Nome do aluno: "));
            System.out.println("Aluno adicionado à rota.");
        } catch (RotaLotadaException | IllegalArgumentException | IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }

    private void listarAlunosPorRota() {
        sistema.buscarRota(ler("Código da rota: ")).ifPresentOrElse(r -> {
            if (r.alunos().isEmpty()) {
                System.out.println("Nenhum aluno nesta rota.");
                return;
            }
            System.out.println("\n===== ALUNOS DA ROTA " + r.nome() + " =====");
            r.alunos().forEach(nome -> System.out.println("- " + nome));
        }, () -> System.out.println("Rota não encontrada."));
    }

    private void removerRota() {
        boolean ok = sistema.removerRota(ler("Código da rota: "));
        System.out.println(ok ? "Rota removida." : "Rota não encontrada.");
    }

    // =========================
    // RELATÓRIO
    // =========================

    private void relatorio() {
        TransEscolarFacade.Relatorio r = sistema.gerarRelatorio();
        System.out.println("\n===== RELATÓRIO GERAL =====");
        System.out.println("Total de alunos: " + r.totalAlunos() + " (ativos: " + r.alunosAtivos() + ")");

        System.out.println("\nAlunos por turno:");
        r.alunosPorTurno().forEach((turno, qtd) -> System.out.println("  " + turno + ": " + qtd));

        System.out.println("\nAlunos por escola:");
        r.alunosPorEscola().forEach((escola, nomes) ->
                System.out.println("  " + escola + ": " + String.join(", ", nomes)));

        System.out.println("\nRotas com vagas:");
        if (r.rotasComVagas().isEmpty()) System.out.println("  nenhuma");
        r.rotasComVagas().forEach(rota ->
                System.out.println("  " + rota.codigo() + " - " + rota.vagasRestantes() + " vaga(s)"));

        r.mediaOcupacao().ifPresent(m ->
                System.out.printf("%nOcupação média das rotas: %.1f%%%n", m));
        r.rotaMaisCheia().ifPresent(rota ->
                System.out.println("Rota mais cheia: " + rota.codigo() + " (" + rota.ocupacao() + " alunos)"));
    }
}
