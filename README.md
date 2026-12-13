# 💰 Planeja

Aplicação full-stack de **controle de gastos**: registre despesas ou receitas, organize por categoria e acompanhe para onde seu dinheiro está indo.

![Dashboard](./assets/images/dashboard.png)

![Lançamentos](./assets/images/lancamentos.png)

## Sumário

- [Tecnologias](#tecnologias)
- [Pré-requisitos](#pré-requisitos)
- [Configuração](#configuração)
- [Como rodar](#como-rodar)
- [Versão publicada](#versão-publicada)
- [Autenticação](#autenticação)
- [Endpoints](#endpoints)

## Tecnologias

- **Back-end:** Java, Spring Boot, Spring Security, JWT, Spring Data JPA
- **Banco de dados:** PostgreSQL (produção) e H2 (desenvolvimento)
- **Front-end:** Angular (TypeScript)

## Pré-requisitos

- **Java 25** ou superior
- **Node.js 20** ou superior (inclui o npm)
- **PostgreSQL**, somente para a versão de produção

## Configuração

### 1. Variáveis de ambiente

Na pasta `planeja-api`, copie o arquivo de exemplo:

```bash
cp .env.example .env
```

Preencha os valores no `.env`, ele guarda senhas e chaves.

| Variável | Descrição | Exemplo |
|---|---|---|
| `API_KEY` | Chave secreta usada para assinar os tokens de acesso | — |
| `EXP_TIME` | Tempo de expiração do token, em segundos | `1800` (30 minutos) |
| `DB_PRODUCTION_URL` | Endereço do banco PostgreSQL | `jdbc:postgresql://localhost:5433/planeja` |
| `DB_PRODUCTION_USER` | Usuário do banco (perfil `production`) | — |
| `DB_PRODUCTION_PASS` | Senha do banco (perfil `production`) | — |

No perfil `dev`, as variáveis do banco não são necessárias, e `API_KEY` e `EXP_TIME` têm valores padrão.

### 2. Carregar as variáveis

O Spring Boot não lê o `.env` sozinho. Carregue-o no terminal antes de subir a API:

```bash
cd planeja-api
set -a; source .env; set +a
```

Ou configure as mesmas variáveis em *Run Configuration → Environment variables* na sua IDE.

### 3. Perfis

| Perfil | Quando usar | Banco |
|---|---|---|
| `dev` | Desenvolvimento e testes locais | H2 em arquivo (`./data/planeja-db`) |
| `production` | Execução com PostgreSQL | PostgreSQL, via variáveis `DB_PRODUCTION_*` |

O perfil é escolhido na execução, com a variável `SPRING_PROFILES_ACTIVE`.

## Como rodar

### Back-end

```bash
cd planeja-api

# Desenvolvimento (H2)
SPRING_PROFILES_ACTIVE=dev ./mvnw spring-boot:run

# Produção (PostgreSQL)
SPRING_PROFILES_ACTIVE=production ./mvnw spring-boot:run
```

A API sobe em `http://localhost:8080`.

No perfil `dev`, o console do H2 fica em `http://localhost:8080/h2-console`, com a JDBC URL `jdbc:h2:file:./data/planeja-db`, usuário `sa` e senha `sa`.

> No perfil `dev`, os dados são salvos na pasta `data/` e continuam disponíveis entre execuções. Apague essa pasta para começar do zero.

### Front-end

```bash
cd planeja-app
npm install
npm start
```

A aplicação sobe em `http://localhost:4200`.

## Versão publicada

- **Interface:** https://app.isaacpatrocinio.com.br
- **API:** https://api.isaacpatrocinio.com.br

Ambos rodam no Render (plano gratuito). Se o serviço estiver inativo, a primeira requisição pode demorar cerca de 50 segundos.

## Autenticação

As rotas de categorias, cartões e lançamentos exigem o header:

```
Authorization: Bearer <token>
```

O token é obtido ao se cadastrar em `/auth/signup` ou ao fazer login em `/auth/signin`. O token expira conforme `EXP_TIME`. Quando expirar, o front-end encerra a sessão e redireciona para a tela de login.

Requisições sem token válido recebem `401 Unauthorized`.

## Endpoints

> Os exemplos abaixo usam `http://localhost:8080`. Na versão publicada, a base é `https://api.isaacpatrocinio.com.br`.

### Autenticação

#### Cadastrar usuário

- **URL:** `POST /auth/signup`
- **Resposta:** `200 OK`

```json
{
  "nome": "Isaac",
  "login": "isaac",
  "senha": "123456"
}
```

> A senha deve ter no mínimo 6 caracteres.

#### Login

- **URL:** `POST /auth/signin`
- **Resposta:** `200 OK`, com o token JWT

```json
{
  "login": "isaac",
  "senha": "123456"
}
```

### Categorias

#### Cadastrar categoria

- **URL:** `POST /categorias`
- **Resposta:** `201 Created`

```json
{
  "nome": "Transporte"
}
```

### Cartões

#### Cadastrar cartão

- **URL:** `POST /cartoes`
- **Resposta:** `201 Created`

```json
{
  "nome": "Nubank Platinum",
  "bandeira": "MASTERCARD"
}
```

### Lançamentos

#### Registrar lançamento

- **URL:** `POST /lancamentos`
- **Resposta:** `201 Created`

```json
{
  "categoriaId": "b9fc73a1-612d-4f36-b3cf-0a6737fecedb",
  "tipo": "DESPESA",
  "data": "2026-12-05",
  "valor": "1000.00",
  "cartaoId": "79b17856-f3a0-4c0f-8c1c-4c0ee4b33dcf"
}
```
