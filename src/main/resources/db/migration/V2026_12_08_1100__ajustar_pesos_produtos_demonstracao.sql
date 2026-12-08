-- Ajusta o peso (gramas) dos produtos de demonstração, usado na reserva de stock.
-- Só altera produtos que ainda têm o valor por defeito (50 g), para não sobrescrever pesos já definidos.
-- Os pesos são estimativas com base no tipo de peça e nas dimensões.
-- Idempotente: pode correr mais do que uma vez sem alterar nada de novo.

UPDATE produtos p
JOIN (
    SELECT '/images/products/vaso-geometrico.png' AS imagem_url, 120.00 AS peso_gramas
    UNION ALL SELECT '/images/products/suporte-para-telemovel.png', 45.00
    UNION ALL SELECT '/images/products/dragao-articulado.png', 70.00
    UNION ALL SELECT '/images/products/organizador-de-secretaria.png', 150.00
    UNION ALL SELECT '/images/products/porta-chaves-personalizavel.png', 8.00
    UNION ALL SELECT '/images/products/candeeiro-decorativo.png', 180.00
    UNION ALL SELECT '/images/products/miniatura-de-castelo.png', 200.00
    UNION ALL SELECT '/images/products/suporte-para-auscultadores.png', 110.00
    UNION ALL SELECT '/images/products/caixa-organizadora.png', 90.00
    UNION ALL SELECT '/images/products/suporte-para-comando.png', 60.00
) v ON p.imagem_url = v.imagem_url
SET p.peso_gramas = v.peso_gramas
WHERE p.peso_gramas = 50.00;
