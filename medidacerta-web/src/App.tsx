import type { ReactNode } from 'react';
import { Navigate, Route, Routes } from 'react-router-dom';
import { useAuth } from './auth';
import Cadastro from './pages/Cadastro';
import FormMedidas from './pages/FormMedidas';
import Login from './pages/Login';
import MinhasMedidas from './pages/MinhasMedidas';

function Protegida({ children }: { children: ReactNode }) {
  const { token } = useAuth();
  return token ? <>{children}</> : <Navigate to="/entrar" replace />;
}

export default function App() {
  return (
    <Routes>
      <Route path="/entrar" element={<Login />} />
      <Route path="/cadastro" element={<Cadastro />} />
      <Route path="/" element={<Protegida><MinhasMedidas /></Protegida>} />
      <Route path="/medidas/novo" element={<Protegida><FormMedidas modo="criar" /></Protegida>} />
      <Route path="/medidas/editar" element={<Protegida><FormMedidas modo="editar" /></Protegida>} />
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}
