package model.dao;

import model.entities.Veiculo;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/** DAO da tabela "veiculo". A chave de busca é o ID (Long). */
public class VeiculoDAO extends AbstractDAO<Veiculo, Long> {

    @Override
    public Veiculo salvar(Veiculo v) {
        v.setId(inserir("INSERT INTO veiculo (placa, modelo, capacidade) VALUES (?, ?, ?)", ps -> {
            ps.setString(1, v.getPlaca());
            ps.setString(2, v.getModelo());
            ps.setInt(3, v.getCapacidade()); // unboxing automático Integer -> int
        }));
        return v;
    }

    @Override
    public List<Veiculo> listar() {
        return consultar("SELECT * FROM veiculo", ps -> { });
    }

    @Override
    public Optional<Veiculo> buscar(Long id) {
        return consultarUm("SELECT * FROM veiculo WHERE id = ?", ps -> ps.setLong(1, id));
    }

    @Override
    public void atualizar(Veiculo v) {
        executar("UPDATE veiculo SET placa=?, modelo=?, capacidade=? WHERE id=?", ps -> {
            ps.setString(1, v.getPlaca());
            ps.setString(2, v.getModelo());
            ps.setInt(3, v.getCapacidade());
            ps.setLong(4, v.getId());
        });
    }

    @Override
    public void remover(Long id) {
        executar("DELETE FROM veiculo WHERE id = ?", ps -> ps.setLong(1, id));
    }

    @Override
    protected Veiculo mapearLinha(ResultSet rs) throws SQLException {
        Veiculo v = new Veiculo(rs.getString("placa"), rs.getString("modelo"),
                Integer.valueOf(rs.getInt("capacidade"))); // boxing explícito
        v.setId(rs.getLong("id"));
        return v;
    }
}
