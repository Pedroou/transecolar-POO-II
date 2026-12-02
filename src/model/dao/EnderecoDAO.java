package model.dao;

import model.entities.Endereco;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/** DAO da tabela "endereco". A chave de busca é o ID (Long). */
public class EnderecoDAO extends AbstractDAO<Endereco, Long> {

    @Override
    public Endereco salvar(Endereco e) {
        Long id = inserir(
            "INSERT INTO endereco (rua, numero, bairro, cidade, cep, referencia) VALUES (?, ?, ?, ?, ?, ?)",
            ps -> {
                ps.setString(1, e.getRua());
                ps.setString(2, e.getNumero());
                ps.setString(3, e.getBairro());
                ps.setString(4, e.getCidade());
                ps.setString(5, e.getCep());
                ps.setString(6, e.getReferencia());
            });
        e.setId(id);
        return e;
    }

    @Override
    public List<Endereco> listar() {
        return consultar("SELECT * FROM endereco", ps -> { });
    }

    @Override
    public Optional<Endereco> buscar(Long id) {
        return consultarUm("SELECT * FROM endereco WHERE id = ?", ps -> ps.setLong(1, id));
    }

    @Override
    public void atualizar(Endereco e) {
        executar("UPDATE endereco SET rua=?, numero=?, bairro=?, cidade=?, cep=?, referencia=? WHERE id=?",
            ps -> {
                ps.setString(1, e.getRua());
                ps.setString(2, e.getNumero());
                ps.setString(3, e.getBairro());
                ps.setString(4, e.getCidade());
                ps.setString(5, e.getCep());
                ps.setString(6, e.getReferencia());
                ps.setLong(7, e.getId());
            });
    }

    @Override
    public void remover(Long id) {
        executar("DELETE FROM endereco WHERE id = ?", ps -> ps.setLong(1, id));
    }

    // Mapeamento OBJETO-RELACIONAL: linha da tabela -> objeto Endereco
    @Override
    protected Endereco mapearLinha(ResultSet rs) throws SQLException {
        Endereco e = new Endereco(rs.getString("rua"), rs.getString("numero"),
                rs.getString("bairro"), rs.getString("cidade"),
                rs.getString("cep"), rs.getString("referencia"));
        e.setId(rs.getLong("id"));
        return e;
    }
}
