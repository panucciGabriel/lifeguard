"use client";

import { useRouter } from "next/navigation";
import { useState, type FormEvent } from "react";

export default function LoginPage() {
  const [email, setEmail] = useState("");
  const [senha, setSenha] = useState("");
  const [mensagem, setMensagem] = useState("");
  const [enviando, setEnviando] = useState(false);
  const router = useRouter();

  async function login(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setEnviando(true);

    const response = await fetch(`${process.env.NEXT_PUBLIC_API_URL}/api/login`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ email, senha }),
      credentials: "include",
    });

    if (response.status === 200) {
      setSenha("");
      router.push("/inicio");
    } else if (response.status === 401) {
      const corpo = await response.json();
      setMensagem(corpo.erro);
    } else {
      setMensagem("Algo deu errado. Tente de novo.");
    }
    setEnviando(false);
  }

  return (
    <main className="mx-auto flex w-full max-w-sm flex-col gap-4 p-8">
      <h1 className="text-2xl font-semibold">Login</h1>

      <form onSubmit={login} className="flex flex-col gap-3">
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
            {enviando ? "Entrando..." : "Entrar"}
        </button>
      </form>

      {mensagem && <p>{mensagem}</p>}
    </main>
  );
}

