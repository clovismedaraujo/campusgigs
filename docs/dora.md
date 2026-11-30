# CampusGigs — Métricas DORA (Sprint 2)

> **Período:** 01/11/2026 a 30/11/2026, a Sprint 2 inteira. Para comparar, uso a Sprint 1 (14/09 a 16/10/2026).
> **Fonte:** o próprio repositório: PRs, commits e execuções do GitHub Actions.
> **Dados coletados em:** 30/11/2026, depois do merge do #47. Para atualizar, rode o script da seção 2.

## 1. O que conta como implantação

O CampusGigs não tem ambiente de produção hospedado. O artefato entregue é a `main`: qualquer pessoa sobe a versão atual com `docker compose up --build`, e o job `docker` do CI prova isso a cada PR. Por isso, seguindo o [acordo de processo](../acordo-de-processo.md) (seção 9):

| Termo | Definição no projeto |
|---|---|
| **Implantação** | Merge de um PR na `main` com o CI verde (`backend`, `frontend` e, desde o #45, `docker`) |
| **Falha de mudança** | Implantação que deixa o CI da `main` vermelho ou que exige um PR de correção (`fix:`) |
| **Recuperação** | Tempo do CI vermelho na `main` até o próximo CI verde na `main` |
| **Tempo de espera da mudança** | Do primeiro commit do PR (data de autoria) até o merge |

## 2. Método (reproduzível)

Todos os números vêm do script [`docs/scripts/dora.py`](scripts/dora.py). Ele precisa de um clone completo (sem `--depth`) e do `gh` autenticado. Na raiz do repositório:

```bash
python3 docs/scripts/dora.py --desde 2026-11-01 --ate 2026-11-30   # Sprint 2
python3 docs/scripts/dora.py --desde 2026-09-14 --ate 2026-10-16   # Sprint 1
```

O script faz três coisas:
1. Lista os PRs integrados na `main` com `gh pr list --state merged --base main --json number,title,createdAt,mergedAt,mergeCommit`.
2. Para cada merge, pega a data do commit mais antigo que o merge trouxe com `git log --format=%aI <merge>^1..<merge>^2`.
3. Lista as execuções do CI na `main` com `gh run list --branch main --event push --workflow ci.yml --json conclusion,createdAt,displayTitle`.

## 3. Resultados

### 3.1 Frequência de implantação

| Semana (início, segunda) | Implantações |
|---|---|
| 26/10 (inclui 01/11) | 0 |
| 02/11 | 0 |
| 09/11 | 0 |
| 16/11 | 4 (#39, #40, #41, #43) |
| 23/11 | 3 (#44, #45, #46) |
| 30/11 | 1 (#47) |

- **Sprint 2:** 8 implantações, concentradas em **5 dias** (16/11, 17/11, 27/11, 29/11 e 30/11). As duas primeiras semanas da sprint não tiveram nenhuma.
- **Sprint 1:** 3 implantações por PR (#18, #19 e #20), todas em 15 e 16/10, mais 1 push direto na `main` (`807be5c`, em 16/10), feito antes da proteção da branch.

### 3.2 Tempo de espera da mudança (primeiro commit → merge)

| PR | Mudança | Primeiro commit | Merge | Tempo |
|---|---|---|---|---|
| #39 | Licença e acordo de processo | 16/11 15:36 | 16/11 15:47 | 11 min |
| #40 | ESLint no CI | 17/11 13:39 | 17/11 13:55 | 16 min |
| #41 | Checkstyle no CI | 17/11 14:02 | 17/11 14:14 | 12 min |
| #43 | Evidências do CI | 17/11 14:17 | 17/11 14:19 | 2 min |
| #44 | Dockerfile do backend | 19/11 14:36 | 27/11 13:24 | **8,0 dias** |
| #45 | Frontend com nginx e compose completo | 27/11 13:25 | 27/11 13:37 | 12 min |
| #46 | Agendamento (backend e frontend) | 27/11 13:27 | 29/11 14:51 | **2,1 dias** |
| #47 | Avaliação (backend e frontend) | 29/11 14:47 | 30/11 00:04 | 9,3 h |

Horários no fuso de Brasília.

**Distribuição (n = 8):**

| Medida | Valor |
|---|---|
| Mínimo | 2 min |
| Q1 | 11 min |
| **Mediana** | **14 min** |
| Q3 | 39,4 h |
| Máximo | 8,0 dias |
| Média | 31,3 h |

A média de 31,3 h não representa o caso típico. Cinco dos oito PRs foram integrados em menos de 20 minutos, e três PRs (#44, #46 e #47) puxam a média para cima. Por isso a mediana é a medida usada aqui.

Na Sprint 1, os três PRs levaram 9, 5 e 14 min (mediana de 9 min).

### 3.3 Taxa de falha de mudança

| Período | Execuções do CI na `main` | Com falha | Taxa |
|---|---|---|---|
| Sprint 1 | 5 | 1 | **20%** |
| Sprint 2 | 8 | 0 | **0%** |

A única falha foi o commit `761152e`, que criou o workflow do CI em 15/10 com push direto na `main`. Ela veio do conflito de driver JDBC entre o H2 e o PostgreSQL, descrito na retrospectiva 01.

### 3.4 Tempo de recuperação

- **Sprint 1:** a `main` ficou vermelha às 19:51 de 15/10 e voltou a ficar verde com o merge do #18, às 20:58. A recuperação levou **1,1 h**.
- **Sprint 2:** não houve falha na `main`, então não há recuperação a medir.

O PR [#42](https://github.com/clovismedaraujo/campusgigs/pull/42) quebrou um teste de propósito. Ele foi **barrado antes do merge** e por isso não conta como falha de mudança. Veja [`evidencias/`](evidencias/README.md).

## 4. Interpretação

1. **O tempo de espera é curto quando o trabalho acontece, e o problema está entre um trabalho e outro.**
   - A mediana de 14 min mostra que os PRs são pequenos e o CI é rápido: entre 40 s e 1,5 min por execução.
   - O ponto fora da curva (#44, 8 dias) não foi desenvolvimento. Foi um PR verde **esperando o merge**, porque o responsável não voltou ao projeto entre 19/11 e 27/11.
   - Os outros dois pontos altos têm a mesma causa:
     - #46: o código ficou pronto em 27/11, mas o PR só foi aberto em 29/11, porque em 28/11 ninguém trabalhou no projeto.
     - #47: o PR ficou 9,2 h verde esperando o merge, das 14:54 de 29/11 até as 00:04 de 30/11.
   - Esse gargalo é analisado no [mapa do fluxo de valor](vsm.md).
2. **A proteção da `main` funcionou como portão de qualidade.**
   - A taxa de falha caiu de 20% para 0%.
   - Na Sprint 1 o CI foi criado com push direto na `main`, e a `main` quebrou.
   - Na Sprint 2 todo trabalho entrou por PR, com os checks obrigatórios. Uma mudança quebrada (#42) ficou bloqueada antes de chegar à `main`.
3. **Comparação com as faixas do relatório DORA:**
   - O tempo de espera típico (menos de 1 dia) estaria na faixa de elite.
   - A frequência (implantações em 5 dias da sprint) fica entre "semanal" e "mensal".
   - Com uma pessoa só e poucas semanas, essas faixas servem só como referência.

## 5. Limitações

- **Amostra pequena:** são 8 implantações na Sprint 2 e 3 na Sprint 1. Os quartis mudam muito com um único PR.
- **O primeiro commit não marca o início do trabalho.**
  - Os commits são feitos no fim de cada etapa, então "primeiro commit → merge" subestima o tempo real de desenvolvimento.
  - O #45 é o caso extremo. O trabalho foi feito em 19/11, mas ficou guardado localmente e só virou commit em 27/11, para respeitar o limite de WIP de 1 enquanto o #44 esperava o merge. Esse tempo de espera não aparece na métrica.
- **Implantação não é produção.** Com "merge na `main`" como implantação, a taxa de falha mede falhas detectadas pelo CI, e não falhas de usuários reais.
- **Falta o PR de documentação.** O PR desta documentação, integrado depois da coleta, entra ao rodar o script de novo.
