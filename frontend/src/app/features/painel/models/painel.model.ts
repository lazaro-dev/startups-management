import { ChartPoint } from '@/app/shared/components/charts/chart.model';

export interface Indicador {
  label: string;
  value: number;
}

export interface Grafico {
  id: string;
  title: string;
  /** `bar`: comparar categorias; `column`: evolução no tempo; `segmented`: partes de um todo. */
  type: 'bar' | 'column' | 'segmented';
  /** Consulta SQL que gerou os dados. */
  sql: string;
  data: ChartPoint[];
}

export interface Painel {
  indicators: Indicador[];
  charts: Grafico[];
}
