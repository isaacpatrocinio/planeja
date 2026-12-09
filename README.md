# 💰 Planeja

Aplicação full-stack de **controle de gastos**: registre despesas ou receitas, organize por categoria e acompanhe para onde seu dinheiro está indo.

## Layout
![Dashboard](./assets/images/dashboard.png)


![Lançamentos](./assets/images/lancamentos.png)
 
## Arquitetura
 
- **Back-end:** API REST em Java com Spring Boot
- **Front-end:** interface web em Angular (TypeScript)
 
## Endpoints
 
### Cadastrar nova categoria
 
- **URL:** `/categorias`
- **Método:** `POST`
- **Resposta:** `201 CREATED`
- **Corpo da requisição:**
 
```json
{
  "nome": "Transporte"
}
```
 
### Registrar um lançamento financeiro
 
- **URL:** `/lancamentos`
- **Método:** `POST`
- **Resposta:** `201 CREATED`
- **Corpo da requisição:**
 
```json
{
  "categoriaId": "b9fc73a1-612d-4f36-b3cf-0a6737fecedb",
  "tipo": "DESPESA",
  "data": "2026-12-05",
  "valor": "1000.00",
  "cartaoId": "79b17856-f3a0-4c0f-8c1c-4c0ee4b33dcf"
}
```
 
### Cadastrar novo cartão
 
- **URL:** `/cartoes`
- **Método:** `POST`
- **Resposta:** `201 CREATED`
- **Corpo da requisição:**
 
```json
{
  "nome": "Nubank Platinum",
  "bandeira": "MASTERCARD"
}
```
 ### Cadastrar novo usuário

- **URL:** `/auth/signup`
- **Método:** `POST`
- **Resposta:** `200 OK`
- **Corpo da requisição:**

```json
{
  "nome": "",
  "login": "",
  "senha": ""
}
```

### Login

- **URL:** `/auth/signin`
- **Método:** `POST`
- **Resposta:** `200 OK`
- **Corpo da requisição:**

```json
{
  "login": "",
  "senha": ""
}
```
