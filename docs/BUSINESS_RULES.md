# Cenoura Finance · Regras de negócio

Este documento separa decisões de produto, comportamento atual do código e propostas em discussão. O [plano de desenvolvimento](ROADMAP.md) acompanha a implementação.

## Decisões aprovadas

### Contas e origem dos dados

- O sistema será de uso pessoal. A primeira versão permitirá lançamentos manuais, inclusive futuros.
- Contas manuais e integradas poderão coexistir. A escolha entre Pluggy e integração direta continua aberta.
- O escopo inicial considera Bradesco (conta salário), Mercado Pago e Nubank. Rico e XP são as corretoras de referência para a etapa de investimentos.
- O sistema deve distinguir valores em moedas diferentes. Sem conversão definida, os totais ficam separados por moeda. Por exemplo, R$ 100 e US$ 20 aparecem como dois valores.

### Saldos

O **saldo atual** parte do saldo inicial e incorpora as movimentações efetivadas desde a abertura do controle. O **saldo projetado** acrescenta ao saldo atual o efeito dos lançamentos pendentes até a data escolhida. Lançamentos cancelados ficam fora dos dois cálculos.

Exemplo de uma conta em reais, com projeção até 31 de janeiro. A coluna de impacto mostra o sentido do dinheiro na conta.

| Data | Lançamento | Situação em 10 de janeiro | Impacto |
| --- | --- | --- | ---: |
| 01/01 | Saldo inicial | Referência | R$ 1.000 |
| 05/01 | Salário | Efetivado | + R$ 5.000 |
| 08/01 | Aluguel | Efetivado | − R$ 1.500 |
| 09/01 | Compra | Cancelada | R$ 0 |
| 15/01 | Internet | Pendente | − R$ 100 |
| 20/01 | Academia | Pendente | − R$ 150 |

Em 10 de janeiro, o saldo atual é **R$ 4.500** e o projetado para 31 de janeiro é **R$ 4.250**. Ao confirmar a internet em 15 de janeiro, o saldo atual passa para R$ 4.400. A projeção permanece em R$ 4.250 porque a internet já estava prevista.

Futuramente, o sistema guardará também o **saldo informado pelo banco**. Conciliar significa comparar esse valor com o calculado para a mesma conta, moeda e momento de referência e investigar diferenças. Por exemplo, uma tarifa ausente no controle manual pode explicar uma divergência.

### Transferências entre contas próprias

Uma transferência interna movimenta dinheiro entre contas do titular. A saída reduz o saldo da origem e a entrada aumenta o do destino. Ambas ficam fora dos totais de receitas e despesas.

Exemplo sem tarifa, na mesma moeda, após a efetivação nos dois lados.

| Conta | Antes | Movimento | Depois |
| --- | ---: | ---: | ---: |
| Bradesco | R$ 4.500 | − R$ 1.000 | R$ 3.500 |
| Nubank | R$ 200 | + R$ 1.000 | R$ 1.200 |
| **Total** | **R$ 4.700** | **R$ 0** | **R$ 4.700** |

## Ciclo de vida de Transaction

O domínio exige um valor positivo, moeda, tipo, data, estado e descrição preenchida. Uma receita (`INCOME`) ou despesa (`EXPENSE`) pode nascer pendente ou efetivada. O sistema atribui o UUID e preserva o histórico. Uma movimentação efetivada não pode ser excluída permanentemente. Ainda não há vínculo com uma conta.

| Método | Estado de origem aceito | Estado final |
| --- | --- | --- |
| `confirm()` | `PENDING` | `POSTED` |
| `cancel()` | `PENDING` | `CANCELLED` |
| `refund(...)` | `POSTED` ou `PARTIALLY_REFUNDED` de receita ou despesa | `PARTIALLY_REFUNDED` enquanto houver valor restante, depois `REFUNDED` |

### Cancelamento e estorno

Cancelar uma pendência remove seu efeito na projeção. Um estorno registra uma movimentação efetivada com data própria, na moeda original, vinculada por `originalTransactionId`. Uma despesa gera um crédito (`REFUND_CREDIT`) e uma receita gera um débito (`REFUND_DEBIT`). A soma dos estornos não pode ultrapassar o valor original. Um estorno não pode ser estornado novamente.

| Data | Evento | Efeito no saldo |
| --- | --- | ---: |
| 28/01 | Compra efetivada | − R$ 200 |
| 03/02 | Devolução integral recebida | + R$ 200 |

O extrato de janeiro preserva a saída e o de fevereiro mostra a devolução. Ao calcular saldos, incluir a movimentação original mesmo após um estorno e considerar cada devolução na respectiva data. O crédito de estorno não representa renda nova.

Registros antigos marcados como `REFUNDED` sem movimentação vinculada precisam de conferência antes de calcular saldos. O estado antigo, sozinho, não informa a data da devolução.

## Correções manuais e versões

Uma correção de valor, moeda, tipo, data ou descrição preserva o UUID do lançamento. O extrato usa a versão atual. Cada alteração efetiva gera uma cópia completa no histórico, com número sequencial e instante de gravação. Confirmar, cancelar e registrar um estorno também versionam o lançamento original.

A edição é permitida para receitas e despesas manuais pendentes ou efetivadas, antes do primeiro estorno. A aplicação compara a versão consultada com a atual ao salvar. Duas edições concorrentes da mesma versão produzem uma única correção.

Para registros anteriores ao versionamento, a versão 1 representa o estado disponível na implantação. Sua data de gravação é desconhecida.

## Decisões em aberto

- Como tratar um lançamento manual duplicado após a efetivação?
- Como registrar a data prevista e a data efetiva quando forem diferentes? Hoje a confirmação preserva a data informada.
- Como mostrar devoluções em relatórios por categoria?
- Como tratar tarifas e transferências entre moedas diferentes? Qual cotação usar para consolidar o patrimônio?
- Como identificar as duas partes de uma transferência e associar um lançamento manual ao registro importado correspondente?
- Como distinguir uma importação repetida de duas compras legítimas de mesmo valor e data?
