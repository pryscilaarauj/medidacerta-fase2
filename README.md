# MedidaCerta – API

API REST do **MedidaCerta**, sistema de medidas pessoais para compras de vestuário online. O consumidor registra suas medidas (busto, tórax, cintura, quadril, coxa e número do calçado) e recebe um código de acesso. Qualquer e-commerce consulta as medidas informando apenas o código.

Projeto da Disciplina Integradora de Desenvolvimento de Projetos (PUCRS Online) – autora: Pryscila Vitória de Sousa Araújo.

- Frontend: https://github.com/pryscilaarauj/medidacerta-web
- Documentação da modelagem (Fase 1): pasta [`docs/`](docs/)

## Tecnologias
Java 17 · Spring Boot 3.3 (Web, Security, Data JPA, Validation) · PostgreSQL 16 · JWT (jjwt) · BCrypt · springdoc-openapi (Swagger) · JUnit 5 + MockMvc (H2 nos testes) · Docker · GitHub Actions

## Como executar

### Opção 1 – tudo com Docker (API + banco + frontend)
Clone `medidacerta-api` e `medidacerta-web` **lado a lado** e, dentro de `medidacerta-api`:

```bash
docker compose up --build
```

| Serviço | Endereço |
|---|---|
| Frontend | http://localhost:3000 |
| API | http://localhost:8080 |
| Swagger (documentação da API) | http://localhost:8080/swagger-ui.html |

### Opção 2 – só a API (precisa de um PostgreSQL local)
```bash
# banco: database/usuário/senha "medidacerta" em localhost:5432
mvn spring-boot:run
```
Variáveis opcionais: `DB_URL`, `DB_USER`, `DB_PASSWORD`, `JWT_SECRET` (mínimo 32 caracteres), `CORS_ORIGINS`.

### Build e testes
```bash
mvn clean verify      # compila, roda os testes e gera target/medidacerta-api-1.0.0.jar
```

## Endpoints

| Método | Rota | Acesso | Descrição |
|---|---|---|---|
| POST | `/api/auth/cadastro` | público | Cria conta (nome, e-mail, senha ≥ 8) |
| POST | `/api/auth/login` | público | Retorna o token JWT |
| GET | `/api/medidas/minha` | login | Minhas medidas e código |
| POST | `/api/medidas` | login | Registra medidas e gera o código |
| PUT | `/api/medidas` | login | Edita medidas (mantém o código) |
| DELETE | `/api/medidas` | login | Exclui as medidas (código deixa de funcionar) |
| POST | `/api/medidas/codigo/regenerar` | login | Gera novo código e revoga o anterior |
| POST | `/api/conta/excluir` | login | Exclui a conta e todos os dados (exige a senha) |
| GET | `/api/v1/medidas/{codigo}` | **público (lojistas)** | Retorna somente as medidas do código |

Exemplo para lojistas:

```bash
curl http://localhost:8080/api/v1/medidas/K7Q39XPDM4TZ
# {"busto":92.0,"torax":88.0,"cintura":74.0,"quadril":100.0,"coxa":58.0,"numeroCalcado":37}
```
Respostas de erro: `400` formato de código inválido · `404` código inexistente, revogado ou de medidas excluídas · `429` limite de 60 consultas por minuto por IP.

## Estrutura
```
src/main/java/com/medidacerta
  domain/      entidades JPA (Usuario, Medida, CodigoAcesso)
  repository/  Spring Data JPA
  service/     regras de negócio
  security/    JWT, filtro de autenticação, limite de requisições
  web/         controllers REST e tratamento de erros
  dto/         objetos de entrada/saída
```
