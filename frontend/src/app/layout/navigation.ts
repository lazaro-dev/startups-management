import { NavigationItem } from '@/app/core/auth/models/current-user.model';
import { ACOMPANHAMENTO, SOMENTE_ADMIN } from '@/app/core/auth/models/papel';

/**
 * Itens do menu, agrupados por `section`. `roles` deve ser igual ao `data.roles` da rota em
 * `app.routes.ts`. O Administrador do Sistema vê todos.
 */
export const NAVIGATION_ITEMS: NavigationItem[] = [
  {
    section: 'Acompanhamento',
    label: 'Painel',
    route: '/painel',
    icon: '◱',
    roles: ACOMPANHAMENTO,
  },
  {
    section: 'Acompanhamento',
    label: 'Projetos',
    route: '/projetos',
    icon: '▤',
    roles: ACOMPANHAMENTO,
  },
  {
    section: 'Acompanhamento',
    label: 'Histórico',
    route: '/historicos',
    icon: '⟳',
    roles: ACOMPANHAMENTO,
  },
  {
    section: 'Acompanhamento',
    label: 'Solicitações',
    route: '/solicitacoes',
    icon: '✉',
    roles: ACOMPANHAMENTO,
  },
  {
    section: 'Acompanhamento',
    label: 'Atendimentos',
    route: '/atendimentos',
    icon: '✓',
    roles: ACOMPANHAMENTO,
  },
  {
    section: 'Acompanhamento',
    label: 'Agendas',
    route: '/agendas',
    icon: '▦',
    roles: ACOMPANHAMENTO,
  },
  {
    section: 'Acompanhamento',
    label: 'Relatórios',
    route: '/relatorios',
    icon: '⎙',
    roles: ACOMPANHAMENTO,
  },

  {
    section: 'Entidades',
    label: 'Entidades',
    route: '/entidades',
    icon: '♙',
    roles: SOMENTE_ADMIN,
  },
  {
    section: 'Entidades',
    label: 'Endereços',
    route: '/enderecos',
    icon: '⌂',
    roles: SOMENTE_ADMIN,
  },
  { section: 'Entidades', label: 'Contatos', route: '/contatos', icon: '☏', roles: SOMENTE_ADMIN },
  { section: 'Entidades', label: 'E-mails', route: '/emails', icon: '@', roles: SOMENTE_ADMIN },

  { section: 'Cadastros', label: 'Relações', route: '/relacoes', icon: '⚭', roles: SOMENTE_ADMIN },
  {
    section: 'Cadastros',
    label: 'Segmentos',
    route: '/segmentos',
    icon: '◔',
    roles: SOMENTE_ADMIN,
  },
  { section: 'Cadastros', label: 'Fases', route: '/fases', icon: '➤', roles: SOMENTE_ADMIN },
  { section: 'Cadastros', label: 'Soluções', route: '/solucoes', icon: '✦', roles: SOMENTE_ADMIN },

  { section: 'Localização', label: 'Estados', route: '/estados', icon: '⌖', roles: SOMENTE_ADMIN },
  { section: 'Localização', label: 'Cidades', route: '/cidades', icon: '⌂', roles: SOMENTE_ADMIN },
  { section: 'Localização', label: 'Bairros', route: '/bairros', icon: '▦', roles: SOMENTE_ADMIN },
  {
    section: 'Localização',
    label: 'Logradouros',
    route: '/logradouros',
    icon: '⇢',
    roles: SOMENTE_ADMIN,
  },
  {
    section: 'Localização',
    label: 'Tipos de Logradouro',
    route: '/tipos-logradouro',
    icon: '⇄',
    roles: SOMENTE_ADMIN,
  },
];
