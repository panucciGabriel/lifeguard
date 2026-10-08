# Etapa 4 — Arquitetura

## Pontos a decidir

1. As partes do app ✅
2. As camadas do back-end ✅
3. O banco de dados
4. O login
5. Onde o app vai rodar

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
