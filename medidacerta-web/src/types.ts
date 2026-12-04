export interface Medidas {
  busto: number;
  torax: number;
  cintura: number;
  quadril: number;
  coxa: number;
  numeroCalcado: number;
}

export interface MedidaResposta extends Medidas {
  id: string;
  atualizadoEm: string;
  codigo: string | null;
}

export interface LoginResposta {
  token: string;
  nome: string;
}
