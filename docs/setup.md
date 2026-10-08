# Etapa 5 — Setup

## Pontos a decidir

1. Como o repositório se organiza ✅
2. Criar o projeto Spring Boot
3. Preparar o banco no PostgreSQL
4. Ligar o back-end ao banco e ver a primeira resposta
5. Criar o projeto Next.js

## Ponto de partida (08/10/2026)

| Ferramenta | Situação |
|------------|----------|
| Java 25 | instalado |
| Node 24 / npm 11 | instalado |
| PostgreSQL 18 | instalado, rodando como serviço do Windows |
| Docker | instalado, não usado por enquanto |
| Maven | não instalado; o projeto usa o Maven Wrapper (`mvnw`) |

---

## 1. Organização do repositório (08/10/2026)

**Um repositório só, com uma pasta para cada parte:**

```
lifeguard/
├── README.md
├── docs/        ← visão, requisitos, modelo de dados, arquitetura, setup
├── backend/     ← Spring Boot
└── frontend/    ← Next.js
```

**Por quê:** tudo do LifeGuard num lugar só. Um commit pode mexer no back e no front juntos, e a documentação fica ao lado do código. O exemplo do IntelliJ (`src/Main.java`) foi removido. Descartados: dois repositórios (documentação separada do código, mudanças em dois lugares) e tudo misturado na raiz.
