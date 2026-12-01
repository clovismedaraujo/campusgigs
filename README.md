# CampusGigs 🎓

Marketplace de serviços entre universitários — conecta estudantes da **UFRN** que precisam de pequenos serviços (aula particular/monitoria, revisão de texto, programação, design, carona universitária) a colegas que querem oferecê-los dentro do próprio campus, com vínculo institucional verificado.

Projeto desenvolvido para a disciplina **DIM0510 — Processos de Software** (UFRN).

---

## Equipe e Coorte

- **Nome da equipe:** Campus Gigs
- **Coorte de apresentação:** Coorte B (online)

| Nome | Matrícula | Usuário GitHub | Papel |
|---|---|---|---|
| Clóvis Luan Medeiros de Araújo | 20240015041 | [@clovismedaraujo](https://github.com/clovismedaraujo) | Product Owner / Desenvolvedor / Revisor |

---

## Documentação e Links Importantes

- **Proposta de Produto (Sprint 0):** [`docs/proposta.md`](docs/proposta.md)
- **Acordo de Processo (revisão 2, Sprint 2):** [`acordo-de-processo.md`](acordo-de-processo.md)
- **Retrospectiva da Sprint 1:** [`docs/retrospectiva-01.md`](docs/retrospectiva-01.md)
- **Retrospectiva final (Sprint 2):** [`docs/retrospectiva-02.md`](docs/retrospectiva-02.md)
- **Métricas DORA (Sprint 2):** [`docs/dora.md`](docs/dora.md), recalculáveis com [`docs/scripts/dora.py`](docs/scripts/dora.py)
- **Mapa do Fluxo de Valor (Sprint 2):** [`docs/vsm.md`](docs/vsm.md)
- **Evidências de CI e proteção da `main`:** [`docs/evidencias/`](docs/evidencias/README.md)
- **Uso de IA:** [`docs/uso-de-ia.md`](docs/uso-de-ia.md)
- **Quadro Kanban (GitHub Projects):** [Project #4](https://github.com/users/clovismedaraujo/projects/4)
- **Vídeo da Sprint 0 (5 min):** [Assistir no YouTube](https://youtu.be/ODNgp3iCyoM)
- **Vídeo da Sprint 1 (5 min):** https://youtu.be/Iey68kA-arU
- **Vídeo da Sprint 2 (5 min):** https://youtu.be/QKehYhl_lJg

---

## Stack Tecnológica

- **Backend:** Java 21 + Spring Boot 3.3.4 (Spring Web, Spring Data JPA, Bean Validation, Spring Security Crypto / BCrypt)
- **Banco de Dados:** PostgreSQL 16 (produção/CI) e H2 Database em memória (perfil `dev` e testes automatizados)
- **Frontend:** React 18 + Vite 5
- **Testes Automatizados:** JUnit 5 + MockMvc (Backend) e Vitest + React Testing Library (Frontend)
- **Qualidade e entrega:** Checkstyle e ESLint, GitHub Actions (jobs `backend`, `frontend` e `docker`, todos obrigatórios na `main`), Docker e Docker Compose (PostgreSQL + backend + frontend servido por nginx)

---

## MVP Entregue (Sprint 2)

O critério de pronto do MVP (`docs/proposta.md`) é: **cadastrar → publicar ou buscar um serviço → solicitar agendamento → avaliar**, de ponta a ponta, sem intervenção manual. Esse fluxo está completo.

| Funcionalidade | Endpoints | Sprint |
|---|---|---|
| Cadastro e login com e-mail institucional da UFRN e política de senha | `POST /api/users/register`, `POST /api/users/login` | 1 |
| Criar anúncio e buscar ou filtrar no mural | `POST /api/listings`, `GET /api/listings?category=&search=` | 1 |
| Solicitar agendamento, ver "Meus agendamentos" e o prestador concluir | `POST /api/bookings`, `GET /api/bookings?userId=`, `PATCH /api/bookings/{id}/complete` | 2 |
| Avaliar o prestador (nota de 1 a 5) e ver a média no mural | `POST /api/reviews` (média em `GET /api/listings`) | 2 |

Fora do escopo do MVP, como definido na proposta: pagamento no app, chat em tempo real, notificações e app nativo. Também ficaram fora a confirmação ou recusa de agendamento pelo prestador e a edição de anúncio (#15).

### Incremento Funcional da Sprint 1

1. **Cadastro e Autenticação Segura com E-mail Institucional da UFRN:**
   - Validação de domínios institucionais aprovados da UFRN (`@ufrn.edu.br`, `@escolar.ufrn.br`, `@ufrn.br`, `@imd.ufrn.br`, `@dca.ufrn.br`).
   - Política de complexidade de senha (mínimo de 8 caracteres, ao menos 1 letra maiúscula e 1 número) validada no frontend e no backend antes da encriptação com **BCrypt**.
   - Login de estudante verificado (`POST /api/users/login`).
2. **Publicação e Busca de Anúncios de Serviços (`#10`):**
   - Criação de anúncio pelo estudante prestador com validação de campos obrigatórios (**título**, **categoria**, **descrição**, **preço** e **disponibilidade**) via `POST /api/listings`.
   - Exibição imediata do anúncio publicado no **Mural de Busca** (`GET /api/listings`), com busca por palavras-chave e filtro por categoria.

---

## Como Executar o Projeto Localmente

### Caminho rápido: tudo com Docker (recomendado)

Só é preciso ter o **Docker** com o Docker Compose. A partir da raiz do repositório:

```bash
docker compose up --build
```

O primeiro build leva alguns minutos, por causa do download das dependências. Depois disso:

| Serviço | Endereço |
|---|---|
| Aplicação (frontend + API via nginx) | **http://localhost:3000** |
| API do backend | http://localhost:8080/api (status em `/api/health`) |
| PostgreSQL 16 | `localhost:5432` (usuário e senha `postgres`, banco `campusgigs`) |

Para parar, use `docker compose down`. Para apagar também os dados do banco, use `docker compose down -v`.

### Execução manual (sem Docker para a aplicação)

### Pré-requisitos
- **Java 21** (JDK 21)
- **Node.js 20+** e **npm**
- *(Opcional)* **Docker** (apenas se desejar rodar com PostgreSQL em vez do banco H2 em memória)

### 1. Subir o Backend (Spring Boot na porta `8080`)

#### Opção A — Execução rápida em memória (Perfil `dev` com H2, sem precisar instalar banco)
No terminal, a partir da raiz do repositório:

```bash
cd backend
./mvnw package -DskipTests
java -jar target/backend-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev
```
*(No Windows PowerShell, use `.\mvnw.cmd package -DskipTests`)*

#### Opção B — Execução com PostgreSQL via Docker
Caso prefira subir só o PostgreSQL na porta `5432`:

```bash
docker compose up -d db
cd backend
./mvnw package -DskipTests
java -jar target/backend-0.0.1-SNAPSHOT.jar
```

O backend ficará disponível em `http://localhost:8080/api` (você pode verificar o status em `http://localhost:8080/api/health`).

### 2. Subir o Frontend (React + Vite na porta `5173`)

Em outro terminal, a partir da raiz do repositório:

```bash
cd frontend
npm install
npm run dev
```

Acesse a aplicação no navegador em: **http://localhost:5173/**

---

## O Que Esperar (Roteiro de Teste Manual)

1. Abra **http://localhost:3000/** (Docker) ou **http://localhost:5173/** (execução manual) no navegador.
2. **Teste de bloqueio de domínio não autorizado:** Na aba **Criar conta**, tente cadastrar um e-mail comum (ex.: `aluno@gmail.com`). O sistema rejeitará o cadastro informando os domínios institucionais aceitos da UFRN.
3. **Teste da política de senha:** Digite uma senha fraca (ex.: `fraca123`) e observe o checklist visual indicar que falta letra maiúscula. Em seguida, informe uma senha forte (ex.: `Campus2026`).
4. **Concluir cadastro e acessar a plataforma:** Cadastre-se com um e-mail institucional da UFRN (ex.: `clovis@ufrn.edu.br`) e senha `Campus2026`. Você será autenticado e direcionado automaticamente ao painel principal do estudante.
5. **Criar anúncio de serviço (`#10`):** No formulário **Criar Anúncio de Serviço**:
   - Clique em **Publicar anúncio** com campos vazios para conferir a validação de campos obrigatórios.
   - Preencha **Título** (ex.: *Monitoria de Cálculo I*), **Categoria** (*Aula Particular / Monitoria*), **Descrição**, **Preço** (*40.00*) e **Disponibilidade** (*Seg e Qua à tarde*) e clique em **Publicar anúncio**.
6. **Conferir na busca:** Veja o anúncio recém-publicado aparecer imediatamente no **Mural do Campus (Serviços Disponíveis na Busca)** logo abaixo, podendo filtrá-lo por categoria ou termo de busca.
7. **Solicitar agendamento:** Clique em **Sair** e cadastre um **segundo** estudante (ex.: `beto@ufrn.edu.br`). No card do anúncio, informe **Data e horário** e clique em **Solicitar agendamento**. O pedido aparece em **Meus agendamentos** como **Pendente**. O formulário não aparece nos seus próprios anúncios.
8. **Concluir o serviço:** Saia e entre de novo com o primeiro estudante (o prestador). Em **Meus agendamentos**, clique em **Marcar como concluído**.
9. **Avaliar:** Entre de novo com o segundo estudante. No agendamento concluído, escolha a **Nota do serviço** e clique em **Enviar avaliação**. O card mostra "Sua avaliação: N ★" e o mural passa a exibir a média, por exemplo "★ 5.0 (1 avaliação)".

---

## Como Executar os Testes Automatizados

### Testes do Backend (JUnit 5 + MockMvc + Checkstyle — 39 testes)
```bash
cd backend
./mvnw verify   # Checkstyle + testes
```

### Testes do Frontend (ESLint + Vitest + Testing Library — 19 testes)
```bash
cd frontend
npm ci
npm run lint
npm test
```

---

## Licença

Distribuído sob a licença MIT. Veja [`LICENSE`](LICENSE).
