import { createContext, useCallback, useContext, useMemo, useState } from 'react';
import type { ReactNode } from 'react';
import { lerSessao, salvarSessao } from './api';

interface AuthContextValor {
  token: string | null;
  nome: string | null;
  entrar: (token: string, nome: string) => void;
  sair: () => void;
}

const AuthContext = createContext<AuthContextValor | null>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
  const inicial = lerSessao();
  const [token, setToken] = useState<string | null>(inicial.token);
  const [nome, setNome] = useState<string | null>(inicial.nome);

  const entrar = useCallback((t: string, n: string) => {
    salvarSessao(t, n);
    setToken(t);
    setNome(n);
  }, []);

  const sair = useCallback(() => {
    salvarSessao(null, null);
    setToken(null);
    setNome(null);
  }, []);

  const valor = useMemo(() => ({ token, nome, entrar, sair }), [token, nome, entrar, sair]);
  return <AuthContext.Provider value={valor}>{children}</AuthContext.Provider>;
}

export function useAuth(): AuthContextValor {
  const ctx = useContext(AuthContext);
  if (!ctx) {
    throw new Error('useAuth deve ser usado dentro de AuthProvider');
  }
  return ctx;
}
