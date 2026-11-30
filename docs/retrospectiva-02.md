# CampusGigs — Retrospectiva Final (Sprint 2)

- **Período:** 01/11 a 30/11/2026
- **Participante:** Clóvis Araújo (`@clovismedaraujo`), equipe de uma pessoa
- **Dados:** [`dora.md`](dora.md), [`vsm.md`](vsm.md), [`evidencias/`](evidencias/README.md), o quadro (Project #4) e o histórico de PRs

---

## 1. Verificação das ações da Retrospectiva 01

| # | Ação (retro 01) | Foi feita? | Como verifico (evidência) |
|---|---|---|---|
| 1 | Perfil `dev` (H2), `docker-compose.yml` e instruções no README, até 16/10 | **Parcialmente.** Feita em 16/10, mas com um defeito só encontrado na Sprint 2 | O perfil `dev` e a Opção A do README existem desde 16/10. Na Sprint 2, ao criar o Dockerfile, encontrei o `mvnw` **sem permissão de execução** no git: `./mvnw` falhava com "Permission denied" no Linux e no Mac. A correção entrou no PR [#44](https://github.com/clovismedaraujo/campusgigs/pull/44) (27/11). Desde o PR [#45](https://github.com/clovismedaraujo/campusgigs/pull/45), o job `docker` do CI prova a cada PR que `docker compose up` sobe o projeto do zero |
| 2 | Eliminar trabalho invisível: infraestrutura vira cartão e o **primeiro PR sai até 23/10** | **Metade.** Os cartões, sim. O prazo, não | **Cartões:** desde o planning de 16/11, todo trabalho é cartão, incluindo infraestrutura, CI e documentação: são as issues #21–#38, e a regra entrou no acordo (revisão 2). **Prazo:** o primeiro PR da Sprint 2 foi o [#39](https://github.com/clovismedaraujo/campusgigs/pull/39), em **16/11**, 24 dias depois do prazo. Não houve commits entre 17/10 e 15/11 (`git log --since=2026-10-17 --until=2026-11-15` vem vazio). **Recaída:** o código do #28 ficou pronto em 19/11, mas parado no `git stash` até 27/11, invisível no quadro e nos PRs ([`vsm.md`](vsm.md), seção 2) |
| 3 | Limpar os dados em `@AfterEach` na ordem das chaves estrangeiras em todo teste de integração novo | **Sim** | `BookingControllerTest` e `ReviewControllerTest` têm `cleanDatabase()`, que apaga avaliações → agendamentos → anúncios → categorias → usuários. Nenhum PR da Sprint 2 falhou com `DataIntegrityViolationException`, e todos os PRs integrados tiveram CI verde |

## 2. Evolução do processo: Sprint 1 → Sprint 2 (com dados)

| Indicador | Sprint 1 | Sprint 2 | Fonte |
|---|---|---|---|
| Implantações (merges na `main`) | 3 PRs + 1 push direto | **11** até 30/11 (#39–#41, #43–#49 e #51) | `dora.md` §3.1 |
| Pushes diretos na `main` | 1 (`807be5c`) e o próprio CI (`761152e`) | **0**: a `main` é protegida desde 16/11 | ruleset e `evidencias/` |
| Taxa de falha de mudança | 20% (1 de 5 execuções na `main`) | **0%** (0 de 11) | `dora.md` §3.3 |
| Tempo de recuperação | 1,1 h | não houve falha | `dora.md` §3.4 |
| Tempo de espera da mudança (mediana) | 9 min | 12 min, com máximo de **8 dias** (#44) | `dora.md` §3.2 |
| Lead time do cartão (issue → Done) | média de 29,7 dias (3 cartões) | 22 h (#24, #25) a 10,9 dias (#27, #28) | retro 01 §1.2 e `vsm.md` §2 |
| Cartões concluídos | 3 | **18** (#13 e #21–#37) | quadro |
| Lint no CI | não | **sim** (ESLint e Checkstyle) | PRs #40, #41 |
| Containerização | só o PostgreSQL | **db + backend + frontend**, testado no CI | PRs #44, #45 |
| Testes automatizados | 31 (backend) + 10 (frontend) | **39 + 19** | `mvn verify` e `npm test` |

**O que melhorou.**
- **Portão de qualidade:** a `main` protegida com checks obrigatórios levou a taxa de falha de 20% para 0%. Uma mudança quebrada de propósito ([#42](https://github.com/clovismedaraujo/campusgigs/pull/42)) foi barrada antes do merge.
- **Visibilidade:** todo o trabalho virou cartão, incluindo infraestrutura e documentação.
- **Tamanho dos PRs:** os PRs ficaram pequenos, e 5 de 6 foram integrados em menos de 20 min depois do primeiro commit.

**O que não melhorou.** O problema central da Sprint 1 se repetiu: **o trabalho ficou concentrado em poucos dias.**
- Na Sprint 1, os cartões esperaram cerca de 30 dias e foram feitos em 15 e 16/10.
- Na Sprint 2, as implantações aconteceram em só 5 dias (16, 17, 27, 29 e 30/11), e as semanas de 02/11 e 09/11 não tiveram nenhuma.
- O [mapa do fluxo de valor](vsm.md) mostra que **67% do lead time** dos itens medidos foi um PR verde esperando o merge, e não desenvolvimento.

## 3. Causa principal (5 porquês)

**Problema:** o trabalho da Sprint 2 se concentrou em 16–19/11 e 27–30/11. Os PRs ficaram dias verdes esperando o merge, e o fechamento ficou apertado.

1. **Por que o fechamento ficou apertado?** Porque, nas 4 semanas da sprint, só houve commits em **6 dias** (16, 17, 19, 27, 29 e 30/11), todos a partir de 16/11 (`git log --since=2026-11-01 --format=%ad --date=short | sort -u`).
2. **Por que houve tão poucos dias de trabalho?** Porque antes de executar foi preciso aprender os conceitos da sprint (CI, containerização, métricas DORA e mapa do fluxo de valor) para decidir como aplicá-los no projeto. Esse estudo não virou cartão nem commit, então não aparece no histórico como trabalho. É o mesmo padrão do Problema B da retrospectiva 01, em que o estudo de XP também ficou fora do quadro.
3. **Por que isso travou o fluxo, em vez de só deixá-lo mais lento?** Porque numa equipe de uma pessoa, quem desenvolve é quem revisa e integra. Sem essa pessoa, até um PR pronto e verde para (o #44 ficou 7,9 dias assim).
4. **Por que um PR parado travou o próximo item?** Porque o limite de WIP de 1 fez o #28, já pronto, ficar no `stash` em vez de virar PR. Assim a espera de um item virou espera do seguinte.
5. **Por que não havia nada para compensar a ausência?** Porque o acordo de processo não tem horário fixo de trabalho no projeto, e o merge dependia de lembrar de voltar ao GitHub. Nada no processo era automático depois do CI verde.

## 4. Uso de IA

O uso de IA está registrado em [`uso-de-ia.md`](uso-de-ia.md).

## 5. Ações (até três)

| # | Ação concreta e verificável | Responsável | Prazo | Como verificar |
|---|---|---|---|---|
| 1 | **Ativar o auto-merge** (Settings → General → Allow auto-merge) e ligá-lo em todo PR logo depois da autorrevisão do diff | Clóvis | Início de uma próxima sprint | Tempo CI verde → merge com **mediana ≤ 15 min e máximo ≤ 24 h** (`dora.md` e `vsm.md` recalculados) |
| 2 | **Reservar horários fixos no projeto:** três blocos de 1 h por semana na agenda, com pelo menos um PR integrado por bloco | Clóvis | A partir do próximo ciclo | Nenhuma semana com zero implantações (`dora.md` §3.1) e commits em todas as semanas |
| 3 | **Trabalho pronto vira PR no mesmo dia, sem `stash`.** O WIP passa a contar só "In Progress"; PRs esperando o auto-merge não bloqueiam o próximo cartão | Clóvis | Revisão 3 do acordo de processo | Nenhum PR com primeiro commit mais de 1 dia depois do código pronto, e zero itens parados fora do quadro |
