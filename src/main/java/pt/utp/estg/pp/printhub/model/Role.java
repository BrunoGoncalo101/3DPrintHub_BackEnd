package pt.utp.estg.pp.printhub.model;

/**
 * Perfis de utilizador. Definem as permissões {@code ROLE_CUSTOMER} e {@code ROLE_ADMIN}.
 */
public enum Role {
    /**
     * Cliente: compra, faz pedidos personalizados e gere o seu perfil.
     */
    CUSTOMER,
    /**
     * Administrador: acede também às rotas {@code /admin/**}.
     */
    ADMIN
}