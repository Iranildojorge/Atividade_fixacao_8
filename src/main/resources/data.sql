-- Dados iniciais para validação automática do esquema ORM no H2

INSERT INTO equipes (nome, setor, ativa, criado_em) VALUES
('Suporte Nível 1', 'Infraestrutura', true, CURRENT_TIMESTAMP),
('Redes e Conectividade', 'Infraestrutura', true, CURRENT_TIMESTAMP),
('Sistemas Corporativos', 'Aplicações', true, CURRENT_TIMESTAMP);

INSERT INTO categorias (nome, descricao, ativa, equipe_responsavel_id, criado_em) VALUES
('Hardware', 'Computadores, monitores, notebooks e periféricos', true, 1, CURRENT_TIMESTAMP),
('Impressoras', 'Instalação, manutenção e suprimentos de impressoras', true, 1, CURRENT_TIMESTAMP),
('Rede e Internet', 'Wi-Fi, cabeamento estruturado, switches e VPN', true, 2, CURRENT_TIMESTAMP),
('Sistemas Internos', 'ERP, portal acadêmico e permissões de acesso', true, 3, CURRENT_TIMESTAMP);

INSERT INTO usuarios (nome, matricula, email, setor, contato, perfil, equipe_id, ativo, criado_em) VALUES
('Administrador TI', 'ADM001', 'admin@uea.edu.br', 'Tecnologia da Informação', '92999990000', 'ADMIN', NULL, true, CURRENT_TIMESTAMP),
('Carlos Técnico', 'TEC001', 'tecnico1@uea.edu.br', 'Infraestrutura', '92999990001', 'TECNICO', 1, true, CURRENT_TIMESTAMP),
('Maria Financeiro', 'SOL001', 'maria.financeiro@uea.edu.br', 'Financeiro', '92999990002', 'SOLICITANTE', NULL, true, CURRENT_TIMESTAMP),
('Pedro RH', 'SOL002', 'pedro.rh@uea.edu.br', 'Recursos Humanos', '92999990003', 'SOLICITANTE', NULL, true, CURRENT_TIMESTAMP);

INSERT INTO chamados (
    protocolo, titulo, descricao, equipamento, setor, prioridade, status,
    diagnostico, solucao, data_abertura, data_encerramento,
    solicitante_id, tecnico_id, categoria_id, equipe_id
) VALUES
(
    'CH-20261209-0001',
    'Queda de rede cabeada no Financeiro',
    'Estações da sala 204 perderam conexão com a rede interna.',
    'SWITCH-FIN-02',
    'Financeiro',
    'ALTA',
    'ABERTO',
    NULL,
    NULL,
    CURRENT_TIMESTAMP,
    NULL,
    3,
    NULL,
    3,
    2
),
(
    'CH-20261209-0002',
    'Computador apresentando lentidão extrema',
    'Estação trava ao abrir planilhas e navegador durante o expediente.',
    'PC-RH-07',
    'Recursos Humanos',
    'MEDIA',
    'EM_ATENDIMENTO',
    'Disco com 98% de uso constante.',
    NULL,
    CURRENT_TIMESTAMP,
    NULL,
    4,
    2,
    1,
    1
);
