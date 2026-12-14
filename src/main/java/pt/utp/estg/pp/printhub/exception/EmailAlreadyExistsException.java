package pt.utp.estg.pp.printhub.exception;

/**
 * Lançada quando se tenta registar um email que já existe. Devolve o código 409.
 */
public class EmailAlreadyExistsException extends RuntimeException {
    /**
     * Cria a exceção.
     *
     * @param email email que já está registado
     */
    public EmailAlreadyExistsException(String email) {
        super("O email " + email + " já está registado.");
    }
}
