import { Routes } from '@angular/router';

import { CidadeListComponent } from './pages/cidade-list/cidade-list.component';

export const CIDADE_ROUTES: Routes = [
  {
    path: '',
    component: CidadeListComponent,
  },
];
