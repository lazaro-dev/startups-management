import { Routes } from '@angular/router';

import { AgendaListComponent } from './pages/agenda-list/agenda-list.component';

export const AGENDA_ROUTES: Routes = [
  {
    path: '',
    component: AgendaListComponent,
  },
];
