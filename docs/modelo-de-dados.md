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

### Sua vez: Objetivo

Pistas:
1. A história 5 diz o que um objetivo guarda: nome, valor-alvo, prazo, dono e visibilidade.
2. O **prazo** é obrigatório? Existe objetivo sem data ("reserva de emergência")?
3. Dono e visibilidade seguem o mesmo padrão da `Lancamento`? Compare com ela.
4. O **progresso em %** é atributo ou é calculado? Lembre da regra "o que dá para calcular não entra". De onde viria esse cálculo?
5. Como saber que um objetivo foi **concluído** ou **desistido**? Precisa de um campo para isso?

```
Objetivo
- id: número inteiro, PK
- pessoa_id: numero inteiro, FK -> Pessoa, obrigatório
- grupo_id: numero inteiro, FK -> Grupo, opcional
-
```
