# Etapa 5 — Setup

## Pontos a decidir

1. Como o repositório se organiza ✅
2. Criar o projeto Spring Boot ✅
3. Preparar o banco no PostgreSQL ✅
4. Ligar o back-end ao banco e ver a primeira resposta ✅
5. Criar o projeto Next.js ✅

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

## 2. Projeto Spring Boot

### Ferramenta de build (08/10/2026)

**Maven**, com o Maven Wrapper (`mvnw`), então não precisa instalar nada. As bibliotecas ficam listadas no `backend/pom.xml`.

**Por quê:** é o mesmo do saas-fitness-backend, é previsível e é o que mais aparece em tutoriais e vagas. Descartado: Gradle (mais curto, mas com erros mais difíceis de entender no começo).

### Bibliotecas iniciais (08/10/2026)

**O mínimo para a primeira resposta:** Spring Web, Spring Data JPA e o driver do PostgreSQL. Java 25.

| Biblioteca | Para quê |
|------------|----------|
| Spring Web | Receber pedidos e responder (a API) |
| Spring Data JPA | Tabela do banco vira classe Java, sem SQL na mão |
| PostgreSQL Driver | Ligar o Java ao PostgreSQL |

**Por quê:** cada peça entra quando for usada, então um erro novo é fácil de rastrear. Spring Security e Validation entram junto com o login; Flyway fica para depois. Descartados por agora: começar já com Security (todas as rotas trancadas desde o primeiro teste) e com Flyway (mais uma coisa para aprender de uma vez).

### Nome do pacote (08/10/2026)

**`com.gabrielpanucci.lifeguard`** (Group `com.gabrielpanucci`, Artifact `lifeguard`).

**Por quê:** é um projeto pessoal e vai para o GitHub, então leva o nome do autor. Descartados: `br.com.lifeguard` (domínio que o app não tem) e `com.lifeguard` (domínio de outra pessoa).

### Projeto gerado (08/10/2026)

Gerado no [Spring Initializr](https://start.spring.io): Maven, Spring Boot 4.1.1, Java 25, Jar, Properties. Está em `backend/`. Compila com `./mvnw compile`.

> **Atenção:** o `JAVA_HOME` desta máquina aponta para o JDK 21. No terminal, o Maven usa esse JDK e dá o erro `release version 25 not supported`. Com o JDK 25 no `JAVA_HOME`, o projeto compila.
>
> **Decisão (08/10):** o `JAVA_HOME` continua no 21, porque o saas-fitness-backend (Boot 3.3.4 + Lombok) depende dele. No IntelliJ o LifeGuard usa o SDK 25 do projeto. No terminal, o JDK 25 vai só no comando:
> `JAVA_HOME="C:\Program Files\Java\jdk-25.0.4" ./mvnw compile`

Rodar o app ainda dá `Failed to configure a DataSource`. Isso é esperado, porque o banco vem no ponto 3.

## 3. Banco no PostgreSQL (09/10/2026)

**Banco `lifeguard` com usuário próprio `lifeguard`**, dono só desse banco.

```sql
CREATE USER lifeguard WITH PASSWORD '...';
CREATE DATABASE lifeguard OWNER lifeguard;
```

Criado pelo SQL Shell (psql), entrando como `postgres`. Conferido: o usuário `lifeguard` entra e consegue criar tabela. A senha **não fica no repositório**; o app vai ler a senha de uma variável de ambiente (ponto 4).

**Por quê:** se algo der errado no app, ele só alcança os próprios dados, e é o mesmo jeito que vai funcionar no Neon. Descartados: usar o `postgres` (administrador, enxerga todos os bancos) e PostgreSQL no Docker (mais uma ferramenta agora).

## 4. Back-end ligado ao banco (09/10/2026)

**Endereço, usuário e senha ficam em variáveis de ambiente do Windows** (do usuário): `DB_URL`, `DB_USERNAME` e `DB_PASSWORD`. O `application.properties` só lê essas variáveis:

```properties
spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
```

No Render, as mesmas três variáveis vão ser cadastradas no painel. Conferido: o app sobe, o pool de conexões abre (`HikariPool-1 - Start completed`, PostgreSQL 18.3) e o Tomcat responde na porta 8080.

> O IntelliJ e o terminal só enxergam variáveis novas depois de **fechados e abertos de novo**.

**Por quê:** a mesma regra no computador e no Render, e não existe arquivo com senha que possa vazar. Descartados: `application-local.properties` fora do Git (risco de ir para o GitHub por engano) e variáveis só na Run Configuration do IntelliJ (não funciona no terminal).

### Primeira resposta (09/10/2026)

**`GET /api/status` → `{"status":"ok"}`**, no `controller/StatusController.java`. Serve de teste de vida do app e o Render pode usar essa rota para saber se o back-end está no ar.

> **Lição:** o Spring só encontra classes **dentro do pacote do `LifeguardApplication`** (`com.gabrielpanucci.lifeguard`) ou abaixo dele. Na primeira tentativa o pacote `controller` foi criado direto em `java/`, e a rota deu Whitelabel Error Page (404).

**Por quê:** é a primeira classe Controller, mostrando a camada sozinha antes de Service e Repository. Descartados: Spring Actuator (sem código para aprender) e começar por `GET /api/lancamentos` (tudo de uma vez).

## 5. Projeto Next.js (09/10/2026)

**Next.js 16.4 com TypeScript e Tailwind CSS**, App Router, ESLint, sem pasta `src/` e alias `@/*`. É o mesmo jeito do dnp-performance-landing e da vitrine. Está em `frontend/`.

Gerado com:

```bash
npx create-next-app@16.4.0 frontend --ts --tailwind --eslint --app --no-src-dir --no-react-compiler --import-alias "@/*" --use-npm --disable-git
```

Conferido: `npm run build` passa. Para ver: `cd frontend` e `npm run dev`, depois abrir http://localhost:3000.

> `npm audit` aponta 5 alertas "high" no pacote `braces`, que vem com as ferramentas de desenvolvimento (ESLint). Não vai para o site publicado. `npm audit fix --force` quebraria versões, então fica para quando o Next atualizar.

**Por quê:** TypeScript avisa erro de tipo antes de rodar e pensa parecido com o Java. Tailwind já é conhecido dos outros projetos. Descartados: JavaScript puro, CSS Modules e shadcn/ui por agora (pode entrar depois, por cima do Tailwind).

---

**Etapa 5 fechada.**

