package model.dao;

import model.entities.Motorista;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/** DAO da tabela "motorista". A chave de busca é o ID (Long). */
public class MotoristaDAO extends AbstractDAO<Motorista, Long> {

    @Override
    public Motorista salvar(Motorista m) {
        m.setId(inserir("INSERT INTO motorista (nome, telefone, cnh) VALUES (?, ?, ?)", ps -> {
            ps.setString(1, m.getNome());
            ps.setString(2, m.getTelefone());
            ps.setString(3, m.getCnh());
        }));
        return m;
    }

    @Override
    public List<Motorista> listar() {
        return consultar("SELECT * FROM motorista", ps -> { });
    }

    @Override
    public Optional<Motorista> buscar(Long id) {
        return consultarUm("SELECT * FROM motorista WHERE id = ?", ps -> ps.setLong(1, id));
    }

    @Override
    public void atualizar(Motorista m) {
        executar("UPDATE motorista SET nome=?, telefone=?, cnh=? WHERE id=?", ps -> {
            ps.setString(1, m.getNome());
            ps.setString(2, m.getTelefone());
            ps.setString(3, m.getCnh());
            ps.setLong(4, m.getId());
        });
    }

    @Override
    public void remover(Long id) {
        executar("DELETE FROM motorista WHERE id = ?", ps -> ps.setLong(1, id));
    }

    @Override
    protected Motorista mapearLinha(ResultSet rs) throws SQLException {
        Motorista m = new Motorista(rs.getString("nome"), rs.getString("telefone"), rs.getString("cnh"));
        m.setId(rs.getLong("id"));
        return m;
    }
}
