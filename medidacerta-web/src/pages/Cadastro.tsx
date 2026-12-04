import { useState } from 'react';
import type { FormEvent } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { api, ApiError } from '../api';

export default function Cadastro() {
  const [nome, setNome] = useState('');
  const [email, setEmail] = useState('');
  const [senha, setSenha] = useState('');
  const [confirmar, setConfirmar] = useState('');
  const [lgpd, setLgpd] = useState(false);
  const [erro, setErro] = useState('');
  const [enviando, setEnviando] = useState(false);
  const navigate = useNavigate();

  async function enviar(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    setErro('');
    if (senha.length < 8) {
      setErro('A senha deve ter no mínimo 8 caracteres.');
      return;
    }
    if (senha !== confirmar) {
      setErro('As senhas não conferem.');
      return;
    }
    if (!lgpd) {
      setErro('É preciso concordar com o uso dos dados (LGPD).');
      return;
    }
    setEnviando(true);
    try {
      await api.cadastrar(nome, email, senha);
      navigate('/entrar');
    } catch (err) {
      if (err instanceof ApiError) {
        const detalhe = err.campos ? ' ' + Object.values(err.campos).join(' ') : '';
        setErro(err.message + detalhe);
      } else {
        setErro('Não foi possível conectar à API.');
      }
    } finally {
      setEnviando(false);
    }
  }

  return (
    <div className="auth-wrap">
      <div className="logo">Medida<b>Certa</b></div>
      <form className="card" onSubmit={enviar}>
        <h2>Criar conta</h2>
        <p className="sub">Leva menos de um minuto.</p>
        <label htmlFor="nome">Nome completo</label>
        <input id="nome" value={nome} onChange={(e) => setNome(e.target.value)} required maxLength={100} />
        <label htmlFor="email">E-mail</label>
        <input id="email" type="email" value={email} onChange={(e) => setEmail(e.target.value)} required autoComplete="email" />
        <label htmlFor="senha">Senha (mín. 8 caracteres)</label>
        <input id="senha" type="password" value={senha} onChange={(e) => setSenha(e.target.value)} required autoComplete="new-password" />
        <label htmlFor="confirmar">Confirmar senha</label>
        <input id="confirmar" type="password" value={confirmar} onChange={(e) => setConfirmar(e.target.value)} required autoComplete="new-password" />
        <label className="check">
          <input type="checkbox" checked={lgpd} onChange={(e) => setLgpd(e.target.checked)} />
          Concordo com o uso dos meus dados conforme a LGPD.
        </label>
        {erro && <p className="erro" role="alert">{erro}</p>}
        <button className="btn verde" type="submit" disabled={enviando}>{enviando ? 'Criando...' : 'Criar conta'}</button>
        <p className="rodape">Já tem conta? <Link to="/entrar">Entrar</Link></p>
      </form>
    </div>
  );
}
