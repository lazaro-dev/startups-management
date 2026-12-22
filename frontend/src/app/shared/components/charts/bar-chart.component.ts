import { Component, computed, input } from '@angular/core';

import { CHART_COLORS, ChartPoint, maxValue, percentOf } from './chart.model';

/** Barras horizontais: comparar quantidades entre categorias. Uma série, uma cor, valor ao lado. */
@Component({
  selector: 'ui-bar-chart',
  standalone: true,
  template: `
    @if (data().length === 0) {
      <p class="py-8 text-center text-sm text-slate-500">Sem dados.</p>
    } @else {
      <ul class="space-y-2.5" role="list" [attr.aria-label]="label()">
        @for (bar of bars(); track bar.label) {
          <li
            class="group grid grid-cols-[minmax(6rem,11rem)_1fr_2.5rem] items-center gap-3 text-sm"
            [title]="bar.label + ': ' + bar.value"
          >
            <span class="truncate text-slate-600">{{ bar.label }}</span>
            <span class="h-3 rounded-r bg-slate-100">
              <span
                class="block h-3 rounded-r transition-opacity group-hover:opacity-80"
                [style.width.%]="bar.percent"
                [style.background-color]="color"
              ></span>
            </span>
            <span class="text-right font-semibold tabular-nums text-slate-800">{{
              bar.value
            }}</span>
          </li>
        }
      </ul>
    }
  `,
})
export class BarChartComponent {
  readonly data = input.required<ChartPoint[]>();
  readonly label = input('');

  readonly color = CHART_COLORS[0];

  readonly bars = computed(() => {
    const max = maxValue(this.data());

    return this.data().map((point) => ({ ...point, percent: percentOf(point.value, max) }));
  });
}
