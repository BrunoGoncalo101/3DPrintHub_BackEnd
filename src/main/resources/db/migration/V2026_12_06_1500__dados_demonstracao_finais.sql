-- Dados de demonstração finais (#109)
-- Só INSERTs e dois UPDATEs ao stock das cores; não altera migrações nem dados existentes.
-- Contas de demonstração: ver README / documentação do projeto (as passwords NÃO estão aqui, só o hash bcrypt).

-- 1. Contas de demonstração (só são criadas se o email ainda não existir)

INSERT INTO utilizadores (nome, email, password_hash, perfil, telefone, morada, ativo, termos_aceites_em, criado_em)
SELECT 'Admin Demonstração', 'demo.admin@3dprinthub.pt', '$2a$10$qIPrzzKypXqo0.LRVxHv0.xeh8ktyntqiUEIIT8jyjBzP20bnBshu', 'ADMIN', '910000001', 'Rua da Demonstração 1, 4560-001 Penafiel', TRUE, '2026-10-20 10:00:00', '2026-10-20 10:00:00'
WHERE NOT EXISTS (SELECT 1 FROM utilizadores WHERE email = 'demo.admin@3dprinthub.pt');

INSERT INTO utilizadores (nome, email, password_hash, perfil, telefone, morada, ativo, termos_aceites_em, criado_em)
SELECT 'Cliente Demo Um', 'demo.cliente1@3dprinthub.pt', '$2a$10$1Xfbno1Gn2HFNeJjP2pUAOZWu.Bfk9gLCmqZ2thYP0wZhmyGtVHhi', 'CUSTOMER', '910000002', 'Rua das Flores 25, 4560-123 Penafiel', TRUE, '2026-10-20 10:05:00', '2026-10-20 10:05:00'
WHERE NOT EXISTS (SELECT 1 FROM utilizadores WHERE email = 'demo.cliente1@3dprinthub.pt');

INSERT INTO utilizadores (nome, email, password_hash, perfil, telefone, morada, ativo, termos_aceites_em, criado_em)
SELECT 'Cliente Demo Dois', 'demo.cliente2@3dprinthub.pt', '$2a$10$YHYmWrzHJvrhymDy23GjHO2jH9xn/V2uaVdo1cA9gxKSFm4rxHxlO', 'CUSTOMER', '910000003', 'Avenida da Liberdade 100, 1250-140 Lisboa', TRUE, '2026-10-20 10:10:00', '2026-10-20 10:10:00'
WHERE NOT EXISTS (SELECT 1 FROM utilizadores WHERE email = 'demo.cliente2@3dprinthub.pt');


-- 2. Referências (por nome, para não depender de ids fixos)
SET @admin = (SELECT id FROM utilizadores WHERE email = 'demo.admin@3dprinthub.pt');
SET @c1 = (SELECT id FROM utilizadores WHERE email = 'demo.cliente1@3dprinthub.pt');
SET @c2 = (SELECT id FROM utilizadores WHERE email = 'demo.cliente2@3dprinthub.pt');

SET @mat_pla = (SELECT id FROM materiais WHERE nome = 'PLA' ORDER BY id LIMIT 1);
SET @mat_petg = (SELECT id FROM materiais WHERE nome = 'PETG' ORDER BY id LIMIT 1);
SET @mat_abs = (SELECT id FROM materiais WHERE nome = 'ABS' ORDER BY id LIMIT 1);
SET @mat_tpu = (SELECT id FROM materiais WHERE nome = 'TPU' ORDER BY id LIMIT 1);

SET @cor_pla_branco = (SELECT id FROM cores WHERE nome = 'Branco' AND material_id = @mat_pla ORDER BY id LIMIT 1);
SET @cor_pla_preto = (SELECT id FROM cores WHERE nome = 'Preto' AND material_id = @mat_pla ORDER BY id LIMIT 1);
SET @cor_pla_vermelho = (SELECT id FROM cores WHERE nome = 'Vermelho' AND material_id = @mat_pla ORDER BY id LIMIT 1);
SET @cor_petg_azul = (SELECT id FROM cores WHERE nome = 'Azul' AND material_id = @mat_petg ORDER BY id LIMIT 1);
SET @cor_petg_cinza = (SELECT id FROM cores WHERE nome = 'Cinza' AND material_id = @mat_petg ORDER BY id LIMIT 1);
SET @cor_abs_preto = (SELECT id FROM cores WHERE nome = 'Preto' AND material_id = @mat_abs ORDER BY id LIMIT 1);
SET @cor_tpu_preto = (SELECT id FROM cores WHERE nome = 'Preto' AND material_id = @mat_tpu ORDER BY id LIMIT 1);

-- 3. Stock das cores: só onde ainda está a 0 (não mexe em valores reais)
UPDATE cores SET stock_gramas = 1000.00 WHERE stock_gramas = 0.00;

-- 4. Encomendas, linhas e histórico (estados e portes seguem as regras do OrderService: portes grátis a partir de 50 €)

-- Encomenda 1: SHIPPED
INSERT INTO encomendas (utilizador_id, estado, total, morada_entrega, criada_em, portes, email_convidado, telemovel_convidado)
VALUES (@c1, 'SHIPPED', 25.96, 'Rua das Flores 25, 4560-123 Penafiel', '2026-10-22 10:15:00.000000', 4.99, NULL, NULL);
SET @o1 = LAST_INSERT_ID();
INSERT INTO linhas_encomenda (encomenda_id, produto_id, pedido_id, material_id, cor_id, quantidade, preco_unitario) VALUES (@o1, 1, NULL, @mat_pla, @cor_pla_branco, 1, 12.99);
INSERT INTO linhas_encomenda (encomenda_id, produto_id, pedido_id, material_id, cor_id, quantidade, preco_unitario) VALUES (@o1, 5, NULL, @mat_pla, @cor_pla_preto, 2, 3.99);
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o1, NULL, 'PENDING_PAYMENT', @c1, '2026-10-22 10:15:00.000000');
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o1, 'PENDING_PAYMENT', 'PAID', @c1, '2026-10-22 11:27:00.000000');
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o1, 'PAID', 'PRINTING', @admin, '2026-10-23 12:27:00.000000');
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o1, 'PRINTING', 'COMPLETED', @admin, '2026-10-26 12:27:00.000000');
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o1, 'COMPLETED', 'SHIPPED', @admin, '2026-10-27 14:27:00.000000');

-- Encomenda 2: SHIPPED
INSERT INTO encomendas (utilizador_id, estado, total, morada_entrega, criada_em, portes, email_convidado, telemovel_convidado)
VALUES (@c2, 'SHIPPED', 24.89, 'Avenida da Liberdade 100, 1250-140 Lisboa', '2026-10-24 18:40:00.000000', 4.99, NULL, NULL);
SET @o2 = LAST_INSERT_ID();
INSERT INTO linhas_encomenda (encomenda_id, produto_id, pedido_id, material_id, cor_id, quantidade, preco_unitario) VALUES (@o2, 3, NULL, @mat_petg, @cor_petg_azul, 1, 19.90);
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o2, NULL, 'PENDING_PAYMENT', @c2, '2026-10-24 18:40:00.000000');
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o2, 'PENDING_PAYMENT', 'PAID', @c2, '2026-10-24 19:52:00.000000');
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o2, 'PAID', 'PRINTING', @admin, '2026-10-25 20:52:00.000000');
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o2, 'PRINTING', 'COMPLETED', @admin, '2026-10-28 20:52:00.000000');
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o2, 'COMPLETED', 'SHIPPED', @admin, '2026-10-29 22:52:00.000000');

-- Encomenda 3: SHIPPED
INSERT INTO encomendas (utilizador_id, estado, total, morada_entrega, criada_em, portes, email_convidado, telemovel_convidado)
VALUES (@c1, 'SHIPPED', 47.39, 'Rua das Flores 25, 4560-123 Penafiel', '2026-10-29 09:05:00.000000', 4.99, NULL, NULL);
SET @o3 = LAST_INSERT_ID();
INSERT INTO linhas_encomenda (encomenda_id, produto_id, pedido_id, material_id, cor_id, quantidade, preco_unitario) VALUES (@o3, 6, NULL, @mat_abs, @cor_abs_preto, 1, 24.90);
INSERT INTO linhas_encomenda (encomenda_id, produto_id, pedido_id, material_id, cor_id, quantidade, preco_unitario) VALUES (@o3, 7, NULL, @mat_pla, @cor_pla_vermelho, 1, 17.50);
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o3, NULL, 'PENDING_PAYMENT', @c1, '2026-10-29 09:05:00.000000');
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o3, 'PENDING_PAYMENT', 'PAID', @c1, '2026-10-29 10:17:00.000000');
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o3, 'PAID', 'PRINTING', @admin, '2026-10-30 11:17:00.000000');
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o3, 'PRINTING', 'COMPLETED', @admin, '2026-11-02 11:17:00.000000');
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o3, 'COMPLETED', 'SHIPPED', @admin, '2026-11-03 13:17:00.000000');

-- Encomenda 4: SHIPPED
INSERT INTO encomendas (utilizador_id, estado, total, morada_entrega, criada_em, portes, email_convidado, telemovel_convidado)
VALUES (@c2, 'SHIPPED', 43.89, 'Avenida da Liberdade 100, 1250-140 Lisboa', '2026-11-03 21:30:00.000000', 4.99, NULL, NULL);
SET @o4 = LAST_INSERT_ID();
INSERT INTO linhas_encomenda (encomenda_id, produto_id, pedido_id, material_id, cor_id, quantidade, preco_unitario) VALUES (@o4, 4, NULL, @mat_petg, @cor_petg_cinza, 2, 14.50);
INSERT INTO linhas_encomenda (encomenda_id, produto_id, pedido_id, material_id, cor_id, quantidade, preco_unitario) VALUES (@o4, 9, NULL, @mat_pla, @cor_pla_branco, 1, 9.90);
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o4, NULL, 'PENDING_PAYMENT', @c2, '2026-11-03 21:30:00.000000');
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o4, 'PENDING_PAYMENT', 'PAID', @c2, '2026-11-03 22:42:00.000000');
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o4, 'PAID', 'PRINTING', @admin, '2026-11-04 23:42:00.000000');
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o4, 'PRINTING', 'COMPLETED', @admin, '2026-11-07 23:42:00.000000');
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o4, 'COMPLETED', 'SHIPPED', @admin, '2026-11-09 01:42:00.000000');

-- Encomenda 5: SHIPPED
INSERT INTO encomendas (utilizador_id, estado, total, morada_entrega, criada_em, portes, email_convidado, telemovel_convidado)
VALUES (NULL, 'SHIPPED', 19.99, 'Rua do Comércio 12, 4000-100 Porto', '2026-11-06 14:20:00.000000', 4.99, 'convidado.demo@exemplo.pt', '912345678');
SET @o5 = LAST_INSERT_ID();
INSERT INTO linhas_encomenda (encomenda_id, produto_id, pedido_id, material_id, cor_id, quantidade, preco_unitario) VALUES (@o5, 2, NULL, @mat_pla, @cor_pla_preto, 2, 7.50);
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o5, NULL, 'PENDING_PAYMENT', NULL, '2026-11-06 14:20:00.000000');
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o5, 'PENDING_PAYMENT', 'PAID', NULL, '2026-11-06 15:32:00.000000');
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o5, 'PAID', 'PRINTING', @admin, '2026-11-07 16:32:00.000000');
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o5, 'PRINTING', 'COMPLETED', @admin, '2026-11-10 16:32:00.000000');
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o5, 'COMPLETED', 'SHIPPED', @admin, '2026-11-11 18:32:00.000000');

-- Encomenda 6: CANCELLED
INSERT INTO encomendas (utilizador_id, estado, total, morada_entrega, criada_em, portes, email_convidado, telemovel_convidado)
VALUES (@c1, 'CANCELLED', 17.98, 'Rua das Flores 25, 4560-123 Penafiel', '2026-11-10 15:00:00.000000', 4.99, NULL, NULL);
SET @o6 = LAST_INSERT_ID();
INSERT INTO linhas_encomenda (encomenda_id, produto_id, pedido_id, material_id, cor_id, quantidade, preco_unitario) VALUES (@o6, 1, NULL, @mat_pla, @cor_pla_preto, 1, 12.99);
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o6, NULL, 'PENDING_PAYMENT', @c1, '2026-11-10 15:00:00.000000');
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o6, 'PENDING_PAYMENT', 'CANCELLED', @admin, '2026-11-11 11:00:00.000000');

-- Encomenda 7: COMPLETED
INSERT INTO encomendas (utilizador_id, estado, total, morada_entrega, criada_em, portes, email_convidado, telemovel_convidado)
VALUES (@c1, 'COMPLETED', 69.70, 'Rua das Flores 25, 4560-123 Penafiel', '2026-11-12 11:00:00.000000', 0.00, NULL, NULL);
SET @o7 = LAST_INSERT_ID();
INSERT INTO linhas_encomenda (encomenda_id, produto_id, pedido_id, material_id, cor_id, quantidade, preco_unitario) VALUES (@o7, 6, NULL, @mat_abs, @cor_abs_preto, 2, 24.90);
INSERT INTO linhas_encomenda (encomenda_id, produto_id, pedido_id, material_id, cor_id, quantidade, preco_unitario) VALUES (@o7, 3, NULL, @mat_pla, @cor_pla_vermelho, 1, 19.90);
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o7, NULL, 'PENDING_PAYMENT', @c1, '2026-11-12 11:00:00.000000');
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o7, 'PENDING_PAYMENT', 'PAID', @c1, '2026-11-12 12:12:00.000000');
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o7, 'PAID', 'PRINTING', @admin, '2026-11-13 13:12:00.000000');
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o7, 'PRINTING', 'COMPLETED', @admin, '2026-11-16 13:12:00.000000');

-- Encomenda 8: COMPLETED
INSERT INTO encomendas (utilizador_id, estado, total, morada_entrega, criada_em, portes, email_convidado, telemovel_convidado)
VALUES (@c2, 'COMPLETED', 25.48, 'Avenida da Liberdade 100, 1250-140 Lisboa', '2026-11-15 16:45:00.000000', 4.99, NULL, NULL);
SET @o8 = LAST_INSERT_ID();
INSERT INTO linhas_encomenda (encomenda_id, produto_id, pedido_id, material_id, cor_id, quantidade, preco_unitario) VALUES (@o8, 8, NULL, @mat_petg, @cor_petg_azul, 1, 11.99);
INSERT INTO linhas_encomenda (encomenda_id, produto_id, pedido_id, material_id, cor_id, quantidade, preco_unitario) VALUES (@o8, 10, NULL, @mat_tpu, @cor_tpu_preto, 1, 8.50);
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o8, NULL, 'PENDING_PAYMENT', @c2, '2026-11-15 16:45:00.000000');
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o8, 'PENDING_PAYMENT', 'PAID', @c2, '2026-11-15 17:57:00.000000');
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o8, 'PAID', 'PRINTING', @admin, '2026-11-16 18:57:00.000000');
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o8, 'PRINTING', 'COMPLETED', @admin, '2026-11-19 18:57:00.000000');

-- Encomenda 9: COMPLETED
INSERT INTO encomendas (utilizador_id, estado, total, morada_entrega, criada_em, portes, email_convidado, telemovel_convidado)
VALUES (@c1, 'COMPLETED', 22.49, 'Rua das Flores 25, 4560-123 Penafiel', '2026-11-19 19:10:00.000000', 4.99, NULL, NULL);
SET @o9 = LAST_INSERT_ID();
INSERT INTO linhas_encomenda (encomenda_id, produto_id, pedido_id, material_id, cor_id, quantidade, preco_unitario) VALUES (@o9, 7, NULL, @mat_petg, @cor_petg_cinza, 1, 17.50);
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o9, NULL, 'PENDING_PAYMENT', @c1, '2026-11-19 19:10:00.000000');
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o9, 'PENDING_PAYMENT', 'PAID', @c1, '2026-11-19 20:22:00.000000');
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o9, 'PAID', 'PRINTING', @admin, '2026-11-20 21:22:00.000000');
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o9, 'PRINTING', 'COMPLETED', @admin, '2026-11-23 21:22:00.000000');

-- Encomenda 10: PRINTING
INSERT INTO encomendas (utilizador_id, estado, total, morada_entrega, criada_em, portes, email_convidado, telemovel_convidado)
VALUES (@c2, 'PRINTING', 43.96, 'Avenida da Liberdade 100, 1250-140 Lisboa', '2026-11-23 10:30:00.000000', 4.99, NULL, NULL);
SET @o10 = LAST_INSERT_ID();
INSERT INTO linhas_encomenda (encomenda_id, produto_id, pedido_id, material_id, cor_id, quantidade, preco_unitario) VALUES (@o10, 1, NULL, @mat_pla, @cor_pla_branco, 3, 12.99);
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o10, NULL, 'PENDING_PAYMENT', @c2, '2026-11-23 10:30:00.000000');
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o10, 'PENDING_PAYMENT', 'PAID', @c2, '2026-11-23 11:42:00.000000');
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o10, 'PAID', 'PRINTING', @admin, '2026-11-24 12:42:00.000000');

-- Encomenda 11: PRINTING
INSERT INTO encomendas (utilizador_id, estado, total, morada_entrega, criada_em, portes, email_convidado, telemovel_convidado)
VALUES (@c1, 'PRINTING', 41.88, 'Rua das Flores 25, 4560-123 Penafiel', '2026-11-26 20:05:00.000000', 4.99, NULL, NULL);
SET @o11 = LAST_INSERT_ID();
INSERT INTO linhas_encomenda (encomenda_id, produto_id, pedido_id, material_id, cor_id, quantidade, preco_unitario) VALUES (@o11, 6, NULL, @mat_abs, @cor_abs_preto, 1, 24.90);
INSERT INTO linhas_encomenda (encomenda_id, produto_id, pedido_id, material_id, cor_id, quantidade, preco_unitario) VALUES (@o11, 8, NULL, @mat_pla, @cor_pla_preto, 1, 11.99);
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o11, NULL, 'PENDING_PAYMENT', @c1, '2026-11-26 20:05:00.000000');
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o11, 'PENDING_PAYMENT', 'PAID', @c1, '2026-11-26 21:17:00.000000');
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o11, 'PAID', 'PRINTING', @admin, '2026-11-27 22:17:00.000000');

-- Encomenda 12: CANCELLED
INSERT INTO encomendas (utilizador_id, estado, total, morada_entrega, criada_em, portes, email_convidado, telemovel_convidado)
VALUES (@c2, 'CANCELLED', 29.89, 'Avenida da Liberdade 100, 1250-140 Lisboa', '2026-11-27 18:30:00.000000', 4.99, NULL, NULL);
SET @o12 = LAST_INSERT_ID();
INSERT INTO linhas_encomenda (encomenda_id, produto_id, pedido_id, material_id, cor_id, quantidade, preco_unitario) VALUES (@o12, 6, NULL, @mat_abs, @cor_abs_preto, 1, 24.90);
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o12, NULL, 'PENDING_PAYMENT', @c2, '2026-11-27 18:30:00.000000');
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o12, 'PENDING_PAYMENT', 'PAID', @c2, '2026-11-27 19:42:00.000000');
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o12, 'PAID', 'CANCELLED', @admin, '2026-11-28 00:42:00.000000');

-- Encomenda 13: PRINTING
INSERT INTO encomendas (utilizador_id, estado, total, morada_entrega, criada_em, portes, email_convidado, telemovel_convidado)
VALUES (@c2, 'PRINTING', 51.77, 'Avenida da Liberdade 100, 1250-140 Lisboa', '2026-11-29 12:15:00.000000', 0.00, NULL, NULL);
SET @o13 = LAST_INSERT_ID();
INSERT INTO linhas_encomenda (encomenda_id, produto_id, pedido_id, material_id, cor_id, quantidade, preco_unitario) VALUES (@o13, 3, NULL, @mat_pla, @cor_pla_branco, 2, 19.90);
INSERT INTO linhas_encomenda (encomenda_id, produto_id, pedido_id, material_id, cor_id, quantidade, preco_unitario) VALUES (@o13, 5, NULL, @mat_pla, @cor_pla_vermelho, 3, 3.99);
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o13, NULL, 'PENDING_PAYMENT', @c2, '2026-11-29 12:15:00.000000');
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o13, 'PENDING_PAYMENT', 'PAID', @c2, '2026-11-29 13:27:00.000000');
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o13, 'PAID', 'PRINTING', @admin, '2026-11-30 14:27:00.000000');

-- Encomenda 14: PAID
INSERT INTO encomendas (utilizador_id, estado, total, morada_entrega, criada_em, portes, email_convidado, telemovel_convidado)
VALUES (@c1, 'PAID', 19.49, 'Rua das Flores 25, 4560-123 Penafiel', '2026-12-01 09:50:00.000000', 4.99, NULL, NULL);
SET @o14 = LAST_INSERT_ID();
INSERT INTO linhas_encomenda (encomenda_id, produto_id, pedido_id, material_id, cor_id, quantidade, preco_unitario) VALUES (@o14, 4, NULL, @mat_petg, @cor_petg_azul, 1, 14.50);
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o14, NULL, 'PENDING_PAYMENT', @c1, '2026-12-01 09:50:00.000000');
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o14, 'PENDING_PAYMENT', 'PAID', @c1, '2026-12-01 11:02:00.000000');

-- Encomenda 15: PAID
INSERT INTO encomendas (utilizador_id, estado, total, morada_entrega, criada_em, portes, email_convidado, telemovel_convidado)
VALUES (@c2, 'PAID', 41.79, 'Avenida da Liberdade 100, 1250-140 Lisboa', '2026-12-02 17:25:00.000000', 4.99, NULL, NULL);
SET @o15 = LAST_INSERT_ID();
INSERT INTO linhas_encomenda (encomenda_id, produto_id, pedido_id, material_id, cor_id, quantidade, preco_unitario) VALUES (@o15, 10, NULL, @mat_tpu, @cor_tpu_preto, 2, 8.50);
INSERT INTO linhas_encomenda (encomenda_id, produto_id, pedido_id, material_id, cor_id, quantidade, preco_unitario) VALUES (@o15, 9, NULL, @mat_pla, @cor_pla_preto, 2, 9.90);
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o15, NULL, 'PENDING_PAYMENT', @c2, '2026-12-02 17:25:00.000000');
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o15, 'PENDING_PAYMENT', 'PAID', @c2, '2026-12-02 18:37:00.000000');

-- Encomenda 16: PAID
INSERT INTO encomendas (utilizador_id, estado, total, morada_entrega, criada_em, portes, email_convidado, telemovel_convidado)
VALUES (@c1, 'PAID', 16.48, 'Rua das Flores 25, 4560-123 Penafiel', '2026-12-04 13:40:00.000000', 4.99, NULL, NULL);
SET @o16 = LAST_INSERT_ID();
INSERT INTO linhas_encomenda (encomenda_id, produto_id, pedido_id, material_id, cor_id, quantidade, preco_unitario) VALUES (@o16, 2, NULL, @mat_pla, @cor_pla_branco, 1, 7.50);
INSERT INTO linhas_encomenda (encomenda_id, produto_id, pedido_id, material_id, cor_id, quantidade, preco_unitario) VALUES (@o16, 5, NULL, @mat_pla, @cor_pla_branco, 1, 3.99);
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o16, NULL, 'PENDING_PAYMENT', @c1, '2026-12-04 13:40:00.000000');
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o16, 'PENDING_PAYMENT', 'PAID', @c1, '2026-12-04 14:52:00.000000');

-- Encomenda 17: PENDING_PAYMENT
INSERT INTO encomendas (utilizador_id, estado, total, morada_entrega, criada_em, portes, email_convidado, telemovel_convidado)
VALUES (@c2, 'PENDING_PAYMENT', 22.49, 'Avenida da Liberdade 100, 1250-140 Lisboa', '2026-12-05 22:10:00.000000', 4.99, NULL, NULL);
SET @o17 = LAST_INSERT_ID();
INSERT INTO linhas_encomenda (encomenda_id, produto_id, pedido_id, material_id, cor_id, quantidade, preco_unitario) VALUES (@o17, 7, NULL, @mat_pla, @cor_pla_vermelho, 1, 17.50);
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o17, NULL, 'PENDING_PAYMENT', @c2, '2026-12-05 22:10:00.000000');

-- Encomenda 18: PENDING_PAYMENT
INSERT INTO encomendas (utilizador_id, estado, total, morada_entrega, criada_em, portes, email_convidado, telemovel_convidado)
VALUES (NULL, 'PENDING_PAYMENT', 12.97, 'Rua do Comércio 12, 4000-100 Porto', '2026-12-06 09:00:00.000000', 4.99, 'convidado.demo@exemplo.pt', '912345678');
SET @o18 = LAST_INSERT_ID();
INSERT INTO linhas_encomenda (encomenda_id, produto_id, pedido_id, material_id, cor_id, quantidade, preco_unitario) VALUES (@o18, 5, NULL, @mat_pla, @cor_pla_preto, 2, 3.99);
INSERT INTO historico_encomendas (encomenda_id, estado_anterior, estado_novo, alterado_por, alterado_em) VALUES (@o18, NULL, 'PENDING_PAYMENT', NULL, '2026-12-06 09:00:00.000000');

-- 5. Pedidos personalizados (PENDING, APPROVED, REJECTED), com os ficheiros 3D de demonstração
INSERT INTO ficheiros_modelo (nome_original, caminho, tamanho_bytes, formato, volume_cm3, dimensao_x, dimensao_y, dimensao_z, utilizador_id, criado_em)
VALUES ('suporte_gopro.stl', 'uploads/demo/suporte_gopro.stl', 245760, 'STL', 29.80, 60.00, 40.00, 25.00, @c1, '2026-12-03 18:20:00.000000');
SET @f1 = LAST_INSERT_ID();
INSERT INTO ficheiros_modelo (nome_original, caminho, tamanho_bytes, formato, volume_cm3, dimensao_x, dimensao_y, dimensao_z, utilizador_id, criado_em)
VALUES ('engrenagem_v2.stl', 'uploads/demo/engrenagem_v2.stl', 98304, 'STL', 32.70, 45.00, 45.00, 12.00, @c2, '2026-11-24 11:05:00.000000');
SET @f2 = LAST_INSERT_ID();
INSERT INTO ficheiros_modelo (nome_original, caminho, tamanho_bytes, formato, volume_cm3, dimensao_x, dimensao_y, dimensao_z, utilizador_id, criado_em)
VALUES ('caixa_eletronica.3mf', 'uploads/demo/caixa_eletronica.3mf', 512000, '3MF', 77.00, 90.00, 60.00, 35.00, @c1, '2026-11-28 15:30:00.000000');
SET @f3 = LAST_INSERT_ID();

-- PENDING: reservou 74 g de PLA Preto (2 peças)
INSERT INTO pedidos_personalizados (ficheiro_id, material_id, cor_id, quantidade, infill_percent, estimated_price, final_price, status, rejection_reason, user_id, created_at, reserved_stock_grams, finished_at)
VALUES (@f1, @mat_pla, @cor_pla_preto, 2, 20, 1.85, NULL, 'PENDING', NULL, @c1, '2026-12-03 18:25:00', 74.00, NULL);
SET @p1 = LAST_INSERT_ID();
-- APPROVED: reservou 52 g de PETG Azul (1 peça)
INSERT INTO pedidos_personalizados (ficheiro_id, material_id, cor_id, quantidade, infill_percent, estimated_price, final_price, status, rejection_reason, user_id, created_at, reserved_stock_grams, finished_at)
VALUES (@f2, @mat_petg, @cor_petg_azul, 1, 30, 1.82, 2.50, 'APPROVED', NULL, @c2, '2026-11-24 11:10:00', 52.00, '2026-11-25 09:30:00');
SET @p2 = LAST_INSERT_ID();
-- REJECTED: stock devolvido (reservado = 0)
INSERT INTO pedidos_personalizados (ficheiro_id, material_id, cor_id, quantidade, infill_percent, estimated_price, final_price, status, rejection_reason, user_id, created_at, reserved_stock_grams, finished_at)
VALUES (@f3, @mat_abs, @cor_abs_preto, 1, 15, 3.20, NULL, 'REJECTED', 'Paredes demasiado finas para impressão em ABS. Sugerimos PETG.', @c1, '2026-11-28 15:35:00', 0.00, '2026-11-29 10:00:00');
SET @p3 = LAST_INSERT_ID();

-- Stock reservado pelos pedidos PENDING e APPROVED
UPDATE cores SET stock_gramas = stock_gramas - 74.00 WHERE id = @cor_pla_preto;
UPDATE cores SET stock_gramas = stock_gramas - 52.00 WHERE id = @cor_petg_azul;

-- 6. Notificações
INSERT INTO notificacoes (utilizador_id, titulo, mensagem, tipo, referencia_id, lida, criada_em) VALUES
(@c1, CONCAT('Atualização da Encomenda #', @o9), CONCAT('O estado da sua encomenda #', @o9, ' foi atualizado para: Concluída.'), 'ORDER_STATUS', @o9, TRUE, '2026-11-23 21:22:00'),
(@c1, CONCAT('Atualização da Encomenda #', @o11), CONCAT('O estado da sua encomenda #', @o11, ' foi atualizado para: Em impressão.'), 'ORDER_STATUS', @o11, FALSE, '2026-11-27 22:17:00'),
(@c1, CONCAT('Pedido Personalizado #', @p3, ' Rejeitado'), CONCAT('O seu pedido de impressão personalizada #', @p3, ' foi rejeitado. Motivo: Paredes demasiado finas para impressão em ABS. Sugerimos PETG.'), 'CUSTOM_REQUEST_STATUS', @p3, FALSE, '2026-11-29 10:00:00'),
(@c2, CONCAT('Atualização da Encomenda #', @o8), CONCAT('O estado da sua encomenda #', @o8, ' foi atualizado para: Concluída.'), 'ORDER_STATUS', @o8, TRUE, '2026-11-19 18:57:00'),
(@c2, CONCAT('Atualização da Encomenda #', @o13), CONCAT('O estado da sua encomenda #', @o13, ' foi atualizado para: Em impressão.'), 'ORDER_STATUS', @o13, FALSE, '2026-11-30 14:27:00'),
(@c2, CONCAT('Pedido Personalizado #', @p2, ' Aprovado'), CONCAT('O seu pedido de impressão personalizada #', @p2, ' foi aprovado e entrou na fila de produção. Preço final: 2.50 €.'), 'CUSTOM_REQUEST_STATUS', @p2, FALSE, '2026-11-25 09:30:00');
