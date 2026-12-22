import { Component, computed, input } from '@angular/core';

import { CHART_COLORS, ChartPoint } from './chart.model';

/**
 * Partes de um todo numa barra única (no lugar de pizza/rosca), com legenda de valor e percentual.
 * Cada categoria tem uma cor fixa pela ordem; da 8ª em diante, as demais viram "Outros".
 */
@Component({
  selector: 'ui-segmented-bar',
  standalone: true,
  template: `
    @if (total() === 0) {
      <p class="py-8 text-center text-sm text-slate-500">Sem dados.</p>
    } @else {
      <div
        class="flex h-6 w-full gap-0.5 overflow-hidden rounded"
        role="img"
        [attr.aria-label]="label()"
      >
        @for (part of parts(); track part.label) {
          @if (part.value > 0) {
            <span
              class="h-full transition-opacity hover:opacity-80"
              [style.width.%]="part.percent"
              [style.background-color]="part.color"
              [title]="part.label + ': ' + part.value + ' (' + part.percentLabel + ')'"
            ></span>
          }
        }
      </div>

      <ul class="mt-4 space-y-1.5 text-sm" role="list">
        @for (part of parts(); track part.label) {
          <li class="flex items-center gap-2">
            <span
              aria-hidden="true"
              class="h-3 w-3 shrink-0 rounded-sm"
              [style.background-color]="part.color"
            ></span>
            <span class="flex-1 truncate text-slate-600">{{ part.label }}</span>
            <span class="font-semibold tabular-nums text-slate-800">{{ part.value }}</span>
            <span class="w-12 text-right tabular-nums text-slate-500">{{ part.percentLabel }}</span>
          </li>
        }
      </ul>
    }
  `,
})
export class SegmentedBarComponent {
  readonly data = input.required<ChartPoint[]>();
  readonly label = input('');

  readonly total = computed(() => this.data().reduce((sum, point) => sum + point.value, 0));

  readonly parts = computed(() => {
    const total = this.total();
    const points = this.data();
    const limit = CHART_COLORS.length - 1;
    const visible =
      points.length > CHART_COLORS.length
        ? [
            ...points.slice(0, limit),
            {
              label: 'Outros',
              value: points.slice(limit).reduce((sum, point) => sum + point.value, 0),
            },
          ]
        : points;

    return visible.map((point, index) => {
      const percent = total > 0 ? (point.value / total) * 100 : 0;

      return {
        ...point,
        color: CHART_COLORS[index],
        percent,
        percentLabel: `${Math.round(percent)}%`,
      };
    });
  });
}
