import { Component, computed, input } from '@angular/core';

import { CHART_COLORS, ChartPoint, maxValue, percentOf } from './chart.model';

/** Colunas: evolução no tempo (ex.: por mês), da esquerda para a direita. */
@Component({
  selector: 'ui-column-chart',
  standalone: true,
  template: `
    @if (data().length === 0) {
      <p class="py-8 text-center text-sm text-slate-500">Sem dados.</p>
    } @else {
      <div
        class="flex h-48 items-end gap-2 border-b border-slate-300"
        role="list"
        [attr.aria-label]="label()"
      >
        @for (column of columns(); track column.label) {
          <div
            class="group flex h-full flex-1 flex-col items-center justify-end"
            role="listitem"
            [title]="column.label + ': ' + column.value"
          >
            <span class="mb-1 text-xs font-semibold tabular-nums text-slate-700">{{
              column.value
            }}</span>
            <span
              class="block w-full max-w-12 rounded-t transition-opacity group-hover:opacity-80"
              [style.height.%]="column.percent"
              [style.background-color]="color"
            ></span>
          </div>
        }
      </div>
      <div class="mt-1.5 flex gap-2">
        @for (column of columns(); track column.label) {
          <span class="flex-1 text-center text-xs text-slate-500">{{ column.label }}</span>
        }
      </div>
    }
  `,
})
export class ColumnChartComponent {
  readonly data = input.required<ChartPoint[]>();
  readonly label = input('');

  readonly color = CHART_COLORS[0];

  /** Até 85% da altura, para sobrar espaço ao valor escrito acima da coluna. */
  readonly columns = computed(() => {
    const max = maxValue(this.data());

    return this.data().map((point) => ({ ...point, percent: percentOf(point.value, max) * 0.85 }));
  });
}
