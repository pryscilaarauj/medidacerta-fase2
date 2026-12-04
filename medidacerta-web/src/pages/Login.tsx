import { useState } from 'react';
import type { FormEvent } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { api, ApiError } from '../api';
import { useAuth } from '../auth';

export default function Login() {
  const [email, setEmail] = useState('');
  const [senha, setSenha] = useState('');
  const [mostrar, setMostrar] = useState(false);
  const [erro, setErro] = useState('');
  const [enviando, setEnviando] = useState(false);
  const { entrar } = useAuth();
  const navigate = useNavigate();

  async function enviar(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    setErro('');
    setEnviando(true);
    try {
      const r = await api.login(email, senha);
      entrar(r.token, r.nome);
      navigate('/');
    } catch (err) {
      setErro(err instanceof ApiError ? err.message : 'Não foi possível conectar à API.');
    } finally {
      setEnviando(false);
    }
  }

  return (
    <div className="auth-wrap">
      <div className="logo">Medida<b>Certa</b></div>
      <form className="card" onSubmit={enviar}>
        <h2>Entrar</h2>
        <p className="sub">Acesse suas medidas em um só lugar.</p>
        <label htmlFor="email">E-mail</label>
        <input id="email" type="email" value={email} onChange={(e) => setEmail(e.target.value)} required autoComplete="email" />
        <label htmlFor="senha">Senha</label>
        <div className="senha-wrap">
          <input id="senha" type={mostrar ? 'text' : 'password'} value={senha} onChange={(e) => setSenha(e.target.value)} required autoComplete="current-password" />
          <button type="button" className="link" onClick={() => setMostrar(!mostrar)}>{mostrar ? 'ocultar' : 'mostrar'}</button>
        </div>
        {erro && <p className="erro" role="alert">{erro}</p>}
        <button className="btn" type="submit" disabled={enviando}>{enviando ? 'Entrando...' : 'Entrar'}</button>
        <p className="rodape">Ainda não tem conta? <Link to="/cadastro">Cadastre-se</Link></p>
      </form>
    </div>
  );
}
