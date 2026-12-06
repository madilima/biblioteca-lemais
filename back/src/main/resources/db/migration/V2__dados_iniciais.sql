-- Dados de exemplo. As datas são relativas ao dia em que o banco é criado,
-- então os cenários de atraso e multa sempre existem ao subir um banco novo.

INSERT INTO livro (titulo, autor, isbn, categoria, status) VALUES
    ('Dom Casmurro',                        'Machado de Assis',         '9788535902771', 'COMUM',    'DISPONIVEL'),
    ('O Pequeno Príncipe',                  'Antoine de Saint-Exupéry', '9788595081512', 'COMUM',    'DISPONIVEL'),
    ('Fundamentos de Matemática Elementar', 'Gelson Iezzi',             '9788535716801', 'DIDATICO', 'DISPONIVEL'),
    ('Os Lusíadas - Edição de 1880',        'Luís de Camões',           '9788572327919', 'RARO',     'EMPRESTADO'),
    ('Memórias Póstumas de Brás Cubas',     'Machado de Assis',         '9788508133140', 'COMUM',    'INATIVO');

INSERT INTO usuario (nome, email, ativo) VALUES
    ('Ana Souza',     'ana@email.com',     true),
    ('Carlos Lima',   'carlos@email.com',  true),
    ('Beatriz Rocha', 'beatriz@email.com', false),
    ('Daniel Alves',  'daniel@email.com',  true);

-- Carlos está com "Os Lusíadas" (RARO, prazo de 3 dias) há 10 dias: 7 dias de atraso.
INSERT INTO emprestimo (livro_id, usuario_id, data_retirada, data_prevista_devolucao, data_devolucao, renovacoes, status)
VALUES ((SELECT id FROM livro WHERE isbn = '9788572327919'),
        (SELECT id FROM usuario WHERE email = 'carlos@email.com'),
        CURRENT_DATE - 10, CURRENT_DATE - 7, NULL, 0, 'EM_ABERTO');

-- Daniel devolveu "Dom Casmurro" (COMUM) com 4 dias de atraso e ainda não pagou a multa.
INSERT INTO emprestimo (livro_id, usuario_id, data_retirada, data_prevista_devolucao, data_devolucao, renovacoes, status)
VALUES ((SELECT id FROM livro WHERE isbn = '9788535902771'),
        (SELECT id FROM usuario WHERE email = 'daniel@email.com'),
        CURRENT_DATE - 30, CURRENT_DATE - 16, CURRENT_DATE - 12, 0, 'CONCLUIDO');

INSERT INTO multa (emprestimo_id, valor, data_geracao, data_pagamento, status)
VALUES ((SELECT e.id FROM emprestimo e JOIN usuario u ON u.id = e.usuario_id WHERE u.email = 'daniel@email.com'),
        2.00, CURRENT_DATE - 12, NULL, 'PENDENTE');
