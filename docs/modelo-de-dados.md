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

### Sua vez: Lancamento

Pistas:
1. A história 3 diz o que um lançamento guarda: valor, data, categoria e visibilidade.
2. Como saber se o dinheiro **entrou** ou **saiu**?
3. Quem registrou o lançamento? (regra 1: todo lançamento tem dono)
4. Ele pertence a qual grupo?
5. Um campo de texto para dizer **o quê** ("pão", "salário") ajuda?

```
Lancamento
- id: número inteiro, PK
-
-
-
```
