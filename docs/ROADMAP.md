# Cenoura Finance · Plano de desenvolvimento

O primeiro objetivo é acompanhar contas, movimentações e compromissos futuros em um só lugar. O sistema será de uso pessoal, com lançamentos manuais desde a primeira versão. A sincronização bancária virá depois e poderá coexistir com os registros manuais.

O backend usa Java 21, Quarkus, PostgreSQL e arquitetura hexagonal. As [regras de negócio](BUSINESS_RULES.md) registram o que já foi decidido e o que ainda precisa de discussão.

## Como trabalhamos

Antes de implementar cada funcionalidade, discutimos um exemplo financeiro, o comportamento esperado e as alternativas técnicas. Com a proposta aprovada, implementamos, testamos e atualizamos a documentação. A ordem abaixo é uma proposta e pode mudar com o uso do sistema.

## 1. Refatorar Transaction

- [x] Definir as regras de confirmação, cancelamento e [estorno entre meses](BUSINESS_RULES.md#cancelamento-e-estorno).
- [x] Cobrir as transições permitidas e proibidas com testes de domínio independentes do Quarkus e do banco.
- [x] Separar criação e reconstrução. Gerar o UUID uma única vez e preservar a identidade na leitura.
- [x] Manter a transação imutável e produzir uma nova versão a cada mudança de estado.
- [x] Manter o adaptador REST independente do PostgreSQL. Retornar DTOs também na listagem.
- [x] Tratar entradas inválidas, IDs inexistentes e conflitos de estado. Adicionar testes de API e lote com H2.
- [x] Atualizar o [contrato HTTP](api/transaction.md).

**Critério de conclusão.** Os testes demonstram as regras aprovadas e o contrato HTTP reproduz o comportamento da API, inclusive em caso de erro.

## 2. Cadastrar instituições e contas

- [ ] Definir os dados de abertura de uma conta, a moeda e a data de referência do saldo inicial.
- [ ] Associar cada lançamento à conta correspondente e planejar a migração de registros existentes.
- [ ] Conferir estornos antigos sem vínculo antes de incluir esses registros nos saldos.
- [ ] Calcular o saldo atual e o saldo projetado por conta e por moeda.

**Critério de conclusão.** Reproduzir o [exemplo de saldos](BUSINESS_RULES.md#saldos) e verificar que confirmar uma despesa prevista não a contabiliza duas vezes.

## 3. Registrar transferências próprias

- [ ] Representar origem e destino, preservando o vínculo entre as duas movimentações.
- [ ] Testar o impacto em cada extrato e nos totais consolidados.

**Critério de conclusão.** Uma transferência de R$ 1.000 sem tarifa entre contas em reais altera os dois saldos e mantém os totais de receitas e despesas.

## Próximas etapas propostas

| Etapa | Resultado esperado |
| --- | --- |
| 4. Categorias | Classificar lançamentos e consultar gastos por categoria. |
| 5. Cartões e faturas | Acompanhar compras, parcelas, fechamento e pagamento sem contar a despesa duas vezes. |
| 6. Planejamento | Registrar recorrências, orçamentos e metas financeiras. |
| 7. Integrações | Avaliar Pluggy e APIs diretas, importar dados sem duplicação e conciliar saldos. |

O frontend ainda não tem etapa definida. A evolução futura inclui acompanhamento de investimentos, patrimônio em múltiplas moedas e análises financeiras.
