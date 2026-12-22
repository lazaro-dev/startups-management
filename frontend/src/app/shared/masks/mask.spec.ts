import { applyMask, unmask } from './mask';

describe('máscaras', () => {
  it('formata valores completos', () => {
    expect(applyMask('12345678901', 'cpf')).toBe('123.456.789-01');
    expect(applyMask('12ABC34501DE35', 'cnpj')).toBe('12.ABC.345/01DE-35');
    expect(applyMask('56328903', 'cep')).toBe('56328-903');
    expect(applyMask('8738663200', 'telefone')).toBe('(87) 3866-3200');
    expect(applyMask('87999348754', 'telefone')).toBe('(87) 99934-8754');
  });

  it('formata valores parciais sem deixar separador sobrando', () => {
    expect(applyMask('', 'cpf')).toBe('');
    expect(applyMask(null, 'cpf')).toBe('');
    expect(applyMask('123', 'cpf')).toBe('123');
    expect(applyMask('1234', 'cpf')).toBe('123.4');
  });

  it('remove formatação, caracteres inválidos e excesso', () => {
    expect(unmask('123.456.789-01999', 'cpf')).toBe('12345678901');
    expect(unmask('56a328-903', 'cep')).toBe('56328903');
    expect(unmask('12.abc.345/01de-35', 'cnpj')).toBe('12ABC34501DE35');
  });
});
