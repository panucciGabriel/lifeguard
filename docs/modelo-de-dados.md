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

### Sua vez: Aporte

Pistas:
1. A história 6 e a regra de negócio 3 dizem o que é um aporte: "guardamos R$ 300 para a viagem". Quais são as partes dessa frase?
2. O aporte pertence a qual objetivo? Como isso vira atributo? Lembre de como `Lancamento` aponta para `Categoria`.
3. Para o gráfico de evolução no tempo, o que cada aporte precisa guardar?
4. Para o gráfico "quem guardou quanto", o que cada aporte precisa guardar?
5. O valor pode ser zero ou negativo? E se o casal precisar **tirar** dinheiro do objetivo, isso é outro aporte ou outra coisa? (Pense antes de responder: é a pergunta mais difícil desta entidade.)

```
Aporte
- id: número inteiro, PK
-
```
