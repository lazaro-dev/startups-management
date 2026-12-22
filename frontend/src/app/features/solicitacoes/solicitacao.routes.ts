import { Routes } from '@angular/router';

import { SolicitacaoListComponent } from './pages/solicitacao-list/solicitacao-list.component';

export const SOLICITACAO_ROUTES: Routes = [
  {
    path: '',
    component: SolicitacaoListComponent,
  },
];
