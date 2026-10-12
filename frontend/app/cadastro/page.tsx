"use client";

import { useState, type FormEvent } from "react";

export default function CadastroPage() {
  const [nome, setNome] = useState("");
  const [email, setEmail] = useState("");
  const [senha, setSenha] = useState("");
  const [mensagem, setMensagem] = useState("");
  const [enviando, setEnviando] = useState(false);

  async function cadastrar(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setEnviando(true);

    const response = await fetch(`${process.env.NEXT_PUBLIC_API_URL}/api/pessoas`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ nome, email, senha }),
    });

    if (response.status === 201) {
      setMensagem("Pessoa cadastrada com sucesso!");
    } else if (response.status === 409) {
      const corpo = await response.json();
      setMensagem(corpo.erro);
    } else {
      setMensagem("Algo deu errado. Tente de novo.");
    }
    setEnviando(false);
  }

  return (
    <main className="mx-auto flex w-full max-w-sm flex-col gap-4 p-8">
      <h1 className="text-2xl font-semibold">Cadastro</h1>

      <form onSubmit={cadastrar} className="flex flex-col gap-3">
        <input
          value={nome}
          onChange={(e) => setNome(e.target.value)}
          placeholder="Nome"
          className="rounded border p-2"
          required
        />
        <input
          value={email}
          onChange={(e) => setEmail(e.target.value)}
          placeholder="Email"
          className="rounded border p-2"
          required
          type="email"
        />
        <input
          value={senha}
          onChange={(e) => setSenha(e.target.value)}
          placeholder="Senha"
          className="rounded border p-2"
          required
          type="password"
        />
        <button type="submit" disabled={enviando}
          className="rounded bg-black p-2 text-white disabled:opacity-50">
            {enviando ? "Cadastrando..." : "Cadastrar"}
        </button>
      </form>

      {mensagem && <p>{mensagem}</p>}
    </main>
  );
}
