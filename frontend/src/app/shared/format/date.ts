/** Data (`AAAA-MM-DD`) ou data e hora ISO no formato brasileiro. Vazio quando não há valor. */
export function formatDate(value: string | null | undefined, withTime = false): string {
  if (!value) {
    return '';
  }

  // Só a data, sem hora, seria lida como meia-noite UTC e poderia mostrar o dia anterior.
  const date = new Date(value.length === 10 ? `${value}T00:00:00` : value);

  return date.toLocaleString('pt-BR', {
    day: '2-digit',
    month: '2-digit',
    year: 'numeric',
    ...(withTime ? { hour: '2-digit', minute: '2-digit' } : {}),
  });
}
