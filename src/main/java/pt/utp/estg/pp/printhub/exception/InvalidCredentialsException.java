package pt.utp.estg.pp.printhub.exception;

/**
 * Credenciais erradas ou sessão inválida. Devolve o código 401.
 */
public class InvalidCredentialsException extends RuntimeException {
    /**
     * Cria a exceção com a mensagem do login. É a mesma para email inexistente e palavra-passe errada,
     * para não revelar que emails estão registados.
     */
    public InvalidCredentialsException() {
        super("Email ou palavra-passe incorretos.");
    }

    /**
     * Cria a exceção com uma mensagem própria.
     *
     * @param message mensagem de erro
     */
    public InvalidCredentialsException(String message) {
        super(message);
    }
}
