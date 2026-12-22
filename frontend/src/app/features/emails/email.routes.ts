import { Routes } from '@angular/router';

import { EmailListComponent } from './pages/email-list/email-list.component';

export const EMAIL_ROUTES: Routes = [
  {
    path: '',
    component: EmailListComponent,
  },
];
