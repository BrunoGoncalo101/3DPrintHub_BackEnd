package pt.utp.estg.pp.printhub.exception;

/**
 * Mensagens padrão dos erros de segurança, usadas em toda a API.
 */
public final class SecurityMessages {

    /**
     * Pedido sem token (401).
     */
    public static final String AUTHENTICATION_REQUIRED = "É necessário iniciar sessão.";
    /**
     * Token inválido, expirado ou de um utilizador que já não existe (401).
     */
    public static final String INVALID_SESSION = "Sessão inválida ou expirada. Inicie sessão novamente.";
    /**
     * Sessão válida, mas sem permissão para a rota (403).
     */
    public static final String ACCESS_DENIED = "Não tem permissão para aceder a este recurso.";
    /**
     * Conta bloqueada por um administrador (403).
     */
    public static final String ACCOUNT_BLOCKED = "Esta conta está bloqueada. Contacte o suporte.";

    /**
     * Classe só com constantes: não pode ser instanciada.
     */
    private SecurityMessages() {
    }
}