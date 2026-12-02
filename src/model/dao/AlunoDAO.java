package model.dao;

import model.entities.Aluno;
import model.entities.Endereco;
import model.enums.StatusAluno;
import model.enums.TurnoEscolar;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * DAO da tabela "aluno". A chave de busca é o NOME (String), como no projeto original.
 * O endereço é salvo na sua própria tabela (relacionamento 1:1 via chave estrangeira).
 */
public class AlunoDAO extends AbstractDAO<Aluno, String> {

    private static final String SELECT_BASE =
        "SELECT a.*, e.rua, e.numero, e.bairro, e.cidade, e.cep, e.referencia "
        + "FROM aluno a LEFT JOIN endereco e ON a.endereco_id = e.id ";

    private final EnderecoDAO enderecoDAO = new EnderecoDAO();

    @Override
    public Aluno salvar(Aluno a) {
        if (a.getEndereco() != null) {
            enderecoDAO.salvar(a.getEndereco()); // primeiro o endereço, para obter o ID
        }
        a.setId(inserir(
            "INSERT INTO aluno (nome, data_nascimento, responsavel, telefone, escola, "
            + "necessidades_especiais, turno, status, endereco_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
            ps -> preencher(ps, a)));
        return a;
    }

    @Override
    public List<Aluno> listar() {
        return consultar(SELECT_BASE + "ORDER BY a.nome", ps -> { });
    }

    @Override
    public Optional<Aluno> buscar(String nome) {
        return consultarUm(SELECT_BASE + "WHERE LOWER(a.nome) = LOWER(?)", ps -> ps.setString(1, nome));
    }

    /** Busca todos os alunos vinculados a uma rota (usa a tabela associativa rota_aluno). */
    public List<Aluno> listarPorRota(Long rotaId) {
        return consultar(SELECT_BASE + "JOIN rota_aluno ra ON ra.aluno_id = a.id WHERE ra.rota_id = ? ORDER BY a.nome",
            ps -> ps.setLong(1, rotaId));
    }

    @Override
    public void atualizar(Aluno a) {
        if (a.getEndereco() != null && a.getEndereco().getId() != null) {
            enderecoDAO.atualizar(a.getEndereco());
        }
        executar("UPDATE aluno SET nome=?, data_nascimento=?, responsavel=?, telefone=?, escola=?, "
            + "necessidades_especiais=?, turno=?, status=?, endereco_id=? WHERE id=?",
            ps -> {
                preencher(ps, a);
                ps.setLong(10, a.getId());
            });
    }

    @Override
    public void remover(String nome) {
        // Busca primeiro para conseguir apagar também o endereço do aluno
        buscar(nome).ifPresent(a -> {
            executar("DELETE FROM aluno WHERE id = ?", ps -> ps.setLong(1, a.getId()));
            if (a.getEndereco() != null && a.getEndereco().getId() != null) {
                enderecoDAO.remover(a.getEndereco().getId());
            }
        });
    }

    private void preencher(PreparedStatement ps, Aluno a) throws SQLException {
        ps.setString(1, a.getNome());
        ps.setDate(2, a.getDataNascimento() == null ? null : Date.valueOf(a.getDataNascimento()));
        ps.setString(3, a.getResponsavel());
        ps.setString(4, a.getTelefone());
        ps.setString(5, a.getEscola());
        ps.setString(6, a.getNecessidadesEspeciais());
        // Enums são gravados como texto (nome da constante)
        ps.setString(7, a.getTurno() == null ? null : a.getTurno().name());
        ps.setString(8, a.getStatus() == null ? null : a.getStatus().name());
        if (a.getEndereco() != null && a.getEndereco().getId() != null) {
            ps.setLong(9, a.getEndereco().getId());
        } else {
            ps.setNull(9, java.sql.Types.BIGINT);
        }
    }

    // Mapeamento OBJETO-RELACIONAL: linha (aluno + endereco) -> objeto Aluno usando o Builder
    @Override
    protected Aluno mapearLinha(ResultSet rs) throws SQLException {
        Endereco endereco = null;
        long enderecoId = rs.getLong("endereco_id");
        if (!rs.wasNull()) {
            endereco = new Endereco(rs.getString("rua"), rs.getString("numero"),
                    rs.getString("bairro"), rs.getString("cidade"),
                    rs.getString("cep"), rs.getString("referencia"));
            endereco.setId(enderecoId);
        }
        Date nasc = rs.getDate("data_nascimento");
        String turno = rs.getString("turno");
        String status = rs.getString("status");

        return new Aluno.Builder()
                .id(rs.getLong("id"))
                .nome(rs.getString("nome"))
                .dataNascimento(nasc == null ? null : nasc.toLocalDate())
                .responsavel(rs.getString("responsavel"))
                .telefone(rs.getString("telefone"))
                .escola(rs.getString("escola"))
                .necessidadesEspeciais(rs.getString("necessidades_especiais"))
                .turno(turno == null ? null : TurnoEscolar.valueOf(turno))
                .status(status == null ? null : StatusAluno.valueOf(status))
                .endereco(endereco)
                .build();
    }
}
