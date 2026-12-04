import { useEffect, useState } from 'react';
import type { FormEvent } from 'react';
import { useNavigate } from 'react-router-dom';
import { api, ApiError } from '../api';
import { useAuth } from '../auth';
import Topo from '../Topo';
import type { Medidas } from '../types';
import { CAMPOS, validarMedidas } from '../utils';
import type { ErrosForm } from '../utils';

const VAZIO: Record<keyof Medidas, string> = {
  busto: '', torax: '', cintura: '', quadril: '', coxa: '', numeroCalcado: '',
};

export default function FormMedidas({ modo }: { modo: 'criar' | 'editar' }) {
  const [valores, setValores] = useState<Record<keyof Medidas, string>>(VAZIO);
  const [erros, setErros] = useState<ErrosForm>({});
  const [erroGeral, setErroGeral] = useState('');
  const [enviando, setEnviando] = useState(false);
  const navigate = useNavigate();
  const { sair } = useAuth();

  useEffect(() => {
    if (modo !== 'editar') {
      return;
    }
    api.minhaMedida()
      .then((m) => {
        if (!m) {
          navigate('/medidas/novo', { replace: true });
          return;
        }
        setValores({
          busto: String(m.busto), torax: String(m.torax), cintura: String(m.cintura),
          quadril: String(m.quadril), coxa: String(m.coxa), numeroCalcado: String(m.numeroCalcado),
        });
      })
      .catch((err) => {
        if (err instanceof ApiError && err.status === 401) {
          sair();
        } else {
          setErroGeral('Não foi possível carregar suas medidas.');
        }
      });
  }, [modo, navigate, sair]);

  async function enviar(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    setErroGeral('');
    const resultado = validarMedidas(valores);
    setErros(resultado.erros);
    if (!resultado.medidas) {
      return;
    }
    setEnviando(true);
    try {
      if (modo === 'criar') {
        await api.criarMedidas(resultado.medidas);
      } else {
        await api.atualizarMedidas(resultado.medidas);
      }
      navigate('/');
    } catch (err) {
      if (err instanceof ApiError && err.status === 401) {
        sair();
      } else if (err instanceof ApiError && err.status === 409) {
        navigate('/');
      } else {
        setErroGeral(err instanceof ApiError ? err.message : 'Não foi possível conectar à API.');
      }
    } finally {
      setEnviando(false);
    }
  }

  return (
    <>
      <Topo />
      <main className="conteudo">
        <h1>{modo === 'criar' ? 'Registrar medidas' : 'Editar medidas'}</h1>
        <p className="sub">Use uma fita métrica e informe os valores em centímetros.</p>
        <form onSubmit={enviar} noValidate>
          <div className="duas-colunas">
            {CAMPOS.map((c) => (
              <div key={c.chave}>
                <label htmlFor={c.chave}>{c.rotulo}</label>
                <div className="com-unidade">
                  <input
                    id={c.chave}
                    inputMode="decimal"
                    value={valores[c.chave]}
                    onChange={(e) => setValores({ ...valores, [c.chave]: e.target.value })}
                  />
                  <span>{c.unidade}</span>
                </div>
                {erros[c.chave] && <p className="erro">{erros[c.chave]}</p>}
              </div>
            ))}
          </div>
          {erroGeral && <p className="erro" role="alert">{erroGeral}</p>}
          <button className="btn verde" type="submit" disabled={enviando}>
            {enviando ? 'Salvando...' : modo === 'criar' ? 'Salvar e gerar código' : 'Salvar alterações'}
          </button>
          <button className="btn contorno" type="button" onClick={() => navigate('/')}>Cancelar</button>
        </form>
      </main>
    </>
  );
}
