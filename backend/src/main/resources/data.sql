-- Carga inicial (docs/modelo-de-dados.md). Executada a cada inicialização, depois que o Hibernate
-- cria as tabelas. Cada tabela só é carregada quando está vazia, para não desfazer alterações do usuário.

INSERT INTO TIPOLOGRADOURO (TLNCODG, TLCDESC)
SELECT * FROM (VALUES (1, 'Rua'), (2, 'Avenida'), (3, 'Alameda'), (4, 'Travessa')) AS carga
WHERE NOT EXISTS (SELECT 1 FROM TIPOLOGRADOURO);

INSERT INTO RELACAO (RENCODG, RECDESC)
SELECT * FROM (VALUES
    (1, 'Usuário'),
    (2, 'Startup'),
    (3, 'Responsável'),
    (4, 'Investidor'),
    (5, 'Gerente'),
    (6, 'Coordenador'),
    (7, 'Analista/Consultor'),
    (99, 'Admin. do Sistema')) AS carga
WHERE NOT EXISTS (SELECT 1 FROM RELACAO);

INSERT INTO SEGMENTO (SGNCODG, SGCDESC)
SELECT * FROM (VALUES
    (1, 'Educação'),
    (2, 'Agronegócio'),
    (3, 'Comércio'),
    (4, 'Saúde'),
    (5, 'Varejo'),
    (6, 'Turismo'),
    (7, 'Games')) AS carga
WHERE NOT EXISTS (SELECT 1 FROM SEGMENTO);

INSERT INTO FASE (FSNCODG, FSCDESC, FSNORD)
SELECT * FROM (VALUES
    (1, 'Ideia', 1),
    (2, 'Viabilidade Financeira', 2),
    (3, 'Tração', 5),
    (4, 'Operação/Venda', 4),
    (5, 'Teste de Produto', 3)) AS carga
WHERE NOT EXISTS (SELECT 1 FROM FASE);

INSERT INTO SOLUCAO (SLNCODG, SLCDESC)
SELECT * FROM (VALUES
    (1, 'Proposta'),
    (2, 'Evento'),
    (3, 'Curso'),
    (4, 'Programa Especial'),
    (5, 'Edital'),
    (6, 'Parceria'),
    (7, 'Capacitação'),
    (8, 'Mentoria'),
    (9, 'Reunião')) AS carga
WHERE NOT EXISTS (SELECT 1 FROM SOLUCAO);

INSERT INTO ESTADO (ESCUF, ESCDESC)
SELECT * FROM (VALUES
    ('AC', 'Acre'), ('AL', 'Alagoas'), ('AP', 'Amapá'), ('AM', 'Amazonas'), ('BA', 'Bahia'),
    ('CE', 'Ceará'), ('DF', 'Distrito Federal'), ('ES', 'Espírito Santo'), ('GO', 'Goiás'),
    ('MA', 'Maranhão'), ('MT', 'Mato Grosso'), ('MS', 'Mato Grosso do Sul'), ('MG', 'Minas Gerais'),
    ('PA', 'Pará'), ('PB', 'Paraíba'), ('PR', 'Paraná'), ('PE', 'Pernambuco'), ('PI', 'Piauí'),
    ('RJ', 'Rio de Janeiro'), ('RN', 'Rio Grande do Norte'), ('RS', 'Rio Grande do Sul'),
    ('RO', 'Rondônia'), ('RR', 'Roraima'), ('SC', 'Santa Catarina'), ('SP', 'São Paulo'),
    ('SE', 'Sergipe'), ('TO', 'Tocantins')) AS carga
WHERE NOT EXISTS (SELECT 1 FROM ESTADO);

-- Daqui em diante, o JOIN com a tabela pai ignora as linhas cujo pai não está cadastrado.

INSERT INTO CIDADE (CDCUF, CDNCODG, CDCDESC)
SELECT carga.* FROM (VALUES
    ('PE', 1, 'Petrolina'),
    ('PE', 2, 'Recife'),
    ('BA', 1, 'Juazeiro'),
    ('BA', 2, 'Salvador')) AS carga (uf, codigo, descricao)
JOIN ESTADO ON ESCUF = carga.uf
WHERE NOT EXISTS (SELECT 1 FROM CIDADE);

INSERT INTO BAIRRO (BRCUF, BRNCGCD, BRNCODG, BRCDESC)
SELECT carga.* FROM (VALUES
    ('PE', 1, 1, 'Centro'),
    ('PE', 1, 2, 'Areia Branca'),
    ('PE', 1, 3, 'Vila Eduardo'),
    ('PE', 2, 1, 'Centro'),
    ('BA', 1, 1, 'Centro'),
    ('BA', 1, 2, 'Cajueiro'),
    ('BA', 1, 3, 'Lomanto JR'),
    ('BA', 2, 1, 'Centro'),
    ('BA', 2, 2, 'Barra')) AS carga (uf, cidade, codigo, descricao)
JOIN CIDADE ON CDCUF = carga.uf AND CDNCODG = carga.cidade
WHERE NOT EXISTS (SELECT 1 FROM BAIRRO);

INSERT INTO LOGRADOURO (LGCCEP, LGCDESC, LGCUF, LGNCGCD, LGNCGBR, LGNCGTL)
SELECT carga.* FROM (VALUES
    ('56328903', 'Campus Universitário', 'PE', 1, 3, 2),
    ('56300000', 'Joaquim Nabuco', 'PE', 1, 1, 1),
    ('48904355', 'Ulysses Gui', 'BA', 1, 3, 2)) AS carga (cep, descricao, uf, cidade, bairro, tipo)
JOIN BAIRRO ON BRCUF = carga.uf AND BRNCGCD = carga.cidade AND BRNCODG = carga.bairro
JOIN TIPOLOGRADOURO ON TLNCODG = carga.tipo
WHERE NOT EXISTS (SELECT 1 FROM LOGRADOURO);

INSERT INTO ENTIDADE (ENNCODG, ENCDESC, ENCTIPO, ENDCADT)
SELECT carga.*, LOCALTIMESTAMP FROM (VALUES
    (1, 'Administrador', 'F'),
    (2, 'SEBRAE', 'J'),
    (3, 'Anônimo', 'F'),
    (10, 'Pet Care', 'J'),
    (11, 'João da Startup', 'F'),
    (12, 'Maria do Mister', 'F'),
    (13, 'Katia do Sebrae', 'F'),
    (14, 'Ana do Sebrae', 'F'),
    (15, 'Cuidar é Viver', 'J'),
    (16, 'Carlos Antonio', 'F')) AS carga
WHERE NOT EXISTS (SELECT 1 FROM ENTIDADE);

INSERT INTO ENTIDADERELACAO (ERNCGRE, ERNCGEN, ERDDATA)
SELECT carga.papel, carga.entidade, LOCALTIMESTAMP FROM (VALUES
    (1, 1), (99, 1), (2, 10), (2, 15), (3, 11), (4, 12),
    (5, 13), (1, 13), (6, 14), (1, 14), (7, 16)) AS carga (papel, entidade)
JOIN RELACAO ON RENCODG = carga.papel
JOIN ENTIDADE ON ENNCODG = carga.entidade
WHERE NOT EXISTS (SELECT 1 FROM ENTIDADERELACAO);

-- Primeiro acesso: login "admin", senha provisória "admin123" (hash BCrypt). Só é gravado enquanto
-- nenhuma entidade tiver login, então não desfaz a troca de senha nem sobrescreve outros logins.
UPDATE ENTIDADE SET ENCLOGN = 'admin', ENCPSWD = '$2a$10$EBe4Fer4YmOVW0B9CmIEX.uKbzdXk28iCuwNKuWZKe41eJMLFRdfm'
WHERE ENNCODG = 1 AND NOT EXISTS (SELECT 1 FROM ENTIDADE WHERE ENCLOGN IS NOT NULL);

-- Fase atual de cada projeto: a do histórico mais recente (desempate pelo maior código).
-- Usada pelo campo calculado de Projeto, pelo relatório de projetos e pelo gráfico de projetos por fase.
CREATE OR REPLACE VIEW VW_PROJETO_FASE_ATUAL AS
SELECT DISTINCT ON (H.HTNCGEN, H.HTNCGPJ)
       H.HTNCGEN AS PJNCGEN,
       H.HTNCGPJ AS PJNCODG,
       H.HTNCODG,
       H.HTDDATA,
       F.FSNCODG,
       F.FSCDESC,
       F.FSNORD
  FROM HISTORICO H
  JOIN FASE F ON F.FSNCODG = H.HTNCGFS
 ORDER BY H.HTNCGEN, H.HTNCGPJ, H.HTDDATA DESC, H.HTNCODG DESC;

INSERT INTO ENDERECO (EDNCGEN, EDNCODG, EDCDESC, EDCCEP, EDCNUMR)
SELECT carga.* FROM (VALUES
    (2, 1, 'Endereço Principal', '56328903', '35'),
    (2, 2, 'Apoio', '56300000', '62')) AS carga (entidade, codigo, descricao, cep, numero)
JOIN ENTIDADE ON ENNCODG = carga.entidade
JOIN LOGRADOURO ON LGCCEP = carga.cep
WHERE NOT EXISTS (SELECT 1 FROM ENDERECO);

INSERT INTO CONTATO (CTNCGEN, CTNCGED, CTNCODG, CTCDESC, CTCNUMR, CTCTIPO)
SELECT carga.* FROM (VALUES
    (2, 1, 1, 'Telefone Principal', '8738663200', 'F'),
    (2, 1, 2, 'NTI', '8738663201', 'F'),
    (2, 2, 1, 'Celular', '87999348754', 'W')) AS carga (entidade, endereco, codigo, descricao, numero, tipo)
JOIN ENDERECO ON EDNCGEN = carga.entidade AND EDNCODG = carga.endereco
WHERE NOT EXISTS (SELECT 1 FROM CONTATO);

INSERT INTO EMAIL (EMNCGEN, EMNCODG, EMCDESC)
SELECT carga.* FROM (VALUES
    (2, '02', 'nti@uni.facape.br'),
    (13, '01', 'katia01@gmail.com'),
    (13, '02', 'katia02@outlook.com'),
    (10, '01', 'petecare@gmail.com'),
    (10, '02', 'petecare@hotmail.com')) AS carga (entidade, codigo, email)
JOIN ENTIDADE ON ENNCODG = carga.entidade
WHERE NOT EXISTS (SELECT 1 FROM EMAIL);

-- PJCDESC tem 30 caracteres: o complemento "(protetor solar)" do PDF foi para a observação.
INSERT INTO PROJETO (PJNCGEN, PJNCODG, PJCDESC, PJDDATA, PJMOBS)
SELECT carga.entidade, carga.codigo, carga.descricao, DATE '2026-10-01', carga.obs FROM (VALUES
    (10, 1, 'Ração Turbinada', NULL),
    (10, 2, 'Medicação para pulga', NULL),
    (15, 1, 'Hidratante para idoso', 'Protetor solar')) AS carga (entidade, codigo, descricao, obs)
JOIN ENTIDADE ON ENNCODG = carga.entidade
WHERE NOT EXISTS (SELECT 1 FROM PROJETO);

INSERT INTO HISTORICO (HTNCODG, HTNCGEN, HTNCGPJ, HTDDATA, HTNCGFS, HTMOBS)
SELECT carga.* FROM (VALUES
    (1, 10, 1, TIMESTAMP '2026-11-03 19:00', 1, 'Avaliação inicial'),
    (2, 15, 1, TIMESTAMP '2026-11-04 19:00', 1, 'Avaliação inicial'),
    (3, 10, 1, TIMESTAMP '2026-11-11 15:00', 2, 'Avaliando viabilidades')) AS carga (codigo, entidade, projeto, data, fase, obs)
JOIN PROJETO ON PJNCGEN = carga.entidade AND PJNCODG = carga.projeto
JOIN FASE ON FSNCODG = carga.fase
WHERE NOT EXISTS (SELECT 1 FROM HISTORICO);

INSERT INTO AGENDA (AGNCODG, AGNCGSL, AGCDESC, AGDINIC, AGDFINL, AGMOBS)
SELECT carga.* FROM (VALUES
    (1, 3, 'Curso de orientação financeira', DATE '2026-11-10', DATE '2026-12-15', 'Nível básico'),
    (2, 8, 'Mentoria de Mercado', DATE '2026-11-30', DATE '2026-11-30', 'Avançado')) AS carga (codigo, solucao, descricao, inicio, fim, obs)
JOIN SOLUCAO ON SLNCODG = carga.solucao
WHERE NOT EXISTS (SELECT 1 FROM AGENDA);

INSERT INTO SOLICITACAO (SCNCODG, SCCDESC, SCNCGEN, SCNCGPJ, SCDDATA)
SELECT carga.* FROM (VALUES
    (1, 'Pedido de ajuda para iniciar', 10, 1, TIMESTAMP '2026-10-16 00:00'),
    (2, 'Orientação financeira', 10, 2, TIMESTAMP '2026-10-17 00:00')) AS carga (codigo, descricao, entidade, projeto, data)
JOIN PROJETO ON PJNCGEN = carga.entidade AND PJNCODG = carga.projeto
WHERE NOT EXISTS (SELECT 1 FROM SOLICITACAO);

INSERT INTO AGENDASOLICITACAO (ASNCGSC, ASNCODG, ASNCGAG, ASNCGEN, ASMOBS, ASDDATA)
SELECT carga.* FROM (VALUES
    (1, 1, 2, 16, 'Aprendeu tudo', TIMESTAMP '2026-11-16 00:00'),
    (2, 1, 2, 16, 'Insatisfatório', TIMESTAMP '2026-11-16 00:00'),
    (2, 2, 1, 16, 'Satisfatório', TIMESTAMP '2026-11-30 00:00')) AS carga (solicitacao, codigo, agenda, analista, resultado, data)
JOIN SOLICITACAO ON SCNCODG = carga.solicitacao
JOIN AGENDA ON AGNCODG = carga.agenda
JOIN ENTIDADE ON ENNCODG = carga.analista
WHERE NOT EXISTS (SELECT 1 FROM AGENDASOLICITACAO);

-- Acessos de demonstração dos perfis do Sebrae, todos com a senha "sebrae123":
-- katia (Gerente), ana (Coordenadora) e carlos (Analista). O Carlos recebe o papel Usuário, sem o
-- qual não entraria. Cada login só é gravado se a entidade ainda não tiver um.
INSERT INTO ENTIDADERELACAO (ERNCGRE, ERNCGEN, ERDDATA)
SELECT 1, 16, LOCALTIMESTAMP
WHERE EXISTS (SELECT 1 FROM ENTIDADE WHERE ENNCODG = 16)
  AND EXISTS (SELECT 1 FROM RELACAO WHERE RENCODG = 1)
  AND NOT EXISTS (SELECT 1 FROM ENTIDADERELACAO WHERE ERNCGRE = 1 AND ERNCGEN = 16);

UPDATE ENTIDADE SET ENCLOGN = carga.login, ENCPSWD = '$2a$10$lIr3aa1zV2Zbi30KxwhDDOTN3CgPWeyVOBWTGr8.E4BPpDvQucoT6'
FROM (VALUES (13, 'katia'), (14, 'ana'), (16, 'carlos')) AS carga (entidade, login)
WHERE ENNCODG = carga.entidade
  AND ENCLOGN IS NULL
  AND NOT EXISTS (SELECT 1 FROM ENTIDADE E2 WHERE E2.ENCLOGN = carga.login);
