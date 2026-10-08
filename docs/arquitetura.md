# Etapa 4 — Arquitetura

> **Fechada em 08/10/2026.** Next.js (Vercel) → API Spring Boot em três camadas, com login JWT (Render) → PostgreSQL (Neon).

## Pontos a decidir

1. As partes do app ✅
2. As camadas do back-end ✅
3. O banco de dados ✅
4. O login ✅
5. Onde o app vai rodar ✅

---

## 1. As partes do app (08/10/2026)

**Duas partes**, conversando pela internet:

| Parte | Tecnologia | O que faz |
|-------|------------|-----------|
| **Back-end (API)** | Java + Spring Boot | Guarda os dados e aplica as regras: visibilidade, resumo "meu" e "nosso", progresso dos objetivos. |
| **Front-end** | Next.js | Mostra as telas e pede os dados para a API. |

```mermaid
flowchart LR
  Tela[Front-end<br/>Next.js] -- pede / envia dados --> API[Back-end<br/>Spring Boot]
  API --> Banco[(Banco de dados)]
```

**Por quê:** treina o Java da faculdade e o Next.js da DNP. As regras ficam num lugar só, e o agente de IA da V3 pode usar a mesma API.

## 2. As camadas do back-end (08/10/2026)

**Três camadas**, uma tarefa para cada:

| Camada | Tarefa | Exemplo: "mercado, R$ 25, visível" |
|--------|--------|------------------------------------|
| `Controller` | Recebe o pedido da tela e devolve a resposta. | "chegou um lançamento de R$ 25" |
| `Service` | Aplica as regras de negócio. | valor positivo? categoria dela ou do grupo? visibilidade? |
| `Repository` | Salva e busca no banco. | "salvo" |

```
Tela → LancamentoController → LancamentoService → LancamentoRepository → Banco
```

**Por quê:** é o padrão do Spring Boot. As regras ficam num lugar só (`Service`), e o agente de IA da V3 usa as mesmas regras sem copiar código. Descartadas: tudo no `Controller` (regras espalhadas e repetidas) e arquitetura hexagonal (5–6 arquivos por funcionalidade, cerimônia demais para o MVP).

## 3. O banco de dados (08/10/2026)

**PostgreSQL** para o app. As 7 tabelas da etapa 3 vivem nele.

- Valores em dinheiro usam `numeric`, que guarda o valor exato (R$ 0,10 + R$ 0,20 = R$ 0,30). No Java, `BigDecimal`.
- **H2** (banco dentro do app) fica só para os testes, na etapa 7.

**Por quê:** gratuito, muito usado em vaga Java e com hospedagem grátis (Neon, Supabase) para o deploy. Descartados: MySQL (funciona, mas aparece menos em hospedagem grátis e em projeto Spring novo) e H2 como banco principal (não serve para guardar dados de verdade).

## 4. O login (08/10/2026)

**Token (JWT)** com Spring Security.

1. A pessoa manda e-mail e senha.
2. O back-end compara a senha com o `senha_hash` (BCrypt, decidido em 30/09).
3. Se acertar, devolve um token assinado ("esta é a Ana, vale até amanhã").
4. O Next.js manda o token em todo pedido. O back-end confere a assinatura e sabe quem é, sem perguntar a senha de novo.

**Por quê:** combina com front e back separados (ponto 1), é o que o saas-fitness usa e aparece muito em vaga Spring. Descartados: sessão (dá mais trabalho com front e back separados) e login de terceiros (ensina pouco, cria dependência e deixa a `senha_hash` sem uso).

## 5. Onde o app vai rodar (08/10/2026)

**Cada peça num serviço gratuito.** A configuração de verdade fica para a etapa 8 (deploy). Até lá, tudo roda no computador do Gabriel.

| Peça | Serviço |
|------|---------|
| Front-end (Next.js) | Vercel |
| Back-end (Spring Boot) | Render |
| Banco (PostgreSQL) | Neon |

- **Limite conhecido:** no plano grátis o back-end dorme depois de uns 15 minutos sem uso, e o primeiro acesso demora cerca de 1 minuto.
- **Dá para mudar para um servidor próprio (VPS) depois:** o `.jar` do Spring Boot e o Next.js rodam em qualquer máquina, e os dados vão com `pg_dump` / `pg_restore`.

**Regras para a mudança continuar fácil:**
1. Endereços e senhas ficam em **variáveis de ambiente**, nunca no código.
2. Nada de recursos que só existem num serviço (funções especiais da Vercel, branches do Neon). Só Spring Boot, Next.js e PostgreSQL comuns.

**Por quê:** custo zero e acesso pelo celular de qualquer lugar. Descartados por agora: VPS (custo mensal e manutenção) e só local (a outra pessoa não conseguiria usar).

---

## Resumo

```mermaid
flowchart LR
  Tela["Front-end<br/>Next.js · Vercel"] -- "pedido + token JWT" --> C
  subgraph API["Back-end · Spring Boot · Render"]
    C[Controller] --> S[Service] --> R[Repository]
  end
  R --> Banco[("PostgreSQL · Neon")]
```
