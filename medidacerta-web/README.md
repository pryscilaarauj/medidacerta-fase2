# MedidaCerta – Frontend

Interface web (SPA) do **MedidaCerta**, sistema de medidas pessoais para compras de vestuário online. Consome a API REST: https://github.com/pryscilaarauj/medidacerta-api

Projeto da Disciplina Integradora de Desenvolvimento de Projetos (PUCRS Online) – autora: Pryscila Vitória de Sousa Araújo.

## Tecnologias
React 18 · TypeScript · Vite · React Router · CSS próprio · Vitest · Docker (nginx)

## Telas
Login · cadastro · minhas medidas (código de acesso, copiar, gerar novo código, excluir medidas, excluir conta) · registrar medidas · editar medidas.

## Como executar

### Desenvolvimento (precisa da API rodando em http://localhost:8080)
```bash
npm install
npm run dev        # http://localhost:5173 (as chamadas /api vão para a API)
```
Para usar outra API: `VITE_API_URL=http://host:porta npm run dev`.

### Build e testes
```bash
npm test           # testes unitários (Vitest)
npm run build      # verifica os tipos e gera a pasta dist/
```

### Sistema completo com Docker
Veja o `docker-compose.yml` do repositório [medidacerta-api](https://github.com/pryscilaarauj/medidacerta-api) (clone os dois repositórios lado a lado e rode `docker compose up --build`). O frontend fica em http://localhost:3000.

## Estrutura
```
src/
  api.ts        chamadas à API e sessão (token JWT)
  auth.tsx      contexto de autenticação
  utils.ts      formatação do código e validação das medidas
  pages/        Login, Cadastro, MinhasMedidas, FormMedidas
  styles.css
```
