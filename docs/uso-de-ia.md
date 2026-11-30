# CampusGigs — Uso de IA no projeto


## 1. Ferramentas

| Ferramenta | Uso |
|---|---|
| **Claude Code**  | Sprint 2: planejamento, configuração de CI e Docker, coleta de métricas e rascunho de documentos |

<!-- Clóvis: se você usou outras ferramentas (ex.: ChatGPT, Copilot) na Sprint 0 ou 1, acrescente uma linha acima. -->

## 2. Onde a IA foi usada na Sprint 2

| Área | O que a IA fez | Itens |
|---|---|---|
| CI e qualidade | Configuração do ESLint e do Checkstyle, passos de lint no CI e o PR de demonstração de bloqueio | #24, #25, #26 (PRs #40–#43) |
| Containerização | Dockerfiles do backend e do frontend, `nginx.conf`, `docker-compose.yml` e o job `docker` do CI | #27, #28 (PRs #44, #45) |
| Métricas | Script `docs/scripts/dora.py`, coleta dos dados via API do GitHub e rascunho de `dora.md` e `vsm.md` | #33, #34 |
| Documentação | Acordo de processo (revisão 2), evidências, README, este arquivo e o rascunho da retrospectiva | #22, #35–#37 |

## 3. O que ficou com o integrante

- **Decisões de produto e de escopo.** Exemplo: reduzir o agendamento a PENDENTE → CONCLUÍDO para caber no prazo.
- **Configurações que só o dono do repositório pode fazer:**
  - ruleset de proteção da `main`;
  - campos Início e Fim do quadro;
  - ativação do auto-merge.
-Implementação das regras de negócios, do backend e frontend.
- **Revisão e merge de cada PR.** Todo código entrou na `main` por PR, com CI verde, e foi integrado pelo integrante.
- **Gravação e apresentação do vídeo.**

## 4. Como o resultado da IA foi verificado

1. **CI obrigatório:** nada entra na `main` sem lint, testes e build verdes, além do `docker compose up` desde o #45.
2. **TDD:** nos cartões de lógica, o teste foi escrito e visto **falhando** antes da implementação, como mostra a ordem dos commits `test:` e `feat:`.
3. **Teste manual de ponta a ponta:** o fluxo cadastro → anúncio → busca → agendamento → avaliação foi executado no navegador antes de abrir os PRs #46 e #47.
4. **Números com fonte:** as métricas DORA e os tempos do mapa de fluxo vêm de comandos `gh` e `git` documentados, que podem ser executados de novo.



## 5. Reflexão

Nesta sprint, a IA me ajudou principalmente a acelerar a parte de configuração dos processos (lint, CI, Docker e proteção da main), a documentação e a coleta das métricas DORA e do fluxo de valor. São tarefas que eu levaria bastante tempo pesquisando e configurando do zero. Com isso, fiquei mais livre para me concentrar nas decisões críticas do projeto: o que entrava ou não no escopo do MVP, como reduzir o agendamento para caber no prazo e quais regras de negócio o sistema precisava garantir. Por exemplo: só o prestador conclui um agendamento, só quem contratou avalia e cada serviço recebe uma única avaliação.

O principal cuidado foi revisar tudo com cuidado. Todo o código passou pelo CI e por testes, e cada PR foi lido e integrado por mim. Também percebi que a IA não resolveu o maior problema da sprint: o tempo que os PRs ficaram parados esperando a minha revisão e o meu merge, que é o gargalo mostrado no vsm.md.