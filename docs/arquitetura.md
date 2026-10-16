# Etapa 4 — Arquitetura

> **Fechada em 08/10/2026.** Next.js → API Spring Boot em três camadas, com login JWT → PostgreSQL.
> **Mudança em 16/10/2026:** o deploy saiu dos serviços gratuitos (Vercel, Render, Neon) e vai para uma **VPS montada do zero** (ponto 5).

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

## 5. Onde o app vai rodar

### Decisão atual (16/10/2026): VPS montada do zero, em duas fases

O servidor é montado do zero numa máquina virtual com Linux: tudo é instalado e configurado à mão. A meta principal do projeto é aprender, e montar o servidor faz parte do aprendizado.

| Fase | Onde | Para quê |
|------|------|----------|
| 1. Treino | VM no computador do autor | Errar, quebrar e refazer sem custo. Só o autor acessa. |
| 2. Produção | VM alugada na nuvem | Ligada 24 horas, com endereço público, para o casal usar. Repete o passo a passo da fase 1. |

Tudo numa máquina só:

| Peça | No servidor |
|------|-------------|
| Porta de entrada | Nginx (recebe tudo e repassa: `/api` → Spring Boot, o resto → Next.js) |
| Front-end | Next.js rodando com Node |
| Back-end | o `.jar` do Spring Boot, como serviço do Linux |
| Banco | PostgreSQL instalado na própria VM |

- **Cookie do login resolvido:** com o Nginx entregando front e API no mesmo endereço, os dois contam como o mesmo site. A pendência do cookie em `codigo.md` deixa de existir.
- **Sem o limite do plano grátis:** o back-end não dorme.
- **Custo novo:** manutenção própria (atualizações, firewall, backup do banco, HTTPS).
- **As duas regras de 08/10 continuam valendo** (abaixo). Foram feitas justamente para esta mudança.

**Em aberto (decidir na etapa 8):** qual programa de VM no computador (o Windows 11 Home não tem Hyper-V; o caminho natural é o VirtualBox), qual Linux, qual provedor da VM alugada (Oracle Cloud grátis, Hetzner, Contabo…), se terá domínio próprio e como entra o HTTPS.

**Por quê:** aprender a montar e manter um servidor de verdade, que era o objetivo do projeto ("do começo ao deploy"). Descartados: só a VM local (o app só funciona com o PC ligado, e a outra pessoa não acessaria) e só a VM alugada (errar custa mais e assusta).

### Decisão anterior (08/10/2026, substituída)

Cada peça num serviço gratuito: Vercel (Next.js), Render (Spring Boot), Neon (PostgreSQL). Limite: o back-end grátis dormia depois de uns 15 minutos sem uso. Já previa a mudança para VPS: o `.jar` e o Next.js rodam em qualquer máquina, e os dados vão com `pg_dump` / `pg_restore`.

**Regras para a mudança continuar fácil (valem até hoje):**
1. Endereços e senhas ficam em **variáveis de ambiente**, nunca no código.
2. Nada de recursos que só existem num serviço. Só Spring Boot, Next.js e PostgreSQL comuns.

---

## Resumo

```mermaid
flowchart LR
  Tela["Front-end<br/>Next.js"] -- "pedido + token JWT" --> C
  subgraph API["Back-end · Spring Boot"]
    C[Controller] --> S[Service] --> R[Repository]
  end
  R --> Banco[("PostgreSQL")]
```
