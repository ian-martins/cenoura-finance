# API de transações

O caminho base é `/transactions`. Use JSON e datas no formato `AAAA-MM-DD`. Cada valor é positivo e o tipo determina o sentido da movimentação.

| Método e caminho relativo | Sucesso | Resultado |
| --- | --- | --- |
| `POST /new` | 201 | Cria uma receita ou despesa e retorna o registro com UUID. |
| `POST /news` | 201 | Cria uma lista não vazia em uma única transação de banco. |
| `GET /all` | 200 | Lista os registros, inclusive os estornos. |
| `GET /{id}` | 200 | Consulta um registro por UUID. |
| `PATCH /{id}/posted` | 200 | Confirma uma pendência e devolve o registro atualizado. |
| `PATCH /{id}/cancelled` | 200 | Cancela uma pendência e devolve o registro atualizado. |
| `POST /{id}/refunds` | 201 | Registra um estorno e devolve a nova movimentação. |
| `PATCH /{id}/refunded` | 200 | Estorna o restante na data do servidor e devolve o original atualizado. |

Os três PATCH dispensam corpo. Não há rota de exclusão permanente.

## Criar uma despesa

Envie a `POST /transactions/new` os seis campos obrigatórios. Para o lote, envie uma lista de objetos com o mesmo formato a `POST /transactions/news`.

```json
{
  "amount": 500.00,
  "currency": "BRL",
  "type": "EXPENSE",
  "description": "Compra na loja",
  "date": "2026-01-28",
  "status": "POSTED"
}
```

Use `INCOME` ou `EXPENSE`, uma moeda ISO 4217 e estado inicial `PENDING` ou `POSTED`. O servidor acrescenta `id` e `originalTransactionId` à resposta. O segundo é nulo no lançamento original.

## Estornar parte da despesa

Envie a `POST /transactions/{id}/refunds` o valor na moeda original e uma data igual ou posterior à do lançamento.

```json
{ "amount": 200.00, "date": "2026-02-03" }
```

Exemplo de resposta com UUIDs ilustrativos.

```json
{
  "id": "05be3369-62f3-4df5-a55e-6e06953bc912",
  "amount": 200.00,
  "currency": "BRL",
  "type": "REFUND_CREDIT",
  "description": "Estorno",
  "date": "2026-02-03",
  "status": "POSTED",
  "originalTransactionId": "550e8400-e29b-41d4-a716-446655440000"
}
```

A compra passa para `PARTIALLY_REFUNDED`. Restam R$ 300 para estornar. Ao atingir o total, ela passa para `REFUNDED`. Estornos de receitas geram `REFUND_DEBIT`. Consulte as [regras de negócio](../BUSINESS_RULES.md#cancelamento-e-estorno) para interpretar o extrato.

## Erros de negócio

| HTTP | Exemplo |
| --- | --- |
| 400 | Valor inválido, ID enviado na criação, descrição vazia ou data do estorno anterior à compra. |
| 404 | UUID de transação inexistente. |
| 409 | Cancelamento de compra efetivada, estorno de pendência ou valor acima do restante. |

```json
{ "status": 409, "message": "Transaction Error: O estorno excede o valor restante" }
```
