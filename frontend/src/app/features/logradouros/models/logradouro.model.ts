export interface Logradouro {
  cep: string;
  typeCode: number;
  typeDescription: string;
  description: string;
  uf: string;
  cityCode: number;
  cityDescription: string;
  districtCode: number;
  districtDescription: string;
}

export type LogradouroRequest = Omit<
  Logradouro,
  'typeDescription' | 'cityDescription' | 'districtDescription'
>;
