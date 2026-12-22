import { Routes } from '@angular/router';

import { EntidadeListComponent } from './pages/entidade-list/entidade-list.component';

export const ENTIDADE_ROUTES: Routes = [
  {
    path: '',
    component: EntidadeListComponent,
  },
];
