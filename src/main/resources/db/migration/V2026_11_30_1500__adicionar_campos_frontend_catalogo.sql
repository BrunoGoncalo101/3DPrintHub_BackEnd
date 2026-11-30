-- 1. Novos campos na tabela produtos
ALTER TABLE produtos
    ADD COLUMN material VARCHAR(50) NULL DEFAULT 'PLA',
    ADD COLUMN rating DECIMAL(3, 2) NULL DEFAULT 4.80,
    ADD COLUMN rating_count INT NULL DEFAULT 12,
    ADD COLUMN layer_height DECIMAL(4, 2) NULL DEFAULT 0.20,
    ADD COLUMN old_price DECIMAL(10, 2) NULL;

UPDATE produtos
SET material = COALESCE(material, 'PLA'),
    rating = COALESCE(rating, 4.80),
    rating_count = COALESCE(rating_count, 12),
    layer_height = COALESCE(layer_height, 0.20);

-- 2. Novos campos na tabela materiais
ALTER TABLE materiais
    ADD COLUMN descricao TEXT NULL,
    ADD COLUMN temperatura_impressao VARCHAR(50) NULL,
    ADD COLUMN resistencia VARCHAR(50) NULL,
    ADD COLUMN recomendado_para VARCHAR(255) NULL;

UPDATE materiais
SET descricao = 'Polímero biodegradável versátil, fácil de imprimir e com excelente acabamento superficial.',
    temperatura_impressao = '190–220 °C',
    resistencia = 'Média',
    recomendado_para = 'Peças decorativas, protótipos e objetos de uso diário'
WHERE UPPER(nome) LIKE '%PLA%' AND descricao IS NULL;

UPDATE materiais
SET descricao = 'Material técnico com boa resistência mecânica, térmica e química.',
    temperatura_impressao = '220–250 °C',
    resistencia = 'Alta',
    recomendado_para = 'Suportes funcionais, peças mecânicas e recipientes'
WHERE UPPER(nome) LIKE '%PETG%' AND descricao IS NULL;

UPDATE materiais
SET descricao = 'Termoplástico rígido de elevada durabilidade e resistência ao impacto e calor.',
    temperatura_impressao = '230–260 °C',
    resistencia = 'Muito Alta',
    recomendado_para = 'Componentes estruturais, caixas eletrónicas e peças expostas ao calor'
WHERE UPPER(nome) LIKE '%ABS%' AND descricao IS NULL;

UPDATE materiais
SET descricao = 'Filamento flexível e elástico com elevada absorção de impacto e abrasão.',
    temperatura_impressao = '210–235 °C',
    resistencia = 'Alta (Flexível)',
    recomendado_para = 'Capas protetoras, juntas, amortecedores e peças flexíveis'
WHERE UPPER(nome) LIKE '%TPU%' AND descricao IS NULL;

UPDATE materiais
SET descricao = COALESCE(descricao, 'Material técnico selecionado para impressão 3D de alta precisão.'),
    temperatura_impressao = COALESCE(temperatura_impressao, '200–240 °C'),
    resistencia = COALESCE(resistencia, 'Alta'),
    recomendado_para = COALESCE(recomendado_para, 'Protótipos funcionais e peças personalizadas')
WHERE descricao IS NULL;