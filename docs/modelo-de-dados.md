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
- grupo_id: número inteiro, FK → Grupo, opcional
```

Por que ficou assim:
- `id`: toda entidade tem um identificador próprio.
- `nome`: "Mercado", "Aluguel"… Uma categoria sem nome não serve para nada, então é obrigatório.
- `grupo_id`: cada casal cria as próprias categorias. Por isso a categoria aponta para o grupo (é a FK).
- `nome` não é único porque dois casais diferentes podem ter uma categoria chamada "Mercado".
- **Mudança em 06/10/2026: `grupo_id` passou a ser opcional**. Com ele obrigatório, quem ainda não tem grupo não tinha nenhuma categoria e não conseguia fazer o primeiro lançamento, porque `categoria_id` é obrigatório na `Lancamento`. Agora a categoria **sem grupo** é uma categoria padrão do app ("Mercado", "Transporte"…), que todo mundo vê, e a categoria **com grupo** é criada pelo casal e só ele vê.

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

### Grupo ✅ (fechada em 06/10/2026)

```
Grupo
- id: número inteiro, PK
- nome: texto, obrigatório
- codigo_convite: texto, obrigatório, único
```

Decisões:
- **`nome`** é o que aparece na tela, e é por ele que a pessoa sabe em qual grupo está. A data de criação ficou de fora porque nenhuma história pede.
- **Sem `dono_id`**. Quem é dono fica guardado só na `Membro`, no `papel`. Se o dono ficasse nos dois lugares, um dia os dois poderiam discordar. É o mesmo motivo que tirou o progresso do `Objetivo`.
- **Sem lista de pessoas.** Quem guarda as pessoas de cada grupo é a `Membro`.
- **Convite por código**. O grupo tem um código (ex.: `K7P2QX`), que uma pessoa manda pelo WhatsApp e a outra digita no app. Funciona mesmo que a convidada ainda não tenha conta: primeiro ela cria a conta (história 1), depois entra com o código. O código é **único**, senão o app não saberia em qual grupo colocar a pessoa. Um convite por e-mail travaria se ela ainda não tivesse conta, e uma entidade `Convite` só valeria a pena com muitos grupos.

---

### Membro ✅ (fechada em 06/10/2026)

```
Membro
- pessoa_id: número inteiro, FK → Pessoa, obrigatório
- grupo_id: número inteiro, FK → Grupo, obrigatório
- papel: opção (DONO ou MEMBRO), obrigatório
- PK: (pessoa_id, grupo_id)
```

Decisões:
- **As duas FKs são obrigatórias**. Cada linha diz "esta pessoa está neste grupo", e sem um dos dois ela não diz nada. Quem ainda não tem grupo não aparece na `Membro`. Na `Lancamento`, o `grupo_id` é opcional porque um lançamento existe sem grupo, e um membro sem grupo não existe.
- **`papel` é uma opção fechada**. Quem cria o grupo vira DONO, e quem entra pelo código vira MEMBRO. Assim nenhum grupo fica sem dono, e a opção fechada evita erro de digitação, no mesmo padrão de `tipo` e `visibilidade`.
- **A PK é composta: (pessoa_id, grupo_id)**. A mesma pessoa não entra duas vezes no mesmo grupo, nem se digitar o código duas vezes, porque o próprio banco recusa a linha repetida. A regra fica no banco, e não depende de o app lembrar de conferir.

---

## Ligações entre as tabelas ✅ (fechadas em 06/10/2026)

Regra: **a FK fica sempre do lado "N".** Toda FK do modelo é simples, então toda ligação é 1:N. A exceção é `Pessoa` ↔ `Grupo`, que é N:N e passa pela `Membro`.

| Ligação | FK fica em | Cardinalidade |
|---|---|---|
| Pessoa → Lancamento | `Lancamento.pessoa_id` | 1:N |
| Grupo → Lancamento | `Lancamento.grupo_id` (opcional) | 1:N |
| Categoria → Lancamento | `Lancamento.categoria_id` | 1:N |
| Grupo → Categoria | `Categoria.grupo_id` (opcional) | 1:N |
| Pessoa → Objetivo | `Objetivo.pessoa_id` | 1:N |
| Grupo → Objetivo | `Objetivo.grupo_id` (opcional) | 1:N |
| Objetivo → Aporte | `Aporte.objetivo_id` | 1:N |
| Pessoa → Aporte | `Aporte.pessoa_id` | 1:N |
| Pessoa ↔ Grupo | `Membro` (as duas FKs) | N:N |

Montando a tabela, apareceu um furo: quem não tem grupo não tinha nenhuma categoria e não conseguia lançar. Corrigido na `Categoria` (ver acima).

```mermaid
erDiagram
    PESSOA ||--o{ MEMBRO : "participa"
    GRUPO ||--o{ MEMBRO : "tem"
    PESSOA ||--o{ LANCAMENTO : "lança"
    GRUPO |o--o{ LANCAMENTO : "compartilha"
    CATEGORIA ||--o{ LANCAMENTO : "classifica"
    GRUPO |o--o{ CATEGORIA : "cria"
    PESSOA ||--o{ OBJETIVO : "cria"
    GRUPO |o--o{ OBJETIVO : "compartilha"
    OBJETIVO ||--o{ APORTE : "recebe"
    PESSOA ||--o{ APORTE : "faz"
```

No diagrama, `||` é "exatamente um", `|o` é "zero ou um" (FK opcional) e `o{` é "zero ou vários".

---

**A etapa 3 (modelagem de dados) está fechada.** Entidades do MVP: `Categoria`, `Lancamento`, `Objetivo`, `Aporte`, `Pessoa`, `Grupo` e `Membro`.
