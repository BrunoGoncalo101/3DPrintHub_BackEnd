package pt.utp.estg.pp.printhub.exception;

/** Conta bloqueada por um administrador. Devolve 403. */
public class AccountBlockedException extends RuntimeException {
    public AccountBlockedException() {
        super(SecurityMessages.ACCOUNT_BLOCKED);
    }
}