-- =====================================================================
-- Dados de exemplo - Sistema de agendamento de viagens
-- H2 (2.x) - src/main/resources/data.sql (executa após o schema.sql)
-- Todos os dados são fictícios (CPFs gerados apenas para teste).
-- =====================================================================

-- ---------------------------------------------------------------------
-- UNIDADES
-- ---------------------------------------------------------------------
INSERT INTO unidades (cidade, uf) VALUES
    ('Pato Branco', 'PR'),
    ('Guarapuava', 'PR'),
    ('Cascavel', 'PR'),
    ('Ponta Grossa', 'PR'),
    ('Irati', 'PR'),
    ('Curitiba', 'PR');

-- ---------------------------------------------------------------------
-- FUNCIONÁRIOS (5 por unidade)
-- ---------------------------------------------------------------------
INSERT INTO funcionarios (cpf, nome, email, fone, id_unidade) VALUES
    ('30802300278', 'Carlos Eduardo Menezes', 'carlos.menezes@exemplo.com.br', '(46) 99755-7017', (SELECT id FROM unidades WHERE cidade = 'Pato Branco' AND uf = 'PR')),
    ('31575464578', 'Fernanda Lima Rocha', 'fernanda.rocha@exemplo.com.br', '(46) 98468-4381', (SELECT id FROM unidades WHERE cidade = 'Pato Branco' AND uf = 'PR')),
    ('55348639788', 'João Pedro Salvador', 'joao.salvador@exemplo.com.br', '(46) 99721-7879', (SELECT id FROM unidades WHERE cidade = 'Pato Branco' AND uf = 'PR')),
    ('71795795727', 'Mariana Becker Tonin', 'mariana.tonin@exemplo.com.br', '(46) 98829-2078', (SELECT id FROM unidades WHERE cidade = 'Pato Branco' AND uf = 'PR')),
    ('70328290408', 'Rafael Antunes Gomes', 'rafael.gomes@exemplo.com.br', '(46) 99085-9109', (SELECT id FROM unidades WHERE cidade = 'Pato Branco' AND uf = 'PR')),
    ('21160178402', 'Juliana Prestes Duarte', 'juliana.duarte@exemplo.com.br', '(42) 98822-9225', (SELECT id FROM unidades WHERE cidade = 'Guarapuava' AND uf = 'PR')),
    ('32885134470', 'Lucas Henrique Kovalski', 'lucas.kovalski@exemplo.com.br', '(42) 98336-6214', (SELECT id FROM unidades WHERE cidade = 'Guarapuava' AND uf = 'PR')),
    ('67571472113', 'Patrícia Nunes Batista', 'patricia.batista@exemplo.com.br', '(42) 99385-9068', (SELECT id FROM unidades WHERE cidade = 'Guarapuava' AND uf = 'PR')),
    ('66041410713', 'Marcos Vinícius Dal Pont', 'marcos.pont@exemplo.com.br', '(42) 99830-1973', (SELECT id FROM unidades WHERE cidade = 'Guarapuava' AND uf = 'PR')),
    ('42797708083', 'Aline Ferreira Cordeiro', 'aline.cordeiro@exemplo.com.br', '(42) 98971-2338', (SELECT id FROM unidades WHERE cidade = 'Guarapuava' AND uf = 'PR')),
    ('97397419089', 'Diego Schmidt Ramos', 'diego.ramos@exemplo.com.br', '(45) 98115-6457', (SELECT id FROM unidades WHERE cidade = 'Cascavel' AND uf = 'PR')),
    ('66509497441', 'Camila Zanella Pires', 'camila.pires@exemplo.com.br', '(45) 99123-1506', (SELECT id FROM unidades WHERE cidade = 'Cascavel' AND uf = 'PR')),
    ('66059680267', 'Bruno Cesar Tavares', 'bruno.tavares@exemplo.com.br', '(45) 98514-5086', (SELECT id FROM unidades WHERE cidade = 'Cascavel' AND uf = 'PR')),
    ('78553957500', 'Renata Oliveira Mattos', 'renata.mattos@exemplo.com.br', '(45) 98005-6822', (SELECT id FROM unidades WHERE cidade = 'Cascavel' AND uf = 'PR')),
    ('35028196532', 'Thiago Wagner Lopes', 'thiago.lopes@exemplo.com.br', '(45) 99791-3109', (SELECT id FROM unidades WHERE cidade = 'Cascavel' AND uf = 'PR')),
    ('51557989737', 'Vanessa Kruger Moreira', 'vanessa.moreira@exemplo.com.br', '(42) 99171-2990', (SELECT id FROM unidades WHERE cidade = 'Ponta Grossa' AND uf = 'PR')),
    ('69012723914', 'Gustavo Alves Pacheco', 'gustavo.pacheco@exemplo.com.br', '(42) 99114-6278', (SELECT id FROM unidades WHERE cidade = 'Ponta Grossa' AND uf = 'PR')),
    ('56388187900', 'Larissa Dias Machado', 'larissa.machado@exemplo.com.br', '(42) 98320-6550', (SELECT id FROM unidades WHERE cidade = 'Ponta Grossa' AND uf = 'PR')),
    ('79960452409', 'Felipe Andrade Souza', 'felipe.souza@exemplo.com.br', '(42) 98731-4059', (SELECT id FROM unidades WHERE cidade = 'Ponta Grossa' AND uf = 'PR')),
    ('07931143140', 'Beatriz Hoffmann Costa', 'beatriz.costa@exemplo.com.br', '(42) 99626-8275', (SELECT id FROM unidades WHERE cidade = 'Ponta Grossa' AND uf = 'PR')),
    ('82352905613', 'Eduardo Sampaio Neto', 'eduardo.neto@exemplo.com.br', '(42) 98462-7879', (SELECT id FROM unidades WHERE cidade = 'Irati' AND uf = 'PR')),
    ('25928277733', 'Tatiane Rodrigues Leal', 'tatiane.leal@exemplo.com.br', '(42) 98957-3802', (SELECT id FROM unidades WHERE cidade = 'Irati' AND uf = 'PR')),
    ('61647307597', 'André Luiz Wojciechowski', 'andre.wojciechowski@exemplo.com.br', '(42) 98828-3770', (SELECT id FROM unidades WHERE cidade = 'Irati' AND uf = 'PR')),
    ('09097705738', 'Priscila Martins Vaz', 'priscila.vaz@exemplo.com.br', '(42) 99815-8600', (SELECT id FROM unidades WHERE cidade = 'Irati' AND uf = 'PR')),
    ('94677681279', 'Henrique Bonato Ribeiro', 'henrique.ribeiro@exemplo.com.br', '(42) 99369-6129', (SELECT id FROM unidades WHERE cidade = 'Irati' AND uf = 'PR')),
    ('77597813341', 'Sabrina Mello Cardoso', 'sabrina.cardoso@exemplo.com.br', '(41) 98348-9289', (SELECT id FROM unidades WHERE cidade = 'Curitiba' AND uf = 'PR')),
    ('61655742469', 'Rodrigo Fagundes Lima', 'rodrigo.lima@exemplo.com.br', '(41) 99846-7784', (SELECT id FROM unidades WHERE cidade = 'Curitiba' AND uf = 'PR')),
    ('14342944200', 'Cláudia Stein Barros', 'claudia.barros@exemplo.com.br', '(41) 98919-9367', (SELECT id FROM unidades WHERE cidade = 'Curitiba' AND uf = 'PR')),
    ('32781336688', 'Vinícius Prado Teixeira', 'vinicius.teixeira@exemplo.com.br', '(41) 98452-5698', (SELECT id FROM unidades WHERE cidade = 'Curitiba' AND uf = 'PR')),
    ('67673565579', 'Isabela Fontana Araújo', 'isabela.araujo@exemplo.com.br', '(41) 98774-6384', (SELECT id FROM unidades WHERE cidade = 'Curitiba' AND uf = 'PR'));

-- ---------------------------------------------------------------------
-- CARROS (2 por unidade)
-- ---------------------------------------------------------------------
INSERT INTO carros (placa, fabricante, modelo, ano, combustivel, id_unidade) VALUES
    ('YLD2S28', 'Fiat', 'Argo', 2023, 'flex', (SELECT id FROM unidades WHERE cidade = 'Pato Branco' AND uf = 'PR')),
    ('YHV1F88', 'Volkswagen', 'Polo', 2024, 'flex', (SELECT id FROM unidades WHERE cidade = 'Pato Branco' AND uf = 'PR')),
    ('TZK4G30', 'Chevrolet', 'Onix', 2022, 'flex', (SELECT id FROM unidades WHERE cidade = 'Guarapuava' AND uf = 'PR')),
    ('SJS2H62', 'Toyota', 'Corolla', 2023, 'hibrido', (SELECT id FROM unidades WHERE cidade = 'Guarapuava' AND uf = 'PR')),
    ('MFT3U68', 'Renault', 'Duster', 2021, 'flex', (SELECT id FROM unidades WHERE cidade = 'Cascavel' AND uf = 'PR')),
    ('WXZ5W14', 'Hyundai', 'HB20', 2024, 'flex', (SELECT id FROM unidades WHERE cidade = 'Cascavel' AND uf = 'PR')),
    ('WBJ0H04', 'Fiat', 'Toro', 2022, 'diesel', (SELECT id FROM unidades WHERE cidade = 'Ponta Grossa' AND uf = 'PR')),
    ('MNL8K75', 'Volkswagen', 'Nivus', 2023, 'flex', (SELECT id FROM unidades WHERE cidade = 'Ponta Grossa' AND uf = 'PR')),
    ('XVL5M53', 'Chevrolet', 'Spin', 2021, 'flex', (SELECT id FROM unidades WHERE cidade = 'Irati' AND uf = 'PR')),
    ('XUX6A60', 'Toyota', 'Hilux', 2022, 'diesel', (SELECT id FROM unidades WHERE cidade = 'Irati' AND uf = 'PR')),
    ('VXH6Z08', 'Jeep', 'Renegade', 2023, 'flex', (SELECT id FROM unidades WHERE cidade = 'Curitiba' AND uf = 'PR')),
    ('YFP2D07', 'BYD', 'Dolphin', 2025, 'eletrico', (SELECT id FROM unidades WHERE cidade = 'Curitiba' AND uf = 'PR'));

-- ---------------------------------------------------------------------
-- VIAGENS (ids explícitos de 1 a 19, usados por caronas e etapas abaixo)
-- ---------------------------------------------------------------------
INSERT INTO viagens (id, motivo, local, data_inicio, data_retorno, cidade_destino, uf_destino, id_motorista, id_carro) VALUES
    -- Pato Branco
    (1, 'Treinamento de instrutores', 'Empresa parceira', '2026-01-12 08:30:00-03:00', '2026-01-14 19:00:00-03:00', 'Guarapuava', 'PR',
        (SELECT id FROM funcionarios WHERE cpf = '30802300278'), (SELECT id FROM carros WHERE placa = 'YHV1F88')),
    (2, 'Capacitação em metodologia de ensino', 'Escola parceira', '2026-05-27 06:30:00-03:00', '2026-05-27 18:30:00-03:00', 'Campo Grande', 'MS',
        (SELECT id FROM funcionarios WHERE cpf = '70328290408'), (SELECT id FROM carros WHERE placa = 'YLD2S28')),
    (3, 'Entrega de equipamentos de laboratório', 'Centro de convenções', '2026-09-23 07:30:00-03:00', '2026-09-23 19:00:00-03:00', 'Foz do Iguaçu', 'PR',
        (SELECT id FROM funcionarios WHERE cpf = '71795795727'), (SELECT id FROM carros WHERE placa = 'YHV1F88')),
    -- Guarapuava
    (4, 'Participação em feira de tecnologia', 'Hotel e centro de eventos', '2026-02-16 06:00:00-03:00', '2026-02-16 19:00:00-03:00', 'Francisco Beltrão', 'PR',
        (SELECT id FROM funcionarios WHERE cpf = '42797708083'), (SELECT id FROM carros WHERE placa = 'SJS2H62')),
    (5, 'Reunião com a direção regional', 'Sede regional', '2026-04-27 07:00:00-03:00', '2026-04-28 20:30:00-03:00', 'Florianópolis', 'SC',
        (SELECT id FROM funcionarios WHERE cpf = '66041410713'), (SELECT id FROM carros WHERE placa = 'SJS2H62')),
    (6, 'Reunião com a direção regional', 'Centro de convenções', '2026-08-10 07:00:00-03:00', '2026-08-10 17:00:00-03:00', 'Paranaguá', 'PR',
        (SELECT id FROM funcionarios WHERE cpf = '42797708083'), (SELECT id FROM carros WHERE placa = 'TZK4G30')),
    -- Cascavel
    (7, 'Reunião de coordenação pedagógica', 'Centro de convenções', '2026-02-02 07:30:00-03:00', '2026-02-02 20:30:00-03:00', 'Joinville', 'SC',
        (SELECT id FROM funcionarios WHERE cpf = '78553957500'), (SELECT id FROM carros WHERE placa = 'WXZ5W14')),
    (8, 'Auditoria de qualidade', 'Centro de convenções', '2026-04-20 07:30:00-03:00', '2026-04-20 18:00:00-03:00', 'Chapecó', 'SC',
        (SELECT id FROM funcionarios WHERE cpf = '97397419089'), (SELECT id FROM carros WHERE placa = 'MFT3U68')),
    (9, 'Capacitação em metodologia de ensino', 'Centro de convenções', '2026-09-14 08:00:00-03:00', '2026-09-15 17:30:00-03:00', 'São Paulo', 'SP',
        (SELECT id FROM funcionarios WHERE cpf = '35028196532'), (SELECT id FROM carros WHERE placa = 'WXZ5W14')),
    -- Ponta Grossa
    (10, 'Capacitação em metodologia de ensino', 'Hotel e centro de eventos', '2026-02-09 08:00:00-03:00', '2026-02-09 18:00:00-03:00', 'Umuarama', 'PR',
        (SELECT id FROM funcionarios WHERE cpf = '56388187900'), (SELECT id FROM carros WHERE placa = 'WBJ0H04')),
    (11, 'Treinamento de instrutores', 'Empresa parceira', '2026-04-27 07:30:00-03:00', '2026-04-27 20:00:00-03:00', 'Foz do Iguaçu', 'PR',
        (SELECT id FROM funcionarios WHERE cpf = '56388187900'), (SELECT id FROM carros WHERE placa = 'MNL8K75')),
    (12, 'Participação em feira de tecnologia', 'Escola parceira', '2026-07-28 08:00:00-03:00', '2026-07-30 19:00:00-03:00', 'Francisco Beltrão', 'PR',
        (SELECT id FROM funcionarios WHERE cpf = '56388187900'), (SELECT id FROM carros WHERE placa = 'MNL8K75')),
    (13, 'Participação em feira de tecnologia', 'Centro de convenções', '2026-09-14 07:00:00-03:00', '2026-09-14 18:30:00-03:00', 'Porto Alegre', 'RS',
        (SELECT id FROM funcionarios WHERE cpf = '69012723914'), (SELECT id FROM carros WHERE placa = 'WBJ0H04')),
    -- Irati
    (14, 'Entrega de equipamentos de laboratório', 'Escola parceira', '2026-02-16 07:30:00-03:00', '2026-02-16 20:00:00-03:00', 'Umuarama', 'PR',
        (SELECT id FROM funcionarios WHERE cpf = '82352905613'), (SELECT id FROM carros WHERE placa = 'XVL5M53')),
    (15, 'Reunião com a direção regional', 'Hotel e centro de eventos', '2026-06-01 06:00:00-03:00', '2026-06-02 17:30:00-03:00', 'Foz do Iguaçu', 'PR',
        (SELECT id FROM funcionarios WHERE cpf = '82352905613'), (SELECT id FROM carros WHERE placa = 'XVL5M53')),
    (16, 'Reunião com a direção regional', 'Escola parceira', '2026-10-12 08:00:00-03:00', '2026-10-13 20:30:00-03:00', 'Porto Alegre', 'RS',
        (SELECT id FROM funcionarios WHERE cpf = '61647307597'), (SELECT id FROM carros WHERE placa = 'XVL5M53')),
    -- Curitiba
    (17, 'Reunião com a direção regional', 'Empresa parceira', '2026-03-04 07:00:00-03:00', '2026-03-06 18:00:00-03:00', 'Cascavel', 'PR',
        (SELECT id FROM funcionarios WHERE cpf = '32781336688'), (SELECT id FROM carros WHERE placa = 'YFP2D07')),
    (18, 'Banca de avaliação de projetos', 'Parque tecnológico', '2026-04-13 06:30:00-03:00', '2026-04-13 20:30:00-03:00', 'Paranaguá', 'PR',
        (SELECT id FROM funcionarios WHERE cpf = '77597813341'), (SELECT id FROM carros WHERE placa = 'VXH6Z08')),
    (19, 'Treinamento de instrutores', 'Centro de convenções', '2026-10-19 08:30:00-03:00', '2026-10-20 17:00:00-03:00', 'São Paulo', 'SP',
        (SELECT id FROM funcionarios WHERE cpf = '32781336688'), (SELECT id FROM carros WHERE placa = 'VXH6Z08'));

-- Como os ids das viagens foram informados manualmente, avança o contador
-- para que novos cadastros (via aplicação) comecem em 20.
ALTER TABLE viagens ALTER COLUMN id RESTART WITH 20;

-- ---------------------------------------------------------------------
-- CARONAS
-- ---------------------------------------------------------------------
INSERT INTO caronas (id_viagem, id_funcionario) VALUES
    (1,  (SELECT id FROM funcionarios WHERE cpf = '31575464578')),
    (1,  (SELECT id FROM funcionarios WHERE cpf = '70328290408')),
    (3,  (SELECT id FROM funcionarios WHERE cpf = '31575464578')),
    (3,  (SELECT id FROM funcionarios WHERE cpf = '70328290408')),
    (5,  (SELECT id FROM funcionarios WHERE cpf = '42797708083')),
    (5,  (SELECT id FROM funcionarios WHERE cpf = '67571472113')),
    (6,  (SELECT id FROM funcionarios WHERE cpf = '32885134470')),
    (6,  (SELECT id FROM funcionarios WHERE cpf = '21160178402')),
    (8,  (SELECT id FROM funcionarios WHERE cpf = '78553957500')),
    (8,  (SELECT id FROM funcionarios WHERE cpf = '35028196532')),
    (9,  (SELECT id FROM funcionarios WHERE cpf = '66509497441')),
    (9,  (SELECT id FROM funcionarios WHERE cpf = '97397419089')),
    (9,  (SELECT id FROM funcionarios WHERE cpf = '78553957500')),
    (10, (SELECT id FROM funcionarios WHERE cpf = '51557989737')),
    (10, (SELECT id FROM funcionarios WHERE cpf = '69012723914')),
    (11, (SELECT id FROM funcionarios WHERE cpf = '69012723914')),
    (13, (SELECT id FROM funcionarios WHERE cpf = '56388187900')),
    (13, (SELECT id FROM funcionarios WHERE cpf = '79960452409')),
    (15, (SELECT id FROM funcionarios WHERE cpf = '61647307597')),
    (15, (SELECT id FROM funcionarios WHERE cpf = '25928277733')),
    (15, (SELECT id FROM funcionarios WHERE cpf = '94677681279')),
    (17, (SELECT id FROM funcionarios WHERE cpf = '67673565579')),
    (17, (SELECT id FROM funcionarios WHERE cpf = '14342944200')),
    (18, (SELECT id FROM funcionarios WHERE cpf = '67673565579')),
    (18, (SELECT id FROM funcionarios WHERE cpf = '14342944200')),
    (18, (SELECT id FROM funcionarios WHERE cpf = '61655742469')),
    (19, (SELECT id FROM funcionarios WHERE cpf = '77597813341')),
    (19, (SELECT id FROM funcionarios WHERE cpf = '61655742469'));

-- ---------------------------------------------------------------------
-- ETAPAS
-- ---------------------------------------------------------------------
INSERT INTO etapas (viagem_id, data_chegada, data_saida, motivo, local, cidade, uf) VALUES
    (1,  '2026-01-12 10:30:00-03:00', '2026-01-12 11:30:00-03:00', 'Parada para almoço e descanso', 'Escritório parceiro', 'Irati', 'PR'),
    (1,  '2026-01-12 15:30:00-03:00', '2026-01-12 16:30:00-03:00', 'Reunião rápida com parceiro', 'Restaurante de beira de estrada', 'Jaguariaíva', 'PR'),
    (3,  '2026-09-23 13:00:00-03:00', '2026-09-23 14:00:00-03:00', 'Retirada de material', 'Escritório parceiro', 'Mallet', 'PR'),
    (3,  '2026-09-23 14:30:00-03:00', '2026-09-23 15:30:00-03:00', 'Reunião rápida com parceiro', 'Empresa parceira', 'Cruz Machado', 'PR'),
    (3,  '2026-09-23 16:00:00-03:00', '2026-09-23 17:00:00-03:00', 'Reunião rápida com parceiro', 'Centro de distribuição', 'Campo Largo', 'PR'),
    (4,  '2026-02-16 09:00:00-03:00', '2026-02-16 10:00:00-03:00', 'Reunião rápida com parceiro', 'Escritório parceiro', 'Laranjeiras do Sul', 'PR'),
    (4,  '2026-02-16 14:00:00-03:00', '2026-02-16 15:30:00-03:00', 'Reunião rápida com parceiro', 'Restaurante de beira de estrada', 'Jaguariaíva', 'PR'),
    (5,  '2026-04-27 14:30:00-03:00', '2026-04-27 16:00:00-03:00', 'Abastecimento e descanso', 'Escritório parceiro', 'Campo Largo', 'PR'),
    (5,  '2026-04-28 14:30:00-03:00', '2026-04-28 16:00:00-03:00', 'Abastecimento e descanso', 'Restaurante de beira de estrada', 'Cruz Machado', 'PR'),
    (6,  '2026-08-10 13:30:00-03:00', '2026-08-10 15:00:00-03:00', 'Reunião rápida com parceiro', 'Restaurante de beira de estrada', 'Cruz Machado', 'PR'),
    (6,  '2026-08-10 15:30:00-03:00', '2026-08-10 17:00:00-03:00', 'Parada para almoço e descanso', 'Empresa parceira', 'Candói', 'PR'),
    (7,  '2026-02-02 09:30:00-03:00', '2026-02-02 11:00:00-03:00', 'Visita a empresa parceira', 'Empresa parceira', 'Guarapuava', 'PR'),
    (7,  '2026-02-02 15:00:00-03:00', '2026-02-02 16:00:00-03:00', 'Visita a empresa parceira', 'Escritório parceiro', 'Ponta Grossa', 'PR'),
    (9,  '2026-09-14 10:30:00-03:00', '2026-09-14 11:30:00-03:00', 'Parada para almoço e descanso', 'Restaurante de beira de estrada', 'Cruz Machado', 'PR'),
    (9,  '2026-09-15 10:00:00-03:00', '2026-09-15 11:30:00-03:00', 'Reunião rápida com parceiro', 'Escritório parceiro', 'Palmeira', 'PR'),
    (10, '2026-02-09 12:30:00-03:00', '2026-02-09 13:30:00-03:00', 'Parada para almoço e descanso', 'Escritório parceiro', 'Palmeira', 'PR'),
    (10, '2026-02-09 14:00:00-03:00', '2026-02-09 15:00:00-03:00', 'Parada para almoço e descanso', 'Restaurante de beira de estrada', 'Realeza', 'PR'),
    (10, '2026-02-09 16:00:00-03:00', '2026-02-09 17:30:00-03:00', 'Reunião rápida com parceiro', 'Centro de distribuição', 'Medianeira', 'PR'),
    (11, '2026-04-27 12:30:00-03:00', '2026-04-27 13:30:00-03:00', 'Reunião rápida com parceiro', 'Escritório parceiro', 'Cascavel', 'PR'),
    (12, '2026-07-28 16:00:00-03:00', '2026-07-28 17:00:00-03:00', 'Abastecimento e descanso', 'Escritório parceiro', 'Cruz Machado', 'PR'),
    (13, '2026-09-14 12:30:00-03:00', '2026-09-14 13:30:00-03:00', 'Visita a empresa parceira', 'Posto de serviço', 'Irati', 'PR'),
    (13, '2026-09-14 15:30:00-03:00', '2026-09-14 17:00:00-03:00', 'Abastecimento e descanso', 'Escritório parceiro', 'Medianeira', 'PR'),
    (15, '2026-06-02 15:30:00-03:00', '2026-06-02 16:30:00-03:00', 'Retirada de material', 'Posto de serviço', 'Cruz Machado', 'PR'),
    (18, '2026-04-13 16:30:00-03:00', '2026-04-13 17:30:00-03:00', 'Abastecimento e descanso', 'Empresa parceira', 'Cruz Machado', 'PR'),
    (19, '2026-10-19 13:30:00-03:00', '2026-10-19 15:00:00-03:00', 'Reunião rápida com parceiro', 'Escritório parceiro', 'Jaguariaíva', 'PR');
