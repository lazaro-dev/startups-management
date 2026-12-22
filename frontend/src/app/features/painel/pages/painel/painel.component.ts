import { Component, OnInit, inject, signal } from '@angular/core';
import { finalize } from 'rxjs';

import { AlertComponent } from '@/app/shared/components/alert/alert.component';
import { BarChartComponent } from '@/app/shared/components/charts/bar-chart.component';
import { ColumnChartComponent } from '@/app/shared/components/charts/column-chart.component';
import { SegmentedBarComponent } from '@/app/shared/components/charts/segmented-bar.component';
import { getApiErrorMessage } from '@/app/shared/crud/api-error';
import { Painel } from '../../models/painel.model';
import { PainelService } from '../../services/painel.service';

/** Indicadores e gráficos do acompanhamento, cada um gerado por uma consulta SQL. */
@Component({
  selector: 'app-painel',
  standalone: true,
  imports: [AlertComponent, BarChartComponent, ColumnChartComponent, SegmentedBarComponent],
  templateUrl: './painel.component.html',
})
export class PainelComponent implements OnInit {
  private readonly service = inject(PainelService);

  readonly painel = signal<Painel | null>(null);
  readonly isLoading = signal(false);
  readonly errorMessage = signal('');

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.isLoading.set(true);
    this.errorMessage.set('');

    this.service
      .load()
      .pipe(finalize(() => this.isLoading.set(false)))
      .subscribe({
        next: (painel) => this.painel.set(painel),
        error: (error) =>
          this.errorMessage.set(getApiErrorMessage(error, 'Não foi possível carregar o painel.')),
      });
  }
}
