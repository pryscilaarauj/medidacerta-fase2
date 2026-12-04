import type { LoginResposta, MedidaResposta, Medidas } from './types';

const TOKEN_KEY = 'medidacerta_token';
const NOME_KEY = 'medidacerta_nome';

export function lerSessao(): { token: string | null; nome: string | null } {
  try {
    return { token: localStorage.getItem(TOKEN_KEY), nome: localStorage.getItem(NOME_KEY) };
  } catch {
    return { token: null, nome: null };
  }
}

export function salvarSessao(token: string | null, nome: string | null): void {
  try {
    if (token && nome) {
      localStorage.setItem(TOKEN_KEY, token);
      localStorage.setItem(NOME_KEY, nome);
    } else {
      localStorage.removeItem(TOKEN_KEY);
      localStorage.removeItem(NOME_KEY);
    }
  } catch {
    // armazenamento indisponível: a sessão vale apenas até recarregar a página
  }
}

export class ApiError extends Error {
  status: number;
  campos?: Record<string, string>;

  constructor(status: number, mensagem: string, campos?: Record<string, string>) {
    super(mensagem);
    this.status = status;
    this.campos = campos;
  }
}

async function request<T>(caminho: string, opcoes: RequestInit = {}, autenticado = true): Promise<T> {
  const headers: Record<string, string> = { 'Content-Type': 'application/json' };
  const { token } = lerSessao();
  if (autenticado && token) {
    headers.Authorization = `Bearer ${token}`;
  }
  const res = await fetch(`/api${caminho}`, { ...opcoes, headers });
  if (res.status === 204) {
    return undefined as T;
  }
  let corpo: any = null;
  try {
    corpo = await res.json();
  } catch {
    corpo = null;
  }
  if (!res.ok) {
    throw new ApiError(res.status, corpo?.erro ?? 'Erro inesperado. Tente novamente.', corpo?.campos);
  }
  return corpo as T;
}

export const api = {
  cadastrar: (nome: string, email: string, senha: string) =>
    request<unknown>('/auth/cadastro', { method: 'POST', body: JSON.stringify({ nome, email, senha }) }, false),

  login: (email: string, senha: string) =>
    request<LoginResposta>('/auth/login', { method: 'POST', body: JSON.stringify({ email, senha }) }, false),

  /** Retorna null quando o usuário ainda não cadastrou medidas. */
  async minhaMedida(): Promise<MedidaResposta | null> {
    try {
      return await request<MedidaResposta>('/medidas/minha');
    } catch (e) {
      if (e instanceof ApiError && e.status === 404) {
        return null;
      }
      throw e;
    }
  },

  criarMedidas: (m: Medidas) => request<MedidaResposta>('/medidas', { method: 'POST', body: JSON.stringify(m) }),

  atualizarMedidas: (m: Medidas) => request<MedidaResposta>('/medidas', { method: 'PUT', body: JSON.stringify(m) }),

  excluirMedidas: () => request<void>('/medidas', { method: 'DELETE' }),

  regenerarCodigo: () => request<MedidaResposta>('/medidas/codigo/regenerar', { method: 'POST' }),

  excluirConta: (senha: string) =>
    request<void>('/conta/excluir', { method: 'POST', body: JSON.stringify({ senha }) }),
};
