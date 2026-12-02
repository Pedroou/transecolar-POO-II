package interfaces;

import java.util.List;
import java.util.Optional;

/**
 * Interface GENÉRICA de persistência (padrão DAO/Repository).
 * T = tipo da entidade, K = tipo da chave usada na busca/remoção.
 */
public interface Crud<T, K> {

    T salvar(T objeto);

    List<T> listar();

    Optional<T> buscar(K chave);

    void atualizar(T objeto);

    void remover(K chave);
}
