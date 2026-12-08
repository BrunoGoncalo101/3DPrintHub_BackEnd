-- Novos produtos nos materiais PETG, ABS e TPU (o catálogo só tinha PLA)
-- e associação de todos os produtos às cores do seu material.
-- O peso (gramas) é uma estimativa e é usado na reserva de stock das encomendas.
-- Idempotente: pode correr mais do que uma vez sem duplicar dados.

-- 1. Novos produtos
INSERT INTO produtos
    (nome, descricao, preco_base, imagem_url, dimensoes, ativo, categoria_id, material, peso_gramas)
SELECT v.nome, v.descricao, v.preco_base, v.imagem_url, v.dimensoes, TRUE,
       (SELECT c.id FROM categorias c WHERE c.nome = v.categoria ORDER BY c.id LIMIT 1),
       v.material, v.peso_gramas
FROM (
    SELECT 'Suporte de Mão para Anéis e Joias' AS nome,
           'Suporte decorativo em forma de mão para arrumar anéis, pulseiras e joias.' AS descricao,
           10.90 AS preco_base,
           '/images/products/suporte-para-garrafa.png' AS imagem_url,
           '10x10x22 cm' AS dimensoes,
           'Decoração' AS categoria,
           'PETG' AS material,
           120.00 AS peso_gramas
    UNION ALL
    SELECT 'Caixa Estanque',
           'Caixa resistente à água e ao impacto para proteger pequenos objetos.',
           13.50, '/images/products/caixa-estanque.png', '14x10x7 cm', 'Organização', 'PETG', 150.00
    UNION ALL
    SELECT 'Clip para Mangueira',
           'Clip robusto para fixar mangueiras e tubos em paredes e estruturas.',
           4.50, '/images/products/clip-para-mangueira.png', '6x4x3 cm', 'Casa e Escritório', 'PETG', 15.00
    UNION ALL
    SELECT 'Caixa para Raspberry Pi',
           'Caixa ventilada para Raspberry Pi, resistente ao calor e com acesso às portas.',
           15.90, '/images/products/caixa-para-raspberry-pi.png', '10x7x3 cm', 'Acessórios', 'ABS', 40.00
    UNION ALL
    SELECT 'Suporte de Telemóvel para Carro',
           'Suporte para telemóvel com braço ajustável, para o painel ou o para-brisas.',
           9.90, '/images/products/suporte-telemovel-carro.png', '8x6x10 cm', 'Acessórios', 'ABS', 60.00
    UNION ALL
    SELECT 'Base de Refrigeração para Portátil',
           'Base inclinada com ventilação que ajuda a manter o portátil mais fresco.',
           18.90, '/images/products/suporte-para-ventoinha.png', '30x24x5 cm', 'Casa e Escritório', 'ABS', 350.00
    UNION ALL
    SELECT 'Capa de Telemóvel Flexível',
           'Capa flexível e resistente a quedas, que se ajusta ao telemóvel.',
           12.50, '/images/products/capa-de-telemovel-flexivel.png', '16x8x1 cm', 'Acessórios', 'TPU', 25.00
    UNION ALL
    SELECT 'Pés Antiderrapantes',
           'Conjunto de pés flexíveis antiderrapantes para móveis e equipamentos.',
           4.99, '/images/products/pes-antiderrapantes.png', '3x3x1 cm', 'Casa e Escritório', 'TPU', 12.00
    UNION ALL
    SELECT 'Protetor de Cantos',
           'Protetor flexível para cantos de móveis e paredes.',
           5.50, '/images/products/protetor-de-cantos.png', '4x4x2 cm', 'Casa e Escritório', 'TPU', 10.00
) v
WHERE NOT EXISTS (SELECT 1 FROM produtos p WHERE p.nome = v.nome);

-- 2. Associar cada produto às cores disponíveis do material que tem
INSERT INTO produto_cores (produto_id, cor_id)
SELECT p.id, c.id
FROM produtos p
JOIN materiais m ON UPPER(m.nome) = UPPER(p.material)
JOIN cores c ON c.material_id = m.id
WHERE c.disponivel = TRUE
  AND NOT EXISTS (
      SELECT 1 FROM produto_cores pc
      WHERE pc.produto_id = p.id AND pc.cor_id = c.id
  );
