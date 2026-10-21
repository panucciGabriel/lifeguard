"use client";

import { useState, useEffect } from "react";
import { useRouter } from "next/navigation";

export default function InicioPage() {
    const [nome, setNome] = useState("");
    const router = useRouter();

    useEffect(() => {
        async function buscarNome() {
            const response = await fetch(`${process.env.NEXT_PUBLIC_API_URL}/api/eu`, {
                credentials: "include",
            });

            if (response.status === 200) {
                const corpo = await response.json();
                setNome(corpo.nome);
            } else if (response.status === 401) {
                router.replace("/login");
            }
        }   
        buscarNome();
    }, [router]);

    return ( 
        <main className="mx-auto max-w-sm p-8">
            <h1 className="text-2xl font-semibold">
                {nome ? `Bem-vindo, ${nome}!` : "Carregando..."}
            </h1>
        </main>
    );
}
