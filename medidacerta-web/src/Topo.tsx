import { useNavigate } from 'react-router-dom';
import { useAuth } from './auth';

export default function Topo() {
  const { nome, sair } = useAuth();
  const navigate = useNavigate();
  return (
    <header className="topo">
      <div className="logo pequeno">Medida<b>Certa</b></div>
      <span>
        {nome}
        {' · '}
        <button className="link" onClick={() => { sair(); navigate('/entrar'); }}>Sair</button>
      </span>
    </header>
  );
}
