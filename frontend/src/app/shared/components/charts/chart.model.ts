/** Um valor do gráfico. */
export interface ChartPoint {
  label: string;
  value: number;
}

/**
 * Paleta categórica (ordem fixa, validada para daltonismo). A cor segue a categoria pela posição
 * na lista, nunca pelo valor. Série única usa só a primeira.
 */
export const CHART_COLORS = [
  '#257de0',
  '#f47230',
  '#00b894',
  '#f2a600',
  '#ee7fac',
  '#008a17',
  '#6a4ce2',
  '#ec4647',
] as const;

export function maxValue(points: ChartPoint[]): number {
  return Math.max(0, ...points.map((point) => point.value));
}

/** Percentual da barra; um valor positivo nunca some (mínimo visível de 1%). */
export function percentOf(value: number, max: number): number {
  return max <= 0 || value <= 0 ? 0 : Math.max(1, (value / max) * 100);
}
