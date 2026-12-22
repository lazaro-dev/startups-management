# Modelo de dados — Sebrae StartUps

Transcrição do modelo passado em aula (`ModeloSebrae_20261110.pdf`). Tabelas e campos riscados no original (versões alternativas usadas só para explicação) foram excluídos. Itens marcados como **adição ao modelo** foram combinados com o time e não estão no PDF.

## Convenção de nomes

- Cada tabela tem um prefixo de 2 letras (ex.: `ES` = ESTADO, `CD` = CIDADE).
- Coluna = prefixo da tabela + letra do tipo + nome:
  - `C` caractere (A = alfanumérico), `N` numérico, `D` data, `M` memo (texto longo), `O` objeto (binário/imagem).
  - `TimeStamp` = data e hora.
- `xxNCODG` = código (PK) da própria tabela; `xxCDESC` = descrição.
- Chave estrangeira: `xxNCG` + prefixo da tabela referenciada (ex.: `BRNCGCD` = código da cidade no bairro). `xxNC2EN` = segunda referência a ENTIDADE.
- `RE = nn` em uma FK para ENTIDADE indica que a entidade referenciada deve ter o papel (RELACAO) `nn` ativo.

Legenda: **PK** chave primária, **FK** chave estrangeira.

## Localização

### ESTADO (ES)
| Coluna | Tipo | Tam | Chave |
|---|---|---|---|
| ESCUF | A | 2 | PK |
| ESCDESC | A | 40 | |

### CIDADE (CD)
Código sequencial **por UF**.
| Coluna | Tipo | Tam | Chave |
|---|---|---|---|
| CDCUF | A | 2 | PK, FK → ESTADO |
| CDNCODG | N | 4 | PK |
| CDCDESC | A | 50 | |

### BAIRRO (BR)
Código sequencial **por cidade**.
| Coluna | Tipo | Tam | Chave |
|---|---|---|---|
| BRCUF | A | 2 | PK, FK → CIDADE |
| BRNCGCD | N | 4 | PK, FK → CIDADE |
| BRNCODG | N | 5 | PK |
| BRCDESC | A | 50 | |

### TIPOLOGRADOURO (TL)
| Coluna | Tipo | Tam | Chave |
|---|---|---|---|
| TLNCODG | N | 3 | PK |
| TLCDESC | A | 40 | |

### LOGRADOURO (LG)
| Coluna | Tipo | Tam | Chave |
|---|---|---|---|
| LGCCEP | A | 8 | PK |
| LGCDESC | A | 50 | |
| LGCUF | A | 2 | FK → BAIRRO |
| LGNCGCD | N | 4 | FK → BAIRRO |
| LGNCGBR | N | 5 | FK → BAIRRO |
| LGNCGTL | N | 3 | FK → TIPOLOGRADOURO |

## Entidades e papéis

### RELACAO (RE) — papéis
| Coluna | Tipo | Tam | Chave |
|---|---|---|---|
| RENCODG | N | 2 | PK |
| RECDESC | A | 20 | |

Valores: 01 Usuário, 02 Startup, 03 Responsável, 04 Investidor, 05 Gerente, 06 Coordenador, 07 Analista/Consultor (pessoas do Sebrae), 99 Administrador do Sistema (**adição ao modelo**; gravado como "Admin. do Sistema", pois RECDESC tem 20 caracteres; código alto para não colidir com papéis novos do modelo).

As permissões da aplicação derivam dos papéis ativos da entidade logada em ENTIDADERELACAO (`ERDCANC IS NULL`). O papel 99 dá acesso total.

### ENTIDADE (EN)
Pessoa física ou jurídica (pessoas, startups, o próprio Sebrae...). O que a entidade "é" no sistema vem dos papéis em ENTIDADERELACAO.
| Coluna | Tipo | Tam | Chave | Obs |
|---|---|---|---|---|
| ENNCODG | N | 5 | PK | |
| ENCDESC | A | 45 | | nome |
| ENCTIPO | A | 1 | | `F` física / `J` jurídica |
| ENCCPF | A | 11 | | só se ENCTIPO = F |
| ENCRG | A | 15 | | só se ENCTIPO = F |
| ENCCNPJ | A | 14 | | só se ENCTIPO = J |
| ENCIE | A | 20 | | só se ENCTIPO = J (inscrição estadual) |
| ENCRZSC | A | 60 | | só se ENCTIPO = J (razão social) |
| ENCAPEL | A | 20 | | apelido |
| ENCSEXO | A | 1 | | M/F |
| ENOFOTO | O | | | foto |
| ENDNASC | D | | | nascimento |
| ENDCADT | TimeStamp | | | data/hora do cadastro |
| ENNCADT | N | 5 | FK → ENTIDADE (RE = 01) | quem cadastrou |
| ENCLOGN | A | 30 | único | login — **adição ao modelo**, padrão usado pelo professor em produção |
| ENCPSWD | A | 60 | | hash BCrypt da senha (nunca texto puro) — **adição ao modelo** |
| ENNCGSG | N | 2 | FK → SEGMENTO | segmento da startup (só RE = 02) — **adição ao modelo, proposta a confirmar**: no PDF nenhuma tabela referencia SEGMENTO |

Só entidades com papel ativo 01 (Usuário) ou 99 (Administrador do Sistema) fazem login.

### ENTIDADERELACAO (ER)
Papéis de cada entidade (N:N). Uma entidade pode ter vários papéis.
| Coluna | Tipo | Tam | Chave | Obs |
|---|---|---|---|---|
| ERNCGRE | N | 3 | PK, FK → RELACAO | |
| ERNCGEN | N | 5 | PK, FK → ENTIDADE | |
| ERDDATA | TimeStamp | | | início |
| ERNC2EN | N | 5 | FK → ENTIDADE (RE = 03) | só quando ERNCGRE = 02: responsável pela startup |
| ERDCANC | TimeStamp | | | cancelamento; `NULL` = ativo |

### ENDERECO (ED)
| Coluna | Tipo | Tam | Chave |
|---|---|---|---|
| EDNCGEN | N | 5 | PK, FK → ENTIDADE |
| EDNCODG | N | 4 | PK |
| EDCDESC | A | 50 | |
| EDCCEP | A | 8 | FK → LOGRADOURO |
| EDCNUMR | A | 10 | |
| EDCOBS | A | 100 | |
| EDMOBS | M | | |

### CONTATO (CT)
Contato telefônico vinculado a um endereço da entidade.
| Coluna | Tipo | Tam | Chave | Obs |
|---|---|---|---|---|
| CTNCGEN | N | 5 | PK, FK → ENDERECO | |
| CTNCGED | N | 4 | PK, FK → ENDERECO | |
| CTNCODG | N | 2 | PK | |
| CTCDESC | A | 30 | | |
| CTCNUMR | A | 11 | | |
| CTCTIPO | A | 1 | | `F` fone, `W` WhatsApp, `X` fax, `M` modem |
| CTCOBS | A | 100 | | |
| CTMOBS | M | | | |

### EMAIL (EM)
| Coluna | Tipo | Tam | Chave |
|---|---|---|---|
| EMNCGEN | N | 5 | PK, FK → ENTIDADE |
| EMNCODG | A | 2 | PK |
| EMCDESC | A | 50 | |

## Acompanhamento das startups

### SEGMENTO (SG)
| Coluna | Tipo | Tam | Chave |
|---|---|---|---|
| SGNCODG | N | 2 | PK |
| SGCDESC | A | 30 | |

Valores: 01 Educação, 02 Agronegócio, 03 Comércio, 04 Saúde, 05 Varejo, 06 Turismo, 07 Games.

### FASE (FS)
| Coluna | Tipo | Tam | Chave | Obs |
|---|---|---|---|---|
| FSNCODG | N | 2 | PK | |
| FSCDESC | A | 30 | | |
| FSNORD | N | 2 | | ordem da fase |
| FSMOBS | M | | | critérios |

Valores (código, descrição, ordem): 01 Ideia 01; 02 Viabilidade Financeira 02; 03 Tração 05; 04 Operação/Venda 04; 05 Teste de Produto 03.

### PROJETO (PJ)
Código sequencial **por startup**.
| Coluna | Tipo | Tam | Chave |
|---|---|---|---|
| PJNCGEN | N | 5 | PK, FK → ENTIDADE (RE = 02) |
| PJNCODG | N | 3 | PK |
| PJCDESC | A | 30 | |
| PJDDATA | D | | |
| PJMOBS | M | | |

### HISTORICO (HT)
Avaliações do projeto ao longo das fases. A fase atual de um projeto é o registro mais recente:
`SELECT ... FROM HISTORICO WHERE HTNCGEN = :startup ORDER BY HTDDATA DESC LIMIT 1`.
| Coluna | Tipo | Tam | Chave |
|---|---|---|---|
| HTNCODG | N | 5 | PK |
| HTNCGEN | N | 5 | FK → PROJETO (RE = 02) |
| HTNCGPJ | N | 3 | FK → PROJETO |
| HTDDATA | TimeStamp | | |
| HTNCGFS | N | 2 | FK → FASE |
| HTMOBS | M | | |
| HTNC2EN | N | 5 | FK → ENTIDADE (RE = 07) — analista |

### SOLUCAO (SL)
| Coluna | Tipo | Tam | Chave |
|---|---|---|---|
| SLNCODG | N | 2 | PK |
| SLCDESC | A | 30 | |

Valores: 01 Proposta, 02 Evento, 03 Curso, 04 Programa Especial, 05 Edital, 06 Parceria, 07 Capacitação, 08 Mentoria, 09 Reunião.

### AGENDA (AG)
Oferta de uma solução (curso, mentoria...) em um período.
| Coluna | Tipo | Tam | Chave |
|---|---|---|---|
| AGNCODG | N | 5 | PK |
| AGNCGSL | N | 2 | FK → SOLUCAO |
| AGCDESC | A | 50 | |
| AGDINIC | D | | (pode ser nulo) |
| AGDFINL | D | | (pode ser nulo) |
| AGMOBS | M | | |

### SOLICITACAO (SC)
Pedido de suporte/necessidade de uma startup para um projeto.
| Coluna | Tipo | Tam | Chave |
|---|---|---|---|
| SCNCODG | N | 5 | PK |
| SCCDESC | A | 30 | |
| SCNCGEN | N | 5 | FK → PROJETO (RE = 02) |
| SCNCGPJ | N | 3 | FK → PROJETO |
| SCDDATA | TimeStamp | | |
| SCMOBS | M | | |

### AGENDASOLICITACAO (AS)
Atendimento de uma solicitação por meio de uma agenda, registrado por um analista.
| Coluna | Tipo | Tam | Chave | Obs |
|---|---|---|---|---|
| ASNCGSC | N | 5 | PK, FK → SOLICITACAO | |
| ASNCODG | N | 2 | PK | |
| ASNCGAG | N | 5 | FK → AGENDA | |
| ASNCGEN | N | 5 | FK → ENTIDADE (RE = 07) | analista |
| ASMOBS | M | | | resultado obtido |
| ASDDATA | TimeStamp | | | |

## Dados de exemplo (para seed)

- CIDADE: PE 01 Petrolina, PE 02 Recife, BA 01 Juazeiro, BA 02 Salvador.
- BAIRRO: PE 01 01 Centro, PE 01 02 Areia Branca, PE 01 03 Vila Eduardo, PE 02 01 Centro, BA 01 01 Centro, BA 01 02 Cajueiro, BA 01 03 Lomanto JR, BA 02 01 Centro, BA 02 02 Barra.
- LOGRADOURO: 56328903 Campus Universitário (PE 01 03, tipo 02); 56300000 Rua Joaquim Nabuco (PE 01 01, tipo 01); 48904355 Av. Ulysses Gui (BA 01 03, tipo 02).
- TIPOLOGRADOURO: 01 Rua, 02 Avenida, 03 Alameda, 04 Travessa.
- ENTIDADE: 01 Administrador, 02 SEBRAE, 03 Anônimo, 10 Pet Care, 11 João da Startup, 12 Maria do Mister, 13 Katia do Sebrae, 14 Ana do Sebrae, 15 Cuidar é Viver, 16 Carlos Antonio.
- ENTIDADERELACAO (papel, entidade): 01-01, 02-10, 02-15, 03-11, 04-12, 05-13, 01-13, 06-14, 01-14, 07-16. Para o papel 99 (Administrador do Sistema), vincular a entidade do administrador.
- ENDERECO: 02 01 Endereço Principal 56328903 nº 35; 02 02 Apoio 56300000 nº 62.
- CONTATO: 02 01 01 Telefone Principal 8738663200; 02 01 02 NTI 8738663201; 02 02 01 Celular 87999348754.
- EMAIL: 02 02 nti@uni.facape.br; 13 01 katia01@gmail.com; 13 02 katia02@outlook.com; 10 01 petecare@gmail.com; 10 02 petecare@hotmail.com.
- PROJETO: 10 01 Ração Turbinada; 10 02 Medicação para pulga; 15 01 Hidratante para idoso (protetor solar).
- HISTORICO: 1 (10, proj 01) 03/11/2026 19:00 fase 01 "Avaliação inicial"; 2 (15, proj 01) 04/11/2026 19:00 fase 01 "Avaliação inicial"; 3 (10, proj 01) 11/11/2026 15:00 fase 02 "Avaliando viabilidades".
- AGENDA: 01 sol. 03 "Curso de orientação financeira" 10/11/2026–15/12/2026 "Nível básico"; 02 sol. 08 "Mentoria de Mercado" 30/11/2026–30/11/2026 "Avançado".
- SOLICITACAO: 01 "Pedido de ajuda para iniciar" (10, 01) 16/10/2026; 02 "Orientação financeira" (10, 02) 17/10/2026.
- AGENDASOLICITACAO: 01 01 agenda 02 analista 16 "Aprendeu tudo" 16/11/2026; 02 01 agenda 02 analista 16 "Insatisfatório" 16/11/2026; 02 02 agenda 01 analista 16 "Satisfatório" 30/11/2026.
