package pt.utp.estg.pp.printhub.exception;

/**
 * Conta bloqueada por um administrador. Devolve o código 403.
 */
public class AccountBlockedException extends RuntimeException {
    /**
     * Cria a exceção com a mensagem padrão de conta bloqueada.
     */
    public AccountBlockedException() {
        super(SecurityMessages.ACCOUNT_BLOCKED);
    }
}