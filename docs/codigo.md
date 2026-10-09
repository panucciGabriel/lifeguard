# Etapa 6 — Código

## Ordem (09/10/2026)

**Uma história de cada vez, de ponta a ponta:** tabela → Repository → Service → Controller → tela no Next.js. A próxima história só começa quando a anterior funciona no navegador.

**Por quê:** as três camadas trabalham juntas desde a primeira história, e cada uma termina com algo usável. A história 1 vem primeiro porque todas as outras precisam saber quem está usando o app. Descartados: uma camada de cada vez (semanas sem nada na tela, e um erro de desenho só apareceria no fim) e começar pelos lançamentos sem login (o login entraria depois por baixo de tudo).

| # | História | Status |
|---|----------|--------|
| 1 | Criar conta e entrar | 🔄 em andamento |
| 2 | Criar grupo e convidar | ⏳ |
| 3 | Registrar entrada/saída | ⏳ |
| 4 | Resumo do mês ("meu" e "nosso") | ⏳ |
| 5 | Criar objetivo | ⏳ |
| 6 | Aporte e progresso em % | ⏳ |

---

## História 1 — Criar conta e entrar

### Quem cria as tabelas (09/10/2026)

**Flyway, com arquivos SQL escritos à mão** em `backend/src/main/resources/db/migration/` (`V1__...sql`, `V2__...sql`...). Cada arquivo roda uma vez só, em qualquer banco (local e Neon), e o Flyway anota o que já rodou na tabela `flyway_schema_history`. O JPA só confere se as classes batem com as tabelas (`spring.jpa.hibernate.ddl-auto=validate`).

> **Regra:** um arquivo `V` que já rodou **nunca é editado**. Para mudar uma tabela, cria-se um arquivo novo (`V2__...`).

**Por quê:** o modelo da etapa 3 vira SQL quase linha por linha, o banco do computador e o do Neon ficam iguais, e cada mudança no banco fica no Git. Descartados: JPA criando as tabelas (`ddl-auto=update`, inseguro no Neon) e JPA agora + Flyway antes do deploy (o SQL de tudo de uma vez no fim).
