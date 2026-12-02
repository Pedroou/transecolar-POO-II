package model.dao;

/** Exceção não verificada que "embrulha" erros de SQL da camada DAO. */
public class DAOException extends RuntimeException {
    public DAOException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
