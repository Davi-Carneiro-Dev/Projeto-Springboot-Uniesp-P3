INSERT INTO empresas (nome, slug, site, descricao)
SELECT dados.nome, dados.slug, dados.site, dados.descricao
FROM (VALUES
    ('Leque Tech', 'leque-tech', 'https://leque-tech.example.com', 'Desenvolvimento de produtos digitais.'),
    ('Dados Brasil', 'dados-brasil', 'https://dados-brasil.example.com', 'Análise de dados e inteligência de negócios.')
) AS dados(nome, slug, site, descricao)
WHERE NOT EXISTS (SELECT 1 FROM empresas)
ON CONFLICT (slug) DO NOTHING;

INSERT INTO tecnologias (nome)
VALUES ('Java'), ('Spring Boot'), ('React'), ('SQL')
ON CONFLICT (nome) DO NOTHING;

-- Use apenas os IDs gerados nesta execução para preservar as edições em vagas existentes.
WITH dados(titulo, descricao, area, senioridade, local, aceita_iniciante, empresa_slug, tecnologias) AS (
    VALUES
        ('Pessoa Desenvolvedora Java Júnior', 'Manutenção de APIs.', 'BACK_END', 'JUNIOR', 'Remoto', true, 'leque-tech',
         ARRAY['Java', 'Spring Boot']),
        ('Pessoa Desenvolvedora Front-end Pleno', 'Desenvolvimento de interfaces web.', 'FRONT_END', 'PLENO', 'São Paulo', false, 'leque-tech',
         ARRAY['React']),
        ('Estágio em Dados', 'Análise de dados e indicadores.', 'DADOS', 'ESTAGIO', 'Remoto', true, 'dados-brasil',
         ARRAY['SQL'])
), novas_vagas AS (
    INSERT INTO vagas (titulo, descricao, area, senioridade, local, aceita_iniciante, empresa_id, publicada_em)
    SELECT dados.titulo, dados.descricao, dados.area, dados.senioridade, dados.local,
           dados.aceita_iniciante, e.id, CURRENT_TIMESTAMP
    FROM dados
    JOIN empresas e ON e.slug = dados.empresa_slug
    WHERE NOT EXISTS (SELECT 1 FROM vagas)
    RETURNING id, titulo, empresa_id
)
INSERT INTO vaga_tecnologia (vaga_id, tecnologia_id)
SELECT v.id, t.id
FROM novas_vagas v
JOIN empresas e ON e.id = v.empresa_id
JOIN dados ON dados.titulo = v.titulo AND dados.empresa_slug = e.slug
CROSS JOIN LATERAL unnest(dados.tecnologias) AS nomes(nome)
JOIN tecnologias t ON t.nome = nomes.nome;

INSERT INTO pessoas (nome, email, perfil)
SELECT dados.nome, dados.email, dados.perfil
FROM (VALUES
    ('Maria da Silva', 'maria.silva@example.com', 'CANDIDATO'),
    ('João Souza', 'joao.souza@example.com', 'CANDIDATO')
) AS dados(nome, email, perfil)
WHERE NOT EXISTS (SELECT 1 FROM pessoas)
ON CONFLICT (email) DO NOTHING;

INSERT INTO candidaturas (pessoa_id, vaga_id, situacao, enviada_em)
SELECT p.id, v.id, 'ENVIADA', CURRENT_TIMESTAMP
FROM (VALUES
    ('maria.silva@example.com', 'Pessoa Desenvolvedora Java Júnior', 'leque-tech'),
    ('joao.souza@example.com', 'Estágio em Dados', 'dados-brasil')
) AS dados(email, titulo, empresa_slug)
JOIN pessoas p ON p.email = dados.email
JOIN vagas v ON v.titulo = dados.titulo
JOIN empresas e ON e.id = v.empresa_id AND e.slug = dados.empresa_slug
WHERE NOT EXISTS (SELECT 1 FROM candidaturas)
ON CONFLICT (pessoa_id, vaga_id) DO NOTHING;
