import { Component, inject } from '@angular/core';

import { SegmentoService } from '@/app/features/segmentos/services/segmento.service';
import { CrudPageComponent } from '@/app/shared/components/crud-page/crud-page.component';
import { Lookup, LookupRequest, createLookupConfig } from '@/app/shared/crud/lookup.model';

@Component({
  selector: 'app-segmento-list',
  standalone: true,
  imports: [CrudPageComponent],
  template: `<ui-crud-page [config]="config" [service]="service" />`,
})
export class SegmentoListComponent {
  readonly service = inject(SegmentoService);

  readonly config = createLookupConfig<Lookup, LookupRequest>(
    {
      title: 'Segmentos',
      description: 'Áreas de atuação das startups.',
      icon: '◔',
      createLabel: 'Novo Segmento',
      editLabel: 'Editar Segmento',
    },
    {
      descriptionMaxLength: 30,
    },
  );
}
