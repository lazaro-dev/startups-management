/** Valor de uma seleção; texto vazio quando nada foi escolhido. */
export type SelectValue = string | number;

export interface SelectOption {
  value: SelectValue;
  label: string;
}
