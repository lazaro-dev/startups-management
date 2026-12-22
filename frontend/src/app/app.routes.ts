import { Routes } from '@angular/router';

import { authGuard, guestGuard, roleGuard } from './core/auth/guards/auth.guard';
import { ACOMPANHAMENTO, SOMENTE_ADMIN } from './core/auth/models/papel';
import { AdminLayoutComponent } from './layout/admin-layout/admin-layout.component';

/**
 * Tudo, exceto o login, exige um usuário logado (`authGuard`). Cada rota informa em `data.roles`
 * os papéis que podem abri-la (`roleGuard`); sem `roles`, qualquer usuário logado abre.
 */
export const routes: Routes = [
  {
    path: 'login',
    canActivate: [guestGuard],
    loadComponent: () =>
      import('./features/login/pages/login/login.component').then((m) => m.LoginComponent),
  },
  {
    path: '',
    component: AdminLayoutComponent,
    canActivate: [authGuard],
    canActivateChild: [roleGuard],
    children: [
      {
        path: 'inicio',
        loadComponent: () =>
          import('./features/inicio/pages/inicio/inicio.component').then((m) => m.InicioComponent),
      },
      {
        path: 'painel',
        data: { roles: ACOMPANHAMENTO },
        loadComponent: () =>
          import('./features/painel/pages/painel/painel.component').then((m) => m.PainelComponent),
      },
      {
        path: 'projetos',
        data: { roles: ACOMPANHAMENTO },
        loadChildren: () =>
          import('./features/projetos/projeto.routes').then((m) => m.PROJETO_ROUTES),
      },
      {
        path: 'historicos',
        data: { roles: ACOMPANHAMENTO },
        loadChildren: () =>
          import('./features/historicos/historico.routes').then((m) => m.HISTORICO_ROUTES),
      },
      {
        path: 'solicitacoes',
        data: { roles: ACOMPANHAMENTO },
        loadChildren: () =>
          import('./features/solicitacoes/solicitacao.routes').then((m) => m.SOLICITACAO_ROUTES),
      },
      {
        path: 'atendimentos',
        data: { roles: ACOMPANHAMENTO },
        loadChildren: () =>
          import('./features/atendimentos/atendimento.routes').then((m) => m.ATENDIMENTO_ROUTES),
      },
      {
        path: 'agendas',
        data: { roles: ACOMPANHAMENTO },
        loadChildren: () => import('./features/agendas/agenda.routes').then((m) => m.AGENDA_ROUTES),
      },
      {
        path: 'relatorios',
        data: { roles: ACOMPANHAMENTO },
        loadComponent: () =>
          import('./features/relatorios/pages/relatorio-list/relatorio-list.component').then(
            (m) => m.RelatorioListComponent,
          ),
      },
      {
        path: 'enderecos',
        data: { roles: SOMENTE_ADMIN },
        loadChildren: () =>
          import('./features/enderecos/endereco.routes').then((m) => m.ENDERECO_ROUTES),
      },
      {
        path: 'contatos',
        data: { roles: SOMENTE_ADMIN },
        loadChildren: () =>
          import('./features/contatos/contato.routes').then((m) => m.CONTATO_ROUTES),
      },
      {
        path: 'emails',
        data: { roles: SOMENTE_ADMIN },
        loadChildren: () => import('./features/emails/email.routes').then((m) => m.EMAIL_ROUTES),
      },
      {
        path: 'estados',
        data: { roles: SOMENTE_ADMIN },
        loadChildren: () => import('./features/estados/estado.routes').then((m) => m.ESTADO_ROUTES),
      },
      {
        path: 'cidades',
        data: { roles: SOMENTE_ADMIN },
        loadChildren: () => import('./features/cidades/cidade.routes').then((m) => m.CIDADE_ROUTES),
      },
      {
        path: 'bairros',
        data: { roles: SOMENTE_ADMIN },
        loadChildren: () => import('./features/bairros/bairro.routes').then((m) => m.BAIRRO_ROUTES),
      },
      {
        path: 'logradouros',
        data: { roles: SOMENTE_ADMIN },
        loadChildren: () =>
          import('./features/logradouros/logradouro.routes').then((m) => m.LOGRADOURO_ROUTES),
      },
      {
        path: 'entidades',
        data: { roles: SOMENTE_ADMIN },
        loadChildren: () =>
          import('./features/entidades/entidade.routes').then((m) => m.ENTIDADE_ROUTES),
      },
      {
        path: 'tipos-logradouro',
        data: { roles: SOMENTE_ADMIN },
        loadChildren: () =>
          import('./features/tipos-logradouro/tipo-logradouro.routes').then(
            (m) => m.TIPO_LOGRADOURO_ROUTES,
          ),
      },
      {
        path: 'relacoes',
        data: { roles: SOMENTE_ADMIN },
        loadChildren: () =>
          import('./features/relacoes/relacao.routes').then((m) => m.RELACAO_ROUTES),
      },
      {
        path: 'segmentos',
        data: { roles: SOMENTE_ADMIN },
        loadChildren: () =>
          import('./features/segmentos/segmento.routes').then((m) => m.SEGMENTO_ROUTES),
      },
      {
        path: 'fases',
        data: { roles: SOMENTE_ADMIN },
        loadChildren: () => import('./features/fases/fase.routes').then((m) => m.FASE_ROUTES),
      },
      {
        path: 'solucoes',
        data: { roles: SOMENTE_ADMIN },
        loadChildren: () =>
          import('./features/solucoes/solucao.routes').then((m) => m.SOLUCAO_ROUTES),
      },
      {
        path: '',
        pathMatch: 'full',
        redirectTo: 'inicio',
      },
    ],
  },
  {
    path: '**',
    redirectTo: 'inicio',
  },
];
