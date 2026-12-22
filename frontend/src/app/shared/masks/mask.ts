const MASKS = {
  cpf: () => '000.000.000-00',
  cnpj: () => 'AA.AAA.AAA/AAAA-00',
  cep: () => '00000-000',
  telefone: (length: number) => (length > 10 ? '(00) 00000-0000' : '(00) 0000-0000'),
} as const;

export type MaskName = keyof typeof MASKS;

const SLOTS: Record<string, RegExp> = { '0': /[0-9]/, A: /[0-9A-Z]/ };

/** É o valor enviado à API. */
export function unmask(value: string, mask: MaskName): string {
  const characters = value.toUpperCase().replace(/[^0-9A-Z]/g, '');
  const slots = [...MASKS[mask](Infinity)].filter((symbol) => symbol in SLOTS);
  let result = '';

  for (const character of characters) {
    if (result.length === slots.length) {
      break;
    }

    if (SLOTS[slots[result.length]].test(character)) {
      result += character;
    }
  }

  return result;
}

/** Formata um valor, completo ou parcial, para exibição. */
export function applyMask(value: string | null | undefined, mask: MaskName): string {
  const characters = [...unmask(value ?? '', mask)];
  let result = '';

  for (const symbol of MASKS[mask](characters.length)) {
    if (characters.length === 0) {
      break;
    }

    result += symbol in SLOTS ? characters.shift() : symbol;
  }

  return result;
}
