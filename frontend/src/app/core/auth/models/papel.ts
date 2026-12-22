/** Códigos dos papéis (RELACAO). Iguais aos de `Papeis` no backend. */
export const PAPEL = {
  USUARIO: 1,
  STARTUP: 2,
  RESPONSAVEL: 3,
  INVESTIDOR: 4,
  GERENTE: 5,
  COORDENADOR: 6,
  ANALISTA: 7,
  ADMINISTRADOR_SISTEMA: 99,
} as const;

export type Papel = (typeof PAPEL)[keyof typeof PAPEL];

export const PAPEL_LABEL: Record<number, string> = {
  [PAPEL.USUARIO]: 'Usuário',
  [PAPEL.STARTUP]: 'Startup',
  [PAPEL.RESPONSAVEL]: 'Responsável',
  [PAPEL.INVESTIDOR]: 'Investidor',
  [PAPEL.GERENTE]: 'Gerente',
  [PAPEL.COORDENADOR]: 'Coordenador',
  [PAPEL.ANALISTA]: 'Analista',
  [PAPEL.ADMINISTRADOR_SISTEMA]: 'Administrador do Sistema',
};

/** Telas e ações exclusivas do Administrador do Sistema (o papel 99 tem acesso a tudo). */
export const SOMENTE_ADMIN: number[] = [PAPEL.ADMINISTRADOR_SISTEMA];

/** Quem acompanha as startups (vê projetos, painel e relatórios; registra histórico e atendimentos). */
export const ACOMPANHAMENTO: number[] = [PAPEL.GERENTE, PAPEL.COORDENADOR, PAPEL.ANALISTA];

/** Quem gerencia projetos, agendas e solicitações. */
export const GESTAO: number[] = [PAPEL.GERENTE, PAPEL.COORDENADOR];
