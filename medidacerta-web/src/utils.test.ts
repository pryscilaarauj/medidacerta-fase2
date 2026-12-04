import { describe, expect, it } from 'vitest';
import { formatarCodigo, validarMedidas } from './utils';

const validos = { busto: '92', torax: '88', cintura: '74', quadril: '100', coxa: '58', numeroCalcado: '37' };

describe('formatarCodigo', () => {
  it('agrupa o código de 12 caracteres de 4 em 4', () => {
    expect(formatarCodigo('K7Q39XPDM4TZ')).toBe('K7Q3-9XPD-M4TZ');
  });
});

describe('validarMedidas', () => {
  it('aceita valores válidos e vírgula decimal', () => {
    const r = validarMedidas({ ...validos, busto: '92,5' });
    expect(r.erros).toEqual({});
    expect(r.medidas?.busto).toBe(92.5);
  });

  it('rejeita medida fora da faixa e campo vazio', () => {
    const r = validarMedidas({ ...validos, busto: '5', cintura: '' });
    expect(r.erros.busto).toBeDefined();
    expect(r.erros.cintura).toBeDefined();
    expect(r.medidas).toBeUndefined();
  });

  it('rejeita calçado fora de 15 a 60 ou não inteiro', () => {
    expect(validarMedidas({ ...validos, numeroCalcado: '70' }).erros.numeroCalcado).toBeDefined();
    expect(validarMedidas({ ...validos, numeroCalcado: '37.5' }).erros.numeroCalcado).toBeDefined();
  });
});
