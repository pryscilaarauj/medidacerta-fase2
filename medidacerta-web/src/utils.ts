import type { Medidas } from './types';

/** Exibe o código em grupos de 4 caracteres: K7Q3-9XPD-M4TZ. */
export function formatarCodigo(codigo: string): string {
  return (codigo.match(/.{1,4}/g) ?? []).join('-');
}

export const CAMPOS: { chave: keyof Medidas; rotulo: string; unidade: string }[] = [
  { chave: 'busto', rotulo: 'Busto', unidade: 'cm' },
  { chave: 'torax', rotulo: 'Tórax', unidade: 'cm' },
  { chave: 'cintura', rotulo: 'Cintura', unidade: 'cm' },
  { chave: 'quadril', rotulo: 'Quadril', unidade: 'cm' },
  { chave: 'coxa', rotulo: 'Coxa', unidade: 'cm' },
  { chave: 'numeroCalcado', rotulo: 'Número do calçado', unidade: 'nº' },
];

export type ErrosForm = Partial<Record<keyof Medidas, string>>;

/**
 * Valida os valores digitados (medidas de 10 a 250 cm; calçado inteiro de 15 a 60).
 * Aceita vírgula como separador decimal.
 */
export function validarMedidas(valores: Record<keyof Medidas, string>): {
  erros: ErrosForm;
  medidas?: Medidas;
} {
  const erros: ErrosForm = {};
  const numeros = {} as Medidas;
  for (const campo of CAMPOS) {
    const bruto = valores[campo.chave].trim().replace(',', '.');
    const n = Number(bruto);
    if (bruto === '' || Number.isNaN(n)) {
      erros[campo.chave] = 'Informe um número';
      continue;
    }
    if (campo.chave === 'numeroCalcado') {
      if (!Number.isInteger(n) || n < 15 || n > 60) {
        erros[campo.chave] = 'Calçado entre 15 e 60';
      }
    } else if (n < 10 || n > 250) {
      erros[campo.chave] = `${campo.rotulo} entre 10 e 250 cm`;
    }
    numeros[campo.chave] = n;
  }
  if (Object.keys(erros).length > 0) {
    return { erros };
  }
  return { erros, medidas: numeros };
}
