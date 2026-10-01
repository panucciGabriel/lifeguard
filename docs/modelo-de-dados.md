# Etapa 3 — Modelagem de dados

## Entidades do MVP (fechadas em 29/09/2026)

`Pessoa` · `Grupo` · `Membro` · `Lancamento` · `Categoria` · `Objetivo` · `Aporte`

## Ligações já decididas

- **Pessoa ↔ Grupo: N:N**, resolvido pela entidade `Membro`. Uma pessoa pode estar em vários grupos, e um grupo tem várias pessoas. `Membro` também guarda o papel da pessoa no grupo (dono ou membro).
- **Aporte é entidade própria**, não um tipo de lançamento. Guardar dinheiro não é gastar, então o resumo separa o que sobrou, o que foi guardado e o que está livre.

---

## Atributos

### Como preencher

Uma linha por atributo: **nome: tipo, regras**.

- **Tipos:** número inteiro · decimal (dinheiro) · texto · data · sim/não · opção (lista fechada, ex.: `ENTRADA` ou `SAIDA`)
- **Regras:**
  - chave primária (PK): identifica cada registro
  - chave estrangeira (FK) → Entidade: aponta para outra tabela
  - obrigatório (NOT NULL) ou opcional
  - único (não pode repetir)
- **Não entra como atributo** o que dá para calcular a partir de outros dados (ex.: total do mês, progresso em %).

### Exemplo resolvido: Categoria

```
Categoria
- id: número inteiro, PK
- nome: texto, obrigatório
- grupo_id: número inteiro, FK → Grupo, obrigatório
```

Por que ficou assim:
- `id`: toda entidade tem um identificador próprio.
- `nome`: "Mercado", "Aluguel"… Uma categoria sem nome não serve para nada, então é obrigatório.
- `grupo_id`: cada casal cria as próprias categorias. Por isso a categoria aponta para o grupo (é a FK).
- `nome` não é único porque dois casais diferentes podem ter uma categoria chamada "Mercado".

---

### Lancamento ✅ (fechada em 29/09/2026)

```
Lancamento
- id: número inteiro, PK
- pessoa_id: número inteiro, FK → Pessoa, obrigatório
- grupo_id: número inteiro, FK → Grupo, opcional
- nome: texto, obrigatório
- tipo: opção (ENTRADA ou SAIDA), obrigatório
- valor: decimal, obrigatório, sempre positivo
- data: data, obrigatório
- categoria_id: número inteiro, FK → Categoria, obrigatório
- visibilidade: opção (PRIVADO ou GRUPO), obrigatório
```

Decisões:
- **`valor` é decimal, nunca `double`/`float`.** Esses tipos guardam valores aproximados e fazem sumir centavos. Em Java o tipo vai ser `BigDecimal`.
- **O sinal vem do `tipo`.** O valor é sempre positivo, e é o `tipo` que diz se o dinheiro entrou ou saiu.
- **`categoria_id` é FK, não ENUM,** porque cada casal cria as próprias categorias.
- **`grupo_id` é opcional**. A pessoa cria a conta antes de ter grupo e já pode lançar. Sem grupo, o lançamento aparece só no "meu".
- **Regra:** `visibilidade = GRUPO` exige `grupo_id` preenchido, porque não dá para mostrar ao grupo algo que não tem grupo.

---

### Objetivo ✅ (fechada em 30/09/2026)

```
Objetivo
- id: número inteiro, PK
- pessoa_id: número inteiro, FK → Pessoa, obrigatório
- grupo_id: número inteiro, FK → Grupo, opcional
- nome: texto, obrigatório
- valor_alvo: decimal, obrigatório, sempre positivo
- prazo: data, opcional
- visibilidade: opção (PRIVADO ou GRUPO), obrigatório
- status: opção (ATIVO, CONCLUIDO ou DESISTIDO), obrigatório, começa como ATIVO
```

Decisões:
- **Os tipos são do modelo, não do Java.** `texto` e `data`, e não `String` e `LocalDate`. O modelo vale para qualquer linguagem e banco, e o Java entra na etapa 6.
- **`prazo` é opcional,** porque existe objetivo sem data, como a reserva de emergência.
- **Dono e visibilidade seguem a `Lancamento`,** inclusive a regra: `visibilidade = GRUPO` exige `grupo_id` preenchido.
- **O progresso não é atributo**. O sistema soma os `Aporte` do objetivo e divide pelo `valor_alvo`. Guardar o progresso ou o total guardado repetiria um dado que já existe, e os dois podem se desencontrar. Guardar cada aporte, e não o total, também é o que permite fazer gráficos depois: evolução no tempo e quanto cada pessoa guardou.
- **`status` com três estados**. Um sim/não não separa concluído de desistido, e desistir é uma decisão das pessoas, não uma conta. Quem muda o status é a pessoa.

---

### Aporte ✅ (fechada em 30/09/2026)

```
Aporte
- id: número inteiro, PK
- objetivo_id: número inteiro, FK → Objetivo, obrigatório
- pessoa_id: número inteiro, FK → Pessoa, obrigatório
- tipo: opção (DEPOSITO ou RETIRADA), obrigatório
- valor: decimal, obrigatório, sempre positivo
- data: data, obrigatório
```

Decisões:
- **`valor`, não `valor_alvo`.** O alvo é a meta e fica no `Objetivo`. O aporte guarda quanto entrou ou saiu naquele dia.
- **Sem `grupo_id`**. O grupo se descobre pelo objetivo (`Aporte` → `Objetivo` → `grupo_id`). Guardar de novo repetiria um dado. Pelo mesmo motivo, o aporte não tem `visibilidade` própria: ele segue a do objetivo.
- **Retirada é um aporte com `tipo = RETIRADA`**. É o mesmo padrão da `Lancamento`: o valor é sempre positivo e o `tipo` dá a direção. Um valor negativo deixaria passar erro de digitação, e apagar aportes antigos apagaria a história.
- **Progresso** = (soma dos DEPOSITO − soma das RETIRADA) ÷ `valor_alvo`.
- **`pessoa_id` e `data`** alimentam os gráficos: quem guardou quanto e evolução no tempo.

---

### Pessoa ✅ (fechada em 30/09/2026)

```
Pessoa
- id: número inteiro, PK
- nome: texto, obrigatório
- email: texto, obrigatório, único
- senha_hash: texto, obrigatório
```

Decisões:
- **`email` é único,** porque o login procura a pessoa pelo e-mail e precisa achar uma conta só.
- **A senha é guardada como hash**. O hash é uma conta de mão única: no login, o app aplica a mesma conta ao que foi digitado e compara os dois resultados. Nem o app sabe a senha, e quem roubar o banco não consegue lê-la. O nome `senha_hash` deixa claro que a coluna **não** guarda a senha. Em Java, isso vai ser o BCrypt (etapa 6).
- **Sem `grupo_id`.** A ligação com o grupo é da `Membro` (N:N).
- **Dois fatores fica para depois.** É um segundo passo no login, com atributos e telas próprios, e não uma regra da senha. Vai para a lista "Depois" dos requisitos.

---

### Sua vez: Grupo

Pistas:
1. A história 2 diz: "criar um grupo e convidar meu parceiro". O que um grupo precisa ter para aparecer na tela? Pense em como a pessoa sabe em qual grupo está.
2. **Quem é o dono do grupo?** Antes de escrever um `dono_id`, lembre que a `Membro` já guarda o papel (dono ou membro) de cada pessoa. Guardar de novo aqui seria repetir um dado?
3. **Quem são as pessoas do grupo?** Grupo não guarda lista de pessoas. Isso também é trabalho da `Membro`.
4. **O convite:** como uma pessoa chama a outra para dentro do grupo? Escreva como achar que deve ser. Essa é a pergunta difícil desta entidade.

```
Grupo
- id: número inteiro, PK
-
```
