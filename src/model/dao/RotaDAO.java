package model.dao;

import model.entities.Motorista;
import model.entities.Rota;
import model.entities.Veiculo;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * DAO da tabela "rota". A chave de busca é o CÓDIGO (String).
 * Relacionamentos: rota N:1 motorista, rota N:1 veiculo, rota N:N aluno (tabela rota_aluno).
 */
public class RotaDAO extends AbstractDAO<Rota, String> {

    private static final String SELECT_BASE =
        "SELECT r.*, m.nome AS m_nome, m.telefone AS m_tel, m.cnh AS m_cnh, "
        + "v.placa AS v_placa, v.modelo AS v_modelo, v.capacidade AS v_cap "
        + "FROM rota r LEFT JOIN motorista m ON r.motorista_id = m.id "
        + "LEFT JOIN veiculo v ON r.veiculo_id = v.id ";

    private final MotoristaDAO motoristaDAO = new MotoristaDAO();
    private final VeiculoDAO veiculoDAO = new VeiculoDAO();
    private final AlunoDAO alunoDAO = new AlunoDAO();

    @Override
    public Rota salvar(Rota r) {
        if (r.getMotorista() != null) motoristaDAO.salvar(r.getMotorista());
        if (r.getVeiculo() != null) veiculoDAO.salvar(r.getVeiculo());
        r.setId(inserir(
            "INSERT INTO rota (codigo, nome, horario_saida, motorista_id, veiculo_id) VALUES (?, ?, ?, ?, ?)",
            ps -> {
                ps.setString(1, r.getCodigo());
                ps.setString(2, r.getNome());
                ps.setString(3, r.getHorarioSaida());
                ps.setObject(4, r.getMotorista() == null ? null : r.getMotorista().getId());
                ps.setObject(5, r.getVeiculo() == null ? null : r.getVeiculo().getId());
            }));
        return r;
    }

    @Override
    public List<Rota> listar() {
        List<Rota> rotas = consultar(SELECT_BASE + "ORDER BY r.codigo", ps -> { });
        rotas.forEach(this::carregarAlunos);
        return rotas;
    }

    @Override
    public Optional<Rota> buscar(String codigo) {
        Optional<Rota> rota = consultarUm(SELECT_BASE + "WHERE LOWER(r.codigo) = LOWER(?)",
                ps -> ps.setString(1, codigo));
        rota.ifPresent(this::carregarAlunos);
        return rota;
    }

    @Override
    public void atualizar(Rota r) {
        executar("UPDATE rota SET codigo=?, nome=?, horario_saida=? WHERE id=?", ps -> {
            ps.setString(1, r.getCodigo());
            ps.setString(2, r.getNome());
            ps.setString(3, r.getHorarioSaida());
            ps.setLong(4, r.getId());
        });
    }

    @Override
    public void remover(String codigo) {
        // ON DELETE CASCADE remove automaticamente os vínculos em rota_aluno
        buscar(codigo).ifPresent(r -> {
            executar("DELETE FROM rota WHERE id = ?", ps -> ps.setLong(1, r.getId()));
            if (r.getMotorista() != null) motoristaDAO.remover(r.getMotorista().getId());
            if (r.getVeiculo() != null) veiculoDAO.remover(r.getVeiculo().getId());
        });
    }

    /** Grava o vínculo aluno-rota na tabela associativa. */
    public void adicionarAluno(Long rotaId, Long alunoId) {
        executar("INSERT INTO rota_aluno (rota_id, aluno_id) VALUES (?, ?)", ps -> {
            ps.setLong(1, rotaId);
            ps.setLong(2, alunoId);
        });
    }

    private void carregarAlunos(Rota r) {
        r.setAlunos(alunoDAO.listarPorRota(r.getId()));
    }

    // Mapeamento OBJETO-RELACIONAL: uma linha com JOIN vira Rota + Motorista + Veiculo
    @Override
    protected Rota mapearLinha(ResultSet rs) throws SQLException {
        Motorista m = null;
        long mId = rs.getLong("motorista_id");
        if (!rs.wasNull()) {
            m = new Motorista(rs.getString("m_nome"), rs.getString("m_tel"), rs.getString("m_cnh"));
            m.setId(mId);
        }
        Veiculo v = null;
        long vId = rs.getLong("veiculo_id");
        if (!rs.wasNull()) {
            v = new Veiculo(rs.getString("v_placa"), rs.getString("v_modelo"), rs.getInt("v_cap"));
            v.setId(vId);
        }
        Rota r = new Rota(rs.getString("codigo"), rs.getString("nome"), rs.getString("horario_saida"), m, v);
        r.setId(rs.getLong("id"));
        return r;
    }
}
