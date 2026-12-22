export interface Relatorio {
  id: string;
  title: string;
  description: string;
  /** Consulta SQL que gera o relatório. */
  sql: string;
}
