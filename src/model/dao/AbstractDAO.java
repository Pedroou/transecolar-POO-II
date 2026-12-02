package model.dao;

import config.ConexaoBD;
import interfaces.Crud;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Classe base GENÉRICA para todos os DAOs.
 *
 * PADRÃO COMPORTAMENTAL: TEMPLATE METHOD
 * Os métodos consultar()/executar()/inserir() definem o "roteiro fixo" de acesso
 * ao banco (abrir conexão, preparar SQL, executar, fechar). As subclasses só
 * fornecem as partes que variam: o SQL, como preencher os parâmetros e como
 * transformar uma linha do banco em objeto (mapearLinha).
 */
public abstract class AbstractDAO<T, K> implements Crud<T, K> {

    // CLASSES INTERNAS (interfaces funcionais aninhadas) usadas com LAMBDAS
    @FunctionalInterface
    protected interface Parametros {
        void preencher(PreparedStatement ps) throws SQLException;
    }

    @FunctionalInterface
    protected interface MapeadorLinha<R> {
        R mapear(ResultSet rs) throws SQLException;
    }

    protected Connection abrirConexao() throws SQLException {
        return ConexaoBD.getInstancia().getConexao();
    }

    // Passo que cada subclasse precisa implementar ("gancho" do Template Method)
    protected abstract T mapearLinha(ResultSet rs) throws SQLException;

    /** Executa um SELECT e devolve a lista de resultados. */
    protected <R> List<R> consultar(String sql, Parametros params, MapeadorLinha<R> mapeador) {
        try (Connection con = abrirConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            params.preencher(ps);
            try (ResultSet rs = ps.executeQuery()) {
                List<R> lista = new ArrayList<>();
                while (rs.next()) {
                    lista.add(mapeador.mapear(rs));
                }
                return lista;
            }
        } catch (SQLException e) {
            throw new DAOException("Erro na consulta: " + e.getMessage(), e);
        }
    }

    protected List<T> consultar(String sql, Parametros params) {
        return consultar(sql, params, this::mapearLinha); // method reference
    }

    protected Optional<T> consultarUm(String sql, Parametros params) {
        return consultar(sql, params).stream().findFirst();
    }

    /** Executa UPDATE/DELETE. Retorna quantas linhas foram afetadas. */
    protected int executar(String sql, Parametros params) {
        try (Connection con = abrirConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            params.preencher(ps);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Erro ao executar comando: " + e.getMessage(), e);
        }
    }

    /** Executa um INSERT e devolve o ID gerado automaticamente pelo banco. */
    protected Long inserir(String sql, Parametros params) {
        try (Connection con = abrirConexao();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            params.preencher(ps);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? Long.valueOf(rs.getLong(1)) : null;
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao inserir: " + e.getMessage(), e);
        }
    }
}
