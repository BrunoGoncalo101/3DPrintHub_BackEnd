package pt.utp.estg.pp.printhub.exception;

/**
 * Palavra-passe atual errada, nova palavra-passe inválida ou token de recuperação inválido. Devolve o código 400.
 */
public class InvalidPasswordException extends RuntimeException {
    /**
     * Cria a exceção.
     *
     * @param message mensagem de erro
     */
    public InvalidPasswordException(String message) {
        super(message);
    }
}