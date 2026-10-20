"use client";

import { useState } from "react";

export default function InicioPage() {
    const [nome, setNome] = useState("");

    return ( 
        <main className="mx-auto max-w-sm p-8">
            <h1 className="text-2xl font-semibold">
                {nome ? `Bem-vindo, ${nome}!` : "Carregando..."}
            </h1>
        </main>
    );
}
