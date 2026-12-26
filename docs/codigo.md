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

### Tabela `pessoa` (09/10/2026)

Em `V1__criar_tabela_pessoa.sql`:

```sql
CREATE TABLE pessoa (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    senha_hash VARCHAR(60) NOT NULL
);
```

Aplicada pelo Flyway (versão 1). O banco criou sozinho a PK (`pessoa_pkey`) e a regra de e-mail único (`pessoa_email_key`).

- **Cada linha é uma coluna inteira:** `nome TIPO REGRAS`, e as regras ficam lado a lado (`NOT NULL UNIQUE`).
- **`senha_hash`, não `senha`,** como no modelo: a coluna guarda o hash BCrypt, que tem sempre 60 caracteres.

### Classe `Pessoa` (09/10/2026)

Em `model/Pessoa.java`.

- **Pacote `model`:** classes que espelham tabelas, ao lado de `controller`.
- **Tradução SQL → Java:** `BIGINT` → `Long`, `VARCHAR` → `String`, `senha_hash` → `senhaHash` (o Spring liga os nomes sozinho).
- `NOT NULL` e `UNIQUE` não se repetem na classe: o banco já garante.
- Construtor vazio `protected`, porque o JPA precisa dele para montar o objeto quando lê do banco.
- Conferido: com `ddl-auto=validate`, o app liga, ou seja, a classe bate com a tabela.
- **Construtor com `nome`, `email` e `senhaHash`, sem `id`** (o banco gera) e **getters para os quatro**. **Sem setters:** nada muda depois da criação ainda; um setter entra quando uma história pedir.

### `PessoaRepository` (09/10/2026)

```java
public interface PessoaRepository extends JpaRepository<Pessoa, Long> {
    Optional<Pessoa> findByEmail(String email);   // login
    boolean existsByEmail(String email);          // cadastro
}
```

- **Interface, não classe:** o Spring escreve a implementação. `JpaRepository<Pessoa, Long>` já traz `save`, `findById`, `findAll` e `delete`.
- **O nome do método vira a consulta:** `findByEmail` → `SELECT ... WHERE email = ?`.
- `Optional` porque o login pode não achar ninguém.
- Conferido: o app liga e encontra 1 repositório JPA.

### BCrypt sem o Security completo (09/10/2026)

**Só a peça do hash:** `spring-security-crypto` (7.1.1, versão controlada pelo Spring Boot). O BCrypt fica num lugar só, `config/SenhaConfig.java`, como um `PasswordEncoder`: o cadastro usa para gerar o hash e o login vai usar para conferir. As rotas continuam abertas; o Spring Security completo entra no login.

**Por quê:** cada peça entra quando é usada, e um erro no cadastro é do código do cadastro, não de um `403` do Security. O Security completo já traz essa mesma peça, então nada se perde. Descartados: Security completo agora e SHA-256 na mão (rápido demais para senha).

### `PessoaService` (09/10/2026)

- `@Service` com duas dependências `private final`, `PessoaRepository` e `PasswordEncoder`, recebidas pelo mesmo construtor (injeção de dependência).
- `cadastrar(nome, email, senha)`: se `existsByEmail`, lança `IllegalArgumentException("E-mail já cadastrado")`; gera `senhaHash` com `passwordEncoder.encode`; cria a `Pessoa` e chama `save`. A senha pura nunca vai para o banco.
- **Interface no construtor:** a primeira versão pedia `BCryptPasswordEncoder`. O bean do `SenhaConfig` está declarado como `PasswordEncoder` (a interface), o Spring procura pelo tipo declarado e o app não ligou (`required a bean of type BCryptPasswordEncoder`). **Lição:** peça a interface; a classe concreta fica só no `SenhaConfig`.
- Conferido: o app liga.

### Rota de cadastro: entrada e saída com `record` (09/10/2026)

**Decisão:** `POST /api/pessoas` recebe um `CadastroRequest(nome, email, senha)` e devolve um `PessoaResponse(id, nome, email)`, os dois em `dto/`.

**Por quê:** a resposta tem só o que foi escolhido para aparecer, e o `senhaHash` nunca sai do servidor. A classe do banco (`Pessoa`) e o formato da API ficam separados: um campo novo na tabela não vaza sozinho. Descartados: saída em `Map` (JSON montado na mão a cada rota) e `Pessoa` direto com `@JsonIgnore` (a entidade vira o formato da API).

### `PessoaController` (09/10/2026)

- `POST /api/pessoas` com `@RequestBody CadastroRequest`, resposta `201` com `PessoaResponse` (sem senha).
- Testado de verdade: o cadastro devolve `201` com `id`, `nome` e `email`, e o banco guarda um hash BCrypt de 60 caracteres (`$2a$10$...`), nunca a senha.
- E-mail repetido: resolvido em 10/10 (seção abaixo).
- Ajustes (10/10): o método do controller passou a se chamar `cadastrar` e a resposta usa os dados salvos (`pessoa.getNome()`), não os do pedido.

### E-mail repetido → 409: exceção própria + tratador central (10/10/2026)

**Decisão:** o service lança `EmailJaCadastradoException` (pacote `exception`), e uma classe com `@RestControllerAdvice` a transforma em `409 Conflict` com a mensagem.

**Por quê:** um lugar só para os erros da API inteira; o próximo erro (senha errada no login) entra lá também. A exceção própria evita que qualquer `IllegalArgumentException` de um bug vire um 409 com mensagem errada. Descartados: `try/catch` em cada controller e `ResponseStatusException` no service (o service passaria a saber de HTTP).

Em `exception/EmailJaCadastradoException.java` e `exception/TratadorDeErros.java`. **Atenção:** `@ResponseStatus` sem o código usa o padrão, que é 500; por isso o `HttpStatus.CONFLICT`. O `@ExceptionHandler` sem parênteses funciona (o Spring olha o parâmetro do método).

Testado: o 1º cadastro dá `201`; o mesmo e-mail de novo dá `409` com `{"erro":"E-mail já cadastrado"}`. **Cadastro (back-end) pronto.** Próximo, pela ordem tabela → Repository → Service → Controller → tela: a tela de cadastro no front.

### Front chama a API: CORS liberado no back-end (10/10/2026)

**Decisão:** `config/CorsConfig.java` (escrito pelo Claude) libera `/api/**` para um único endereço, o do front. Esse endereço vem de `app.frontend-url=${FRONTEND_URL:http://localhost:3000}`: no computador vale `localhost:3000`; no Render, cadastrar `FRONTEND_URL` com o endereço da Vercel. O front lê o endereço da API de `NEXT_PUBLIC_API_URL`, em `frontend/.env.local` (fora do Git; na Vercel, cadastrar no painel).

**Por quê:** é o jeito padrão e funciona igual em qualquer hospedagem; o front chama a API direto, e um erro do back aparece como erro do back. Descartados: *rewrite* do Next (duas viagens, erro confuso quando o Render hiberna) e Server Action (conceito novo agora, complica o login com token).

Conferido: pedido vindo de `localhost:3000` recebe `Access-Control-Allow-Origin`; de outro endereço, `403`.

### Cadastro simultâneo → 409 também (12/10/2026)

**Problema:** no teste da tela, um clique duplo mandou dois pedidos juntos. Os dois passavam pelo `existsByEmail` antes de qualquer um salvar; o segundo esbarrava no `UNIQUE` do banco e voltava `500`.

**Decisão:** as duas pontas. No back-end, o `TratadorDeErros` também pega `DataIntegrityViolationException` e devolve `409` com o texto fixo "E-mail já cadastrado" (a mensagem original do banco é técnica e não vai para o usuário). No front, o botão fica desativado enquanto o pedido está em andamento.

**Por quê:** a regra é do back-end, então ele precisa responder certo mesmo com pedidos simultâneos vindos de qualquer lugar; o botão desativado é cortesia da tela. **Cuidado:** esse erro do banco vale para qualquer regra quebrada; hoje a única regra de "não repetir" na tabela `pessoa` é a do e-mail. Se surgir outra, rever.

Testado: 3 rodadas de 3 pedidos simultâneos, cada uma com um `201` e dois `409`. Próximo: o estado `enviando` na tela.

Front (12/10): estado `enviando` em `app/cadastro/page.tsx`; o botão fica `disabled` e mostra "Cadastrando..." enquanto o pedido está em andamento. Testado no navegador: clique duplo manda um só `POST` (`201`), e o botão volta ao normal depois. **Tela de cadastro pronta.** Pendente: se a API estiver desligada, o `fetch` dá erro e o botão fica travado; tratar num passo separado.

### Login: em degraus (12/10/2026)

**Decisão:** o login (JWT com Spring Security, decidido em `arquitetura.md`) entra em quatro degraus, cada um testável:

1. `POST /api/login` confere e-mail e senha e responde `200` ou `401`, ainda sem token (Service + Controller, como o cadastro).
2. A mesma rota passa a devolver o token.
3. O Spring Security entra e exige o token nas rotas.
4. A tela de login no front.

**Por quê:** o degrau 1 só usa o que já existe (`findByEmail`, `PasswordEncoder`, `TratadorDeErros`); as peças novas (token, Security) entram uma de cada vez, e um erro aponta para a peça certa. Descartados: tudo de uma vez no back-end (difícil saber qual peça falhou) e a tela primeiro (sem back-end para conversar).

### Login, degrau 1: `POST /api/login` → `200` ou `401` (12/10/2026)

As peças: `exception/CredenciaisInvalidasException` ("E-mail ou senha incorretos") + método no `TratadorDeErros` com `401 Unauthorized`; `PessoaService.entrar` (`findByEmail(...).orElseThrow(...)` e `passwordEncoder.matches(senha, pessoa.getSenhaHash())`); `dto/LoginRequest` (`email`, `senha`); `controller/LoginController`, sem `@ResponseStatus` (sucesso é `200`).

- **Mesma mensagem** para e-mail inexistente e senha errada, para a API não revelar quem tem conta.
- **Cuidado:** a 1ª versão do controller devolvia o próprio `LoginRequest`, ou seja, a senha voltava na resposta. Corrigido para `PessoaResponse`.

Testado: senha certa → `200` com `id`, `nome`, `email`; senha errada → `401`; e-mail inexistente → `401`, os dois com `{"erro":"E-mail ou senha incorretos"}`. Próximo: degrau 2, a rota devolve o token.

### Login, degrau 2: biblioteca do token (12/10/2026)

**Decisão:** a do próprio Spring. Agora entra só a peça que gera e lê o token, `spring-security-oauth2-jose` (versão controlada pelo Spring Boot), como foi com o `spring-security-crypto`: as rotas continuam abertas. No degrau 3 entra o `spring-boot-starter-oauth2-resource-server`, que já sabe conferir o token sozinho.

`config/TokenConfig.java` (escrito pelo Claude): a chave HMAC-SHA256 vem de `app.jwt-secret=${JWT_SECRET}`, variável de ambiente do Windows (do usuário) com 64 caracteres aleatórios; no Render, cadastrar `JWT_SECRET` com outro valor. Bean `JwtEncoder` para o login assinar o token. O IntelliJ só enxerga a variável nova depois de fechado e aberto de novo.

**Por quê:** no degrau 3, o Security confere o token com uma configuração curta, sem filtro escrito à mão (menos código de segurança onde um erro passa despercebido). Descartado: jjwt, a do saas-fitness-backend (exige filtro próprio no degrau 3).

Conferido: a API liga, `/api/status` dá `200` e `/api/login` continua respondendo (nenhuma rota trancada).

### Login, degrau 2: a rota devolve o token (12–13/10/2026)

As peças: `service/TokenService.java` (`gerar(Pessoa)`: `subject` = id da pessoa, `issuedAt` e `expiresAt` = 24 horas, cabeçalho `HS256`), `dto/LoginResponse` (`token` + `PessoaResponse`) e o `LoginController` montando a resposta.

Testado: login certo → `200` com `{"token":"eyJ...","pessoa":{...}}`; o token tem 3 partes, cabeçalho `{"alg":"HS256"}` e dados `{"sub":"20","iat":...,"exp":...}` com 24 horas de diferença. Senha errada continua `401`. **Degrau 2 pronto.** Próximo: degrau 3, o Spring Security exige o token.

### Login, degrau 3: o Spring Security exige o token (13/10/2026)

**Quem escreve o código:** desde 13/10, o autor escreve toda linha, inclusive config, `pom.xml` e `application.properties`. O `SenhaConfig`, o `CorsConfig`, o `TokenConfig` e as dependências do token são de antes dessa regra e foram escritos pelo Claude.

O que mudou:
- `pom.xml`: `spring-security-oauth2-jose` trocado por `spring-boot-starter-security-oauth2-resource-server` (nome do Boot 4).
- `config/SecurityConfig.java`: CSRF desligado (token no cabeçalho, não cookie), CORS do `CorsConfig` respeitado, sem sessão (`STATELESS`); abertas só `POST /api/pessoas`, `POST /api/login` e `GET /api/status`; o resto exige token JWT (`Authorization: Bearer ...`). Bean `JwtDecoder` com a mesma `chaveDoToken` do `JwtEncoder`.
- `PessoaService.buscarPorId` (`findById` herdado do `JpaRepository`; pessoa sumida → `401`).
- `controller/EuController.java`: `GET /api/eu` lê o id do token (`@AuthenticationPrincipal Jwt`, `Long.valueOf(token.getSubject())`) e devolve a pessoa.

Testado: cadastro `201` e login `200` sem token; `/api/eu` sem token `401`, com token adulterado `401`, com o token do login `200` com os dados da pessoa. Pré-requisição CORS do front no login: `200`. **Login no back-end pronto.** Próximo: degrau 4, a tela de login.

### Login, degrau 4: onde o front guarda o token (13/10/2026)

**Decisão:** **cookie `httpOnly`** criado pelo back-end no login. Nenhum script do navegador lê o token; o navegador manda o cookie sozinho em cada pedido à API.

Consequências, em passos:
1. Login cria o cookie `token` (`HttpOnly`, `Secure`, `SameSite=Lax`, 24 horas) e para de devolver o token no corpo (senão um script ainda poderia lê-lo).
2. O Security lê o token do cookie, não do cabeçalho `Authorization`.
3. CORS com `allowCredentials(true)`, para o navegador aceitar e mandar o cookie.
4. `POST /api/logout` apaga o cookie (o front não consegue, justamente por ser `httpOnly`).
5. Tela de login no front com `fetch(..., { credentials: "include" })`.

**CSRF:** com cookie, outro site poderia tentar disparar pedidos usando o cookie da pessoa. A proteção principal é o `SameSite=Lax` (o navegador não manda o cookie em `POST`/`PUT`/`DELETE` vindos de outro site) somado ao CORS restrito. Token CSRF do Spring fica como camada extra, se necessário.

**Pendência para o deploy:** Vercel (`*.vercel.app`) e Render (`*.onrender.com`) são sites diferentes, e navegadores como o Safari bloqueiam cookie entre sites diferentes. Para o cookie funcionar em produção, front e API precisam estar no **mesmo site**: domínio próprio com subdomínios (`lifeguard.com.br` e `api.lifeguard.com.br`) ou o front repassando os pedidos da API (*rewrite* do Next). Decidir na etapa de deploy. No computador não há problema: `localhost:3000` e `localhost:8080` contam como o mesmo site.

> **Resolvida em 16/10/2026:** o deploy vai para uma VPS própria, com o Nginx entregando front e API no mesmo endereço. Front e API passam a ser o mesmo site, sem domínio extra nem *rewrite*. Ver `arquitetura.md`, ponto 5.

Descartados: `localStorage` (um script malicioso leria o token) e só memória (F5 desloga).

**Passo 1 pronto (16/10/2026):** `LoginController.entrar` recebe `HttpServletResponse resposta`, monta `ResponseCookie.from("token", token)` com `httpOnly(true)`, `path("/")`, `secure(true)`, `sameSite("Lax")` e `maxAge(Duration.ofHours(24))`, e o põe na resposta com `resposta.addHeader("Set-Cookie", cookie.toString())`. O retorno voltou a ser `PessoaResponse` (só `id`, `nome`, `email`); `dto/LoginResponse.java` foi apagado.

Testado: cadastro `201`; login certo `200` com `Set-Cookie: token=...; Path=/; Max-Age=86400; Expires=...; Secure; HttpOnly; SameSite=Lax` e corpo sem token; senha errada `401`.

**Passo 2 pronto (16/10/2026):** `SecurityConfig` ganhou o `@Bean BearerTokenResolver lerTokenDoCookie()`, uma lambda que recebe o `pedido`, procura o cookie com `WebUtils.getCookie(pedido, "token")` e devolve `null` se não houver ou `cookiePedido.getValue()` se houver. Por ser um `@Bean`, o Spring Security 7.1 usa essa peça no lugar da padrão (que lia o cabeçalho `Authorization`), sem mudar o `filtros`.

Testado: login `200` com cookie; `/api/eu` com o cookie `200`, sem cookie `401`, com o token adulterado `401`. Efeitos colaterais: (1) o cabeçalho `Authorization: Bearer` deixou de valer (`401`), o que importa para um app de celular no futuro; (2) **um cookie inválido trava até as rotas abertas**: com `token` adulterado, `POST /api/login`, `POST /api/pessoas` e `GET /api/status` respondem `401`. O Security tenta conferir todo token que acha, mesmo em rota `permitAll`. Na prática acontece se a chave do token mudar ou se o cookie for mexido, e a pessoa não consegue nem fazer login de novo.

**Efeito (2) corrigido (16/10/2026):** a primeira coisa que o `lerTokenDoCookie` faz é ler `pedido.getRequestURI()`; se o caminho for `/api/login`, `/api/pessoas` ou `/api/status`, devolve `null` sem olhar o cookie. Testado com cookie adulterado: login `200`, cadastro `201`, status `200`; `/api/eu` continua `200` com cookie válido e `401` sem cookie ou com cookie inválido.

> Atenção: a lista de rotas abertas agora está em **dois lugares** do `SecurityConfig` (o `permitAll` do `filtros` e o `if` do `lerTokenDoCookie`). Rota aberta nova precisa entrar nos dois. E o `if` compara só o caminho: se um dia existir um `GET /api/pessoas` protegido, ele também ignoraria o cookie.

**Passo 3 pronto (17/10/2026):** `CorsConfig` ganhou `.allowCredentials(true)` e também `.maxAge(3600)` (o navegador lembra a resposta do *preflight* por 1 hora; se uma mudança no CORS parecer não pegar, testar em aba anônima). Testado simulando o navegador: *preflight* e login vindos de `http://localhost:3000` → `200` com `Access-Control-Allow-Origin: http://localhost:3000` e `Access-Control-Allow-Credentials: true` (e o `Set-Cookie` no login); vindos de outra origem → `403`. Na VPS, com front e API no mesmo endereço, o CORS deixa de ser consultado; ele serve ao desenvolvimento (`3000` → `8080`).

**Passo 4 pronto (18/10/2026):** `controller/LogoutController.java`, `POST /api/logout`, método `void sair(HttpServletResponse resposta)`. Manda um cookie `token` vazio com as mesmas regras do login (mesmo nome e `path "/"`, senão o navegador não substitui o antigo) e `maxAge(0)`, pelo `Set-Cookie`. O logout é **aberto** (sair tem que funcionar mesmo com cookie velho ou inválido): entrou no `permitAll` de `POST` e no `if` do `lerTokenDoCookie`, os dois lugares da lista de rotas abertas.

Testado: login `200` → `/api/eu` `200` → logout `200` com `Set-Cookie: token=; Path=/; Max-Age=0; ...` (o cookie some do navegador) → `/api/eu` `401`. Logout sem cookie `200`; com cookie adulterado `200`.

**Passo 5 pronto (18/10/2026):** `frontend/app/login/page.tsx` (`localhost:3000/login`), copiada da tela de cadastro: campos e-mail e senha, função `login`, `fetch` para `/api/login` com corpo `{ email, senha }` e **`credentials: "include"`** (sem ele o navegador não manda nem aceita o cookie entre `3000` e `8080`), `200` → "Login realizado com sucesso!", `401` → a mensagem da API, botão "Entrando..." enquanto envia.

Testado no Chrome: senha errada mostra "E-mail ou senha incorretos"; senha certa mostra a mensagem de sucesso; em DevTools → Application → Cookies o `token` aparece com HttpOnly marcado; `document.cookie` não mostra o `token` (só cookies de outros programas em `localhost`, porque cookie não separa por porta).

**Degrau 4 pronto: login com cookie `httpOnly` de ponta a ponta.**

**Ponto de retomada:** a tela de login ainda não leva a lugar nenhum depois do sucesso, e não há botão de sair. Próximos candidatos: ir para uma página protegida que usa `/api/eu`, e o botão "Sair" chamando `/api/logout`.

### Degrau 5: página protegida `/inicio` (20–21/10/2026)

**Decisão:** primeiro uma página protegida, que é para onde o login leva e onde o botão "Sair" vai morar. Descartado: o botão "Sair" primeiro, porque ele não teria onde ficar.

**Por quê `"use client"` + `useEffect`:** o cookie é `httpOnly` e está em `localhost:8080`, então quem precisa mandar o cookie é o **navegador**, com `credentials: "include"`. Um Server Component do Next faria o pedido a partir do servidor do front, que não tem o cookie do navegador.

**Passo 1 (20/10):** `frontend/app/inicio/page.tsx` com `useState` para o `nome` e o título `nome ? "Bem-vindo, {nome}!" : "Carregando..."`. Testado: `/inicio` mostra "Carregando...".

**Passo 2 (20/10):** um `useEffect` com a função `buscarNome`, que faz `fetch` `GET` para `/api/eu` com `credentials: "include"`. No `200`, `setNome(corpo.nome)`. Testado com uma conta de teste: sem login fica em "Carregando..." (`401`); depois do login aparece "Bem-vindo, Teste Inicio!". Em desenvolvimento, o `/api/eu` é chamado duas vezes porque o React roda o efeito em dobro de propósito (Strict Mode); no site publicado, roda uma vez.

**Passo 3 (20/10):** `useRouter` de `next/navigation`. No `401`, `router.replace("/login")`. Usamos `replace` e não `push` para o "Voltar" não ficar num vai e volta entre `/login` e `/inicio`. Testado: sem cookie, `/inicio` pula para `/login`. Depois, o `router` entrou na lista do `useEffect` (`[router]`) para atender ao aviso `react-hooks/exhaustive-deps`. Nada muda no comportamento, porque o `router` não muda.

**Passo 4 (21/10):** na tela de login, o caso `200` troca a mensagem de sucesso por `router.push("/inicio")`. Aqui é `push`, porque voltar ao login com "Voltar" é aceitável. **Atenção:** o editor importou sozinho `router` de `next/dist/shared/lib/router/router`, uma peça interna do sistema antigo de páginas, e o TypeScript recusou com `Property 'push' does not exist`. Regra prática: `import` vindo de `next/dist/...` é peça interna, e o certo vem de `next/navigation`. Testado: login com a conta de teste → `/inicio` com "Bem-vindo, Teste Inicio!".

**Degrau 5 pronto: login → página protegida → volta ao login sem cookie.**

> Pendência pequena: falta o `;` no fim de `router.push("/inicio")` no `login/page.tsx`. Funciona igual. *(Resolvida em 22/10, no commit do degrau 6.)*

**Ponto de retomada:** o botão "Sair" na `/inicio`, que chama `POST /api/logout` com `credentials: "include"` e depois `router.replace("/login")`.

### Degrau 6: botão "Sair" (22/10/2026)

**Passo 1:** em `frontend/app/inicio/page.tsx`, a função `async function sair()`, que faz `fetch` `POST` para `/api/logout` com `credentials: "include"`, espera a resposta (`await`) e só depois faz `router.replace("/login")`. Sem o `credentials`, o navegador ignoraria o cookie vazio que o back-end manda. O `replace` impede que o "Voltar" leve de novo à `/inicio`.

**Passo 2:** um `<button onClick={sair}>Sair</button>` dentro do `<main>`, depois do título, azul com `hover`. `onClick={sair}` sem parênteses: com `sair()`, a função rodaria ao desenhar a tela.

Testado num navegador de teste com uma conta de teste: login → "Bem-vindo, Teste Sair!" com o botão → clicar em Sair → `/login` → abrir `/inicio` de novo volta para `/login` (o cookie foi apagado). `tsc` e lint sem avisos.

**Degrau 6 pronto: entrar e sair.**

> Observação: depois do "Sair", a tela de login reapareceu ainda com e-mail e senha preenchidos. O Next 16, com Cache Components ligado, guarda o estado das páginas já visitadas na navegação do lado do cliente. Ao abrir `/login` pelo endereço, os campos vêm vazios. Candidato a ajuste: limpar a senha ao sair, ou usar `window.location` no lugar do `router`. *(Resolvida em 06/11, ver abaixo.)*

> Aviso do `next dev` em 22/10: a versão 16.4.0 do Next.js tem uma vulnerabilidade de segurança conhecida e o aviso recomenda atualizar. Ainda não foi feito. *(Resolvido em 22/10, ver abaixo.)*

### Next.js 16.4.0 → 16.4.2 (22/10/2026)

O `npm audit` apontou 3 falhas no Next.js 16.0.0 a 16.4.0, uma delas **crítica**: execução de código remoto sem login (GHSA-2464-fhr4-w9xw, GHSA-p3m5-59mp-jv5r, GHSA-673q-mjm6-r5xr). Comando, dentro de `frontend/`:

```
npm install next@16.4.2 eslint-config-next@16.4.2 --save-exact
```

**Por quê:** é só uma versão de correções, então nada no código muda. Os dois pacotes andam juntos. O `--save-exact` mantém a versão fixa, sem `^`, como o resto do `package.json`. Descartado: `npm audit fix --force`, que mexe em tudo que achar necessário e, para os avisos que sobraram, rebaixaria o `eslint-config-next` para a 14.

Conferido: `npm audit --omit=dev` dá 0 vulnerabilidades; `tsc`, lint e `npm run build` passam. Sobram 5 avisos "high" só em ferramentas de desenvolvimento (`braces`, dentro do `eslint-config-next`), que não vão para o site publicado.

### Senha guardada depois do login e do Sair (06/11/2026)

**Causa:** com `cacheComponents: true`, o Next não destrói a página ao navegar. Ele a esconde com o `<Activity>` do React (`display: none`) e mantém o `useState` e o DOM, em até 3 rotas (`node_modules/next/dist/docs/01-app/02-guides/preserving-ui-state.md`). A `/login` ficava escondida com a senha, e a `/inicio` com o nome da pessoa.

**Mudança 1:** em `sair()`, `window.location.replace("/login")` no lugar de `router.replace("/login")`. O recarregamento apaga todo o estado do navegador, inclusive o nome da pessoa anterior, e é o que a documentação do Next recomenda para logout. O `replace` continua impedindo que o "Voltar" leve de novo à `/inicio`. O `router` fica na página, porque o `useEffect` usa.

**Mudança 2:** `setSenha("")` no caso de `200` do login, antes do `router.push`. O teste da mudança 1 mostrou que, enquanto a pessoa está logada, a `/login` escondida ainda guardava a senha, e o "Voltar" mostrava o formulário preenchido. O e-mail fica, porque não é segredo. Com senha errada, a senha fica no campo para ser corrigida.

Testado num navegador de teste com uma conta de teste, no caminho real (formulário de login → `/inicio` → Sair): depois do Sair, e-mail e senha vazios e nenhum "Bem-vindo" na página; logado, a senha escondida fica vazia, e o "Voltar" mostra a senha vazia; a `/inicio` sem cookie volta para `/login` (testado depois da mudança 1). `tsc`, lint e `npm run build` passam.

### Tabela `grupo` (07/12/2026)

Primeiro passo de gastos e entradas. Em `V2__criar_tabela_grupo.sql`:

```sql
CREATE TABLE grupo (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nome  VARCHAR(50) NOT NULL,
    codigo_convite VARCHAR(6) NOT NULL UNIQUE
);
```

- **Ordem das tabelas: `grupo` → `categoria` → `lancamento`.** Uma FK só pode apontar para uma tabela que já existe. A `lancamento` aponta para `pessoa`, `grupo` e `categoria`, e a `categoria` aponta para `grupo`.
- **`codigo_convite` tem 6 caracteres,** o tamanho do código do modelo (ex.: `K7P2QX`).

Aplicada pelo Flyway (versão 2) no banco local. Conferido no banco: as três colunas, a PK (`grupo_pkey`) e o código único (`grupo_codigo_convite_key`).

### Tabela `categoria` (26/12/2026)

Em `V3__criar_tabela_categoria.sql`, a primeira com chave estrangeira:

```sql
CREATE TABLE categoria (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nome VARCHAR(50) NOT NULL,
    grupo_id BIGINT REFERENCES grupo(id)
);
```

- **`grupo_id` aceita vazio.** A categoria padrão do app não tem grupo.
- **`nome` não é único:** dois grupos podem ter uma categoria com o mesmo nome.

Aplicada pelo Flyway (versão 3) no banco local. Testado no banco, com rollback: categoria sem grupo é aceita; sem nome e com grupo inexistente são recusadas.

**Ponto de retomada:** `V4`, tabela `lancamento` (três FKs: `pessoa_id`, `grupo_id` e `categoria_id`). As categorias padrão ("Mercado", "Transporte"…) ainda não foram inseridas.
