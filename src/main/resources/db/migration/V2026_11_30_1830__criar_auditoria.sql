CREATE TABLE auditoria (
                           id               BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
                           utilizador_id    INT          NULL,
                           utilizador_email VARCHAR(150) NULL,
                           acao             VARCHAR(150) NOT NULL,
                           entidade         VARCHAR(50)  NOT NULL,
                           entidade_id      VARCHAR(50)  NULL,
                           detalhes         VARCHAR(500) NULL,
                           criado_em        DATETIME(6)  NOT NULL,
                           INDEX idx_auditoria_criado_em (criado_em),
                           INDEX idx_auditoria_entidade (entidade)
);