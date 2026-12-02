package exception;

public class AlunoDuplicadoException
        extends Exception {

    public AlunoDuplicadoException(
            String mensagem) {

        super(mensagem);
    }
}