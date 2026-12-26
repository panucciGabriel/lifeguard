<img src="./assets/banner.svg" width="100%" alt="LifeGuard: painel financeiro para casais. Vamos conseguir alcançar os nossos objetivos?">

Painel financeiro para casais que responde uma pergunta: **"vamos conseguir alcançar os nossos objetivos?"**

É meu projeto de estudo de uma aplicação inteira, do planejamento ao deploy, com **Java 25**, **Spring Boot 4**, **PostgreSQL** e **Next.js 16**. **Em construção.**

## O que já funciona

- Criar conta, entrar e sair, da tela até o banco
- Página protegida: sem login, volta para a tela de entrada
- Tabelas de pessoa, grupo e categoria, criadas pelo Flyway

## Como o login funciona

```mermaid
sequenceDiagram
  participant T as Tela (Next.js)
  participant A as API (Spring Boot)
  participant B as PostgreSQL
  T->>A: e-mail e senha
  A->>B: busca a pessoa pelo e-mail
  B-->>A: hash da senha
  A->>A: BCrypt compara a senha com o hash
  A-->>T: cookie httpOnly com o token
  T->>A: próximos pedidos levam o cookie sozinhos
```

- **A senha nunca é guardada**, só o hash BCrypt.
- **O token fica em cookie `httpOnly`**, que o JavaScript da página não consegue ler.
- **E-mail inexistente e senha errada dão a mesma resposta**, para não revelar quem tem conta.

## Como rodar

Você precisa de Java 25, Node.js e um banco PostgreSQL vazio. Defina estas variáveis de ambiente:

| Variável | Exemplo |
| :--- | :--- |
| `DB_URL` | `jdbc:postgresql://localhost:5432/lifeguard` |
| `DB_USERNAME` | usuário do banco |
| `DB_PASSWORD` | senha do banco |
| `JWT_SECRET` | texto aleatório com 32 caracteres ou mais |

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Em outro terminal:

```powershell
cd frontend
npm ci
npm run dev
```

Abra `http://localhost:3000/cadastro`.

## Etapas

| # | Etapa | Status | Documento |
| :--- | :--- | :--- | :--- |
| 1 | Visão | ✅ fechada | [visao.md](docs/visao.md) |
| 2 | Requisitos | ✅ fechada | [requisitos.md](docs/requisitos.md) |
| 3 | Modelagem de dados | ✅ fechada | [modelo-de-dados.md](docs/modelo-de-dados.md) |
| 4 | Arquitetura | ✅ fechada | [arquitetura.md](docs/arquitetura.md) |
| 5 | Setup | ✅ fechada | [setup.md](docs/setup.md) |
| 6 | Código | 🔄 em andamento | [codigo.md](docs/codigo.md) |
| 7 | Testes | ⏳ | |
| 8 | Deploy | 🔄 servidor de treino pronto | [deploy.md](docs/deploy.md) |

## Uso de IA

Uso o Claude como tutor neste projeto: ele explica com exemplos, revisa, testa e redige a documentação em `docs/`. **O código sou eu que escrevo**, desde 13/10/2026 sem exceção. De antes disso, são dele as primeiras versões do `SenhaConfig`, do `CorsConfig` e do `TokenConfig`, e as dependências do token.

---

Feito por **[Gabriel Panucci](https://github.com/panucciGabriel)** · [LinkedIn](https://www.linkedin.com/in/gabriel-panucci)
