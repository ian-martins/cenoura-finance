# Transactions API

## 1. Visão geral

O recurso Transactions é responsável pelo gerenciamento das transações financeiras dos usuários do Cenoura Finance.

Uma transação representa uma movimentação financeira, podendo ser uma receita ou uma despesa.

O módulo disponibiliza operações para criação, consulta, atualização e exclusão de transações.

**Base URL:** `http://localhost:8080`

## 2. Modelo de dados

### Transaction

| Campo | Tipo | Descrição |
|---|---|---|
| id | UUID | Identificador único da transação |
| amount | BigDecimal | Valor da movimentação |
| currency | String | Moeda utilizada (ISO 4217) |
| type | String | Tipo da movimentação |
| date | LocalDate | Data da movimentação |
| status | String | Estado atual da transação |
| description | String | Descrição da movimentação |

### Valores possíveis

**type**
- `INCOME`: Receita.
- `EXPENSE`: Despesa.

**status**
- `PENDING`: Pendente.
- `COMPLETED`: Concluída.
- `CANCELLED`: Cancelada.

*Os valores acima são uma proposta inicial e devem acompanhar os enums e regras efetivamente implementados no domínio.*

---

## 3. Endpoints

### 3.1 Criar transação

**POST** `/transactions`

Cria uma nova transação financeira.

**Request Body**

```json
{
  "amount": 150.75,
  "currency": "BRL",
  "type": "EXPENSE",
  "date": "2026-12-09",
  "status": "COMPLETED",
  "description": "Compra de supermercado"
}
```

**Response — 201 Created**

```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "amount": 150.75,
  "currency": "BRL",
  "type": "EXPENSE",
  "date": "2026-12-09",
  "status": "COMPLETED",
  "description": "Compra de supermercado"
}
```

**Possíveis respostas HTTP**
- `201 Created`: Transação criada.
- `400 Bad Request`: Dados inválidos.
- `500 Internal Server Error`: Erro inesperado.

### 3.2 Buscar todas as transações

**GET** `/transactions`

Retorna todas as transações cadastradas.

**Response — 200 OK**

```json
[
  {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "amount": 150.75,
    "currency": "BRL",
    "type": "EXPENSE",
    "date": "2026-12-09",
    "status": "COMPLETED",
    "description": "Compra de supermercado"
  }
]
```

### 3.3 Buscar transação por ID

**GET** `/transactions/{id}`

Retorna uma transação específica.

**Path Parameters**

| Parâmetro | Tipo | Descrição |
|---|---|---|
| id | UUID | Identificador da transação |

**Possíveis respostas HTTP**
- `200 OK`: Transação encontrada.
- `404 Not Found`: Transação não encontrada.
- `400 Bad Request`: UUID inválido.

### 3.4 Atualizar transação

**PUT** `/transactions/{id}`

Atualiza os dados de uma transação existente.

**Path Parameters**

| Parâmetro | Tipo | Descrição |
|---|---|---|
| id | UUID | Identificador da transação |

**Request Body**

```json
{
  "amount": 180.00,
  "currency": "BRL",
  "type": "EXPENSE",
  "date": "2026-12-09",
  "status": "COMPLETED",
  "description": "Compra de supermercado atualizada"
}
```

**Possíveis respostas HTTP**
- `200 OK`: Transação atualizada.
- `400 Bad Request`: Dados inválidos.
- `404 Not Found`: Transação não encontrada.

### 3.5 Excluir transação

**DELETE** `/transactions/{id}`

Remove uma transação existente.

**Path Parameters**

| Parâmetro | Tipo | Descrição |
|---|---|---|
| id | UUID | Identificador da transação |

**Possíveis respostas HTTP**
- `204 No Content`: Transação removida.
- `404 Not Found`: Transação não encontrada.

---

## 4. Validações e regras de negócio

As seguintes regras devem ser consideradas durante a implementação:

- O valor da transação deve ser maior que zero.
- A moeda deve utilizar um código ISO 4217 válido.
- O tipo deve corresponder a uma operação permitida.
- A data deve ser válida.
- O identificador deve ser único e gerenciado pela aplicação ou persistência.
- A descrição deve respeitar o limite de caracteres definido pelo domínio.

*As regras devem ser atualizadas conforme forem implementadas no domínio.*

---

## 5. Tratamento de erros

As respostas de erro devem seguir um formato padronizado.

**Exemplo — 400 Bad Request**

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Transaction amount must be greater than zero"
}
```

O formato definitivo deverá acompanhar o mecanismo global de tratamento de exceções da aplicação.

---

## 6. Histórico de alterações

| Versão | Data | Descrição |
|---|---|---|
| 1.0 | 09/12/2026 | Estrutura inicial da documentação |