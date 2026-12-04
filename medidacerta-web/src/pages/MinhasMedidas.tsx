import { useCallback, useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { api, ApiError } from '../api';
import { useAuth } from '../auth';
import Topo from '../Topo';
import type { MedidaResposta } from '../types';
import { CAMPOS, formatarCodigo } from '../utils';

type Modal = 'excluir-medidas' | 'regenerar' | 'excluir-conta' | null;

export default function MinhasMedidas() {
  const [medida, setMedida] = useState<MedidaResposta | null>(null);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState('');
  const [modal, setModal] = useState<Modal>(null);
  const [copiado, setCopiado] = useState(false);
  const [senhaConta, setSenhaConta] = useState('');
  const [erroModal, setErroModal] = useState('');
  const { sair } = useAuth();
  const navigate = useNavigate();

  const tratarErro = useCallback((err: unknown) => {
    if (err instanceof ApiError && err.status === 401) {
      sair();
      navigate('/entrar');
      return;
    }
    setErro(err instanceof ApiError ? err.message : 'Não foi possível conectar à API.');
  }, [sair, navigate]);

  useEffect(() => {
    api.minhaMedida()
      .then(setMedida)
      .catch(tratarErro)
      .finally(() => setCarregando(false));
  }, [tratarErro]);

  async function copiar() {
    if (!medida?.codigo) {
      return;
    }
    try {
      await navigator.clipboard.writeText(medida.codigo);
      setCopiado(true);
      setTimeout(() => setCopiado(false), 2500);
    } catch {
      setErro('Não foi possível copiar automaticamente. Selecione o código e copie manualmente.');
    }
  }

  function fecharModal() {
    setModal(null);
    setSenhaConta('');
    setErroModal('');
  }

  async function confirmarExclusaoMedidas() {
    try {
      await api.excluirMedidas();
      setMedida(null);
      fecharModal();
    } catch (err) {
      tratarErro(err);
      fecharModal();
    }
  }

  async function confirmarRegenerar() {
    try {
      setMedida(await api.regenerarCodigo());
      fecharModal();
    } catch (err) {
      tratarErro(err);
      fecharModal();
    }
  }

  async function confirmarExclusaoConta() {
    setErroModal('');
    try {
      await api.excluirConta(senhaConta);
      sair();
      navigate('/entrar');
    } catch (err) {
      setErroModal(err instanceof ApiError ? err.message : 'Não foi possível conectar à API.');
    }
  }

  return (
    <>
      <Topo />
      <main className="conteudo">
        <h1>Minhas medidas</h1>
        {erro && <p className="erro" role="alert">{erro}</p>}
        {carregando && <p className="sub">Carregando...</p>}

        {!carregando && !medida && (
          <div className="card vazio">
            <p>Você ainda não registrou suas medidas.</p>
            <button className="btn verde" onClick={() => navigate('/medidas/novo')}>Registrar medidas</button>
          </div>
        )}

        {medida && (
          <>
            <p className="sub">Atualizadas em {new Date(medida.atualizadoEm).toLocaleDateString('pt-BR')}</p>
            <section className="codigo">
              <small>Seu código de acesso</small>
              <div className="codigo-valor" data-testid="codigo">{medida.codigo ? formatarCodigo(medida.codigo) : '—'}</div>
              <div className="linha">
                <button className="btn verde pequeno" onClick={copiar}>{copiado ? 'Código copiado!' : 'Copiar código'}</button>
                <button className="btn translucido pequeno" onClick={() => setModal('regenerar')}>Gerar novo código</button>
              </div>
            </section>

            <section className="tiles">
              {CAMPOS.map((c) => (
                <div className="tile" key={c.chave}>
                  <small>{c.rotulo}</small>
                  <div>{medida[c.chave]} <span>{c.chave === 'numeroCalcado' ? '' : 'cm'}</span></div>
                </div>
              ))}
            </section>

            <div className="linha acoes">
              <button className="btn contorno pequeno" onClick={() => navigate('/medidas/editar')}>Editar medidas</button>
              <button className="btn contorno perigo pequeno" onClick={() => setModal('excluir-medidas')}>Excluir minhas medidas</button>
            </div>
            <p className="sub">Informe o código na loja parceira para preencher suas medidas automaticamente.</p>
          </>
        )}

        <hr />
        <button className="link perigo" onClick={() => setModal('excluir-conta')}>Excluir minha conta e todos os meus dados</button>
      </main>

      {modal && (
        <div className="overlay" role="dialog" aria-modal="true">
          <div className="modal">
            {modal === 'excluir-medidas' && (
              <>
                <h2>Excluir suas medidas?</h2>
                <p>Todos os dados serão apagados e o código <b>{medida?.codigo ? formatarCodigo(medida.codigo) : ''}</b> deixará de funcionar nas lojas. Esta ação não pode ser desfeita.</p>
                <div className="linha">
                  <button className="btn contorno" onClick={fecharModal}>Cancelar</button>
                  <button className="btn vermelho" onClick={confirmarExclusaoMedidas}>Sim, excluir</button>
                </div>
              </>
            )}
            {modal === 'regenerar' && (
              <>
                <h2>Gerar novo código?</h2>
                <p>O código atual será revogado imediatamente e deixará de funcionar nas lojas.</p>
                <div className="linha">
                  <button className="btn contorno" onClick={fecharModal}>Cancelar</button>
                  <button className="btn verde" onClick={confirmarRegenerar}>Gerar novo código</button>
                </div>
              </>
            )}
            {modal === 'excluir-conta' && (
              <>
                <h2>Excluir sua conta?</h2>
                <p>Sua conta, suas medidas e seus códigos serão apagados definitivamente. Confirme com a sua senha.</p>
                <input type="password" placeholder="Senha" value={senhaConta} onChange={(e) => setSenhaConta(e.target.value)} />
                {erroModal && <p className="erro" role="alert">{erroModal}</p>}
                <div className="linha">
                  <button className="btn contorno" onClick={fecharModal}>Cancelar</button>
                  <button className="btn vermelho" onClick={confirmarExclusaoConta} disabled={!senhaConta}>Excluir conta</button>
                </div>
              </>
            )}
          </div>
        </div>
      )}
    </>
  );
}
