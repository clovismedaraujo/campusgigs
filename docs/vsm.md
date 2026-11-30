# CampusGigs — Mapa do Fluxo de Valor (Sprint 2)

> **Escopo:** o caminho de um item, da ideia registrada no quadro até estar na `main`, que é a nossa "produção" (veja a definição de implantação em [`dora.md`](dora.md)).
> **Dados coletados em:** 29/11 e 30/11/2026. Horários no fuso de Brasília.

## 1. O fluxo real

```mermaid
flowchart LR
    A["📋 Backlog<br/>issue criada no quadro"] -->|"⏳ espera<br/>até começar"| B["💻 Desenvolvimento<br/>branch, teste, código<br/>(local)"]
    B --> C["🔀 PR aberto<br/>Closes #N"]
    C --> D["⚙️ CI<br/>lint, testes, build,<br/>docker compose"]
    D -->|"⏳ espera<br/>revisão e merge"| E["✅ Merge na main<br/>(implantação)"]
    D -. "❌ CI vermelho<br/>(ex.: PR #42)" .-> B
```

| Etapa | Tipo | Como é medida | Fonte |
|---|---|---|---|
| Backlog → início | ⏳ Espera | Criação da issue até o primeiro commit do PR | `gh issue view N --json createdAt` e `git log --format=%aI` |
| Desenvolvimento | ⚙️ Processamento | **Estimativa:** até 1 h por cartão (limite superior) | Os commits são feitos no fim do trabalho, então o git não registra o início (veja a seção 5) |
| CI | ⚙️ Processamento | Início ao fim dos jobs do PR | `gh pr checks N` (started_at e completed_at) |
| Revisão e merge | ⏳ Espera | CI verde até o merge | `gh pr view N --json mergedAt` |

## 2. Tempos de quatro itens concluídos

Os quatro cartões foram criados em 16/11, por volta das 15:41, no planning da Sprint 2.

| Cartão | PR | Espera: backlog → 1º commit | Processamento: dev (estim.) | Processamento: CI | Espera: CI verde → merge | **Lead time** (issue → merge) | **Eficiência de fluxo** |
|---|---|---|---|---|---|---|---|
| #24 ESLint no CI | [#40](https://github.com/clovismedaraujo/campusgigs/pull/40) | 22,0 h | ≤ 1 h | 37 s | 15 min | **22,2 h** | **≤ 4,5%** |
| #25 Checkstyle no CI | [#41](https://github.com/clovismedaraujo/campusgigs/pull/41) | 22,4 h | ≤ 1 h | 53 s | 11 min | **22,6 h** | **≤ 4,5%** |
| #27 Dockerfile do backend | [#44](https://github.com/clovismedaraujo/campusgigs/pull/44) | 70,9 h (2,9 dias) | ≤ 1 h | 40 s | **190,8 h (7,9 dias)** | **261,7 h (10,9 dias)** | **≤ 0,4%** |
| #28 Frontend com nginx e compose | [#45](https://github.com/clovismedaraujo/campusgigs/pull/45) | 261,7 h (10,9 dias)¹ | ≤ 1 h | 71 s | 10 min | **261,9 h (10,9 dias)** | **≤ 0,4%** |
| **Total dos 4** | | **376,9 h** | ≤ 4 h | 3,4 min | **191,4 h** | **568,4 h** | **≤ 0,7%** |

¹ O código do #28 ficou pronto em 19/11, mas ficou guardado localmente (`git stash`) até 27/11. O limite de WIP de 1 impedia abrir o PR enquanto o #44 esperava o merge. Ou seja, cerca de 190 h da espera do #28 são consequência da espera do #44.

**Como os números foram calculados:**
- **Eficiência de fluxo** = (desenvolvimento + CI) ÷ lead time. Usei o limite superior do desenvolvimento (1 h), então os valores reais são **iguais ou menores**.
- **Lead time** = espera no backlog + desenvolvimento + CI + espera pelo merge. É medido da criação da issue até o merge.

Para conferir um dos números (#27):

```bash
gh issue view 27 --json createdAt           # 2026-11-16T18:41:15Z
gh pr view 44 --json createdAt,mergedAt     # 2026-11-19T17:36:18Z → 2026-11-27T16:24:35Z
gh pr checks 44                             # backend 40 s, frontend 16 s
```

## 3. Gargalo

**O gargalo é a etapa "PR verde esperando o merge".**

- O PR #44 ficou **190,8 h (7,9 dias)** com o CI verde, esperando só o merge. Ninguém estava trabalhando nele.
- Essa espera, somada às ~190 h que ela causou no #28 (o código parado no stash por causa do WIP), dá **~381 h de 568 h, ou 67% do lead time somado** dos quatro itens.
- O tempo de processamento é minúsculo em comparação. O CI dos quatro PRs somou 3,4 min, e o desenvolvimento ficou em no máximo 4 h.

**Por que acontece.** Numa equipe de uma pessoa, quem revisa e integra é a mesma pessoa que desenvolve. Quando ela não está trabalhando no projeto, o PR para. Não existe uma segunda pessoa para integrar, e o merge depende de lembrar de voltar ao GitHub.

Os PRs do MVP repetiram o padrão. O código do agendamento (#46) ficou pronto em 27/11, mas o PR só foi aberto em 29/11, porque em 28/11 ninguém trabalhou no projeto. O PR da avaliação (#47) ficou **9,2 h** verde esperando o merge, das 14:54 de 29/11 até as 00:04 de 30/11.

## 4. Melhoria recomendada (para próximas sprints)

A Sprint 2 é a última sprint do projeto, então esta melhoria **não foi aplicada**. Ela fica registrada como recomendação caso o projeto continue, com a linha de base medida nesta sprint para comparar o efeito.

| | |
|---|---|
| **Ação** | Ativar o **auto-merge** do GitHub (Settings → General → "Allow auto-merge"). A autorrevisão do diff acontece ao abrir o PR, e o auto-merge é ligado logo depois. Quando os checks obrigatórios (`backend`, `frontend` e `docker`) ficam verdes, o próprio GitHub faz o merge, sem esperar o responsável voltar |
| **Por que funciona** | Elimina a etapa de espera que é o gargalo, sem afrouxar a qualidade: a `main` continua protegida pelos mesmos checks obrigatórios |
| **Métrica-alvo** | Tempo **CI verde → merge** com mediana **≤ 15 min** e máximo **≤ 24 h** |
| **Linha de base (Sprint 2)** | A mediana dos quatro itens da seção 2 foi de 13 min, mas o máximo chegou a **190,8 h** (#44). O #47 esperou 9,2 h. A melhoria serve para tirar do lead time essa cauda de dias |
| **Como medir** | `gh pr view N --json mergedAt` comparado com `gh pr checks N` em cada PR, ou o tempo de espera da mudança no [`dora.md`](dora.md), cujo máximo deve cair para menos de 24 h |
| **Responsável** | Clóvis Araújo (`@clovismedaraujo`) |
| **Prazo** | Primeiro dia de uma próxima sprint, com verificação na retrospectiva seguinte |

## 5. Limitações

- **O tempo de desenvolvimento é estimado.** O git só registra quando o commit foi feito, que é no fim do trabalho, e não quando o trabalho começou. Os campos "Início" e "Fim" do quadro têm precisão de dia. Por isso usei o limite superior de 1 h por cartão. Mesmo que o desenvolvimento real tenha sido maior, por exemplo 4 h por cartão, a eficiência dos itens #27 e #28 continuaria abaixo de 2% e o gargalo seria o mesmo.
- **A amostra é pequena.** A tabela tem quatro itens de infraestrutura. Os itens do MVP (#46 e #47) aparecem só na seção 3, como confirmação do mesmo gargalo.
- **A espera no backlog é, em boa parte, ausência de trabalho no projeto**, e não fila de prioridade. Ela aparece aqui porque o lead time começa na criação da issue.
