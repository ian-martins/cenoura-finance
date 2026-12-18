# API de transações

O caminho base é `/transactions`. Use JSON e datas no formato `AAAA-MM-DD`. Cada valor é positivo e o tipo determina o sentido da movimentação.

| Método e caminho relativo | Sucesso | Resultado |
| --- | --- | --- |
| `POST /new` | 201 | Cria uma receita ou despesa e retorna o registro com UUID. |
| `POST /news` | 201 | Cria uma lista não vazia em uma única transação de banco. |
| `GET /all` | 200 | Lista os registros, inclusive os estornos. |
| `GET /{id}` | 200 | Consulta um registro por UUID. |
| `PUT /{id}` | 200 | Edita um lançamento manual usando a versão consultada. |
| `GET /{id}/history` | 200 | Lista as versões do lançamento, da primeira até a atual. |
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

Use `INCOME` ou `EXPENSE`, uma moeda ISO 4217 e estado inicial `PENDING` ou `POSTED`. Na criação manual, a resposta inclui o UUID gerado em `id`, `version` igual a 1, `source` igual a `MANUAL` e `originalTransactionId` nulo.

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
  "originalTransactionId": "550e8400-e29b-41d4-a716-446655440000",
  "version": 1,
  "source": "SYSTEM"
}
```

A compra passa para `PARTIALLY_REFUNDED`. Restam R$ 300 para estornar. Ao atingir o total, ela passa para `REFUNDED`. Estornos de receitas geram `REFUND_DEBIT`. Consulte as [regras de negócio](../BUSINESS_RULES.md#cancelamento-e-estorno) para interpretar o extrato.

## Erros de negócio

| HTTP | Exemplo |
| --- | --- |
| 400 | Valor inválido, ID enviado na criação, descrição vazia ou data do estorno anterior à compra. |
| 404 | UUID de transação inexistente. |
| 409 | Versão desatualizada na edição, cancelamento de compra efetivada, estorno de pendência ou valor acima do restante. |

```json
{ "status": 409, "message": "Transaction Error: O estorno excede o valor restante" }
```

## Editar um lançamento manual

Consulte `GET /transactions/{id}` e use o campo `version` como `expectedVersion` em `PUT /transactions/{id}`. Envie todos os cinco campos editáveis, inclusive os que deseja preservar.

```json
{
  "expectedVersion": 1,
  "amount": 150.00,
  "currency": "BRL",
  "type": "EXPENSE",
  "date": "2026-01-28",
  "description": "Compra na loja"
}
```

Em caso de alteração, a resposta 200 traz o mesmo UUID e a próxima versão. Uma edição idêntica com a versão atual retorna 200 e mantém o número. Uma versão desatualizada retorna 409. Consulte os dados atuais antes de reaplicar a correção. A API também retorna 409 para registros importados, cancelados ou envolvidos em estorno.

Consulte `GET /transactions/{id}/history` para obter a lista em ordem crescente de versão, incluindo a atual. Cada item contém `transaction`, com os dados daquela versão, e `recordedAt`, com o instante de gravação em UTC. A versão inicial de um registro legado tem `recordedAt` nulo. A data financeira está em `transaction.date`.
