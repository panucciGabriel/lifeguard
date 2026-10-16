# Etapa 8 — Deploy

> Decisão de 16/10/2026 (`arquitetura.md`, ponto 5): VPS montada do zero, em duas fases. Fase 1, treino numa VM no computador do autor. Fase 2, o mesmo passo a passo numa VM alugada.

## Fase 1 — VM de treino

### 1. Máquina virtual (16/10/2026) ✅

| Item | Valor |
|------|-------|
| Programa | VirtualBox 7.2.20 (o Windows 11 Home não tem Hyper-V) |
| Sistema | Ubuntu Server 26.04.1 LTS (`ubuntu-26.04.1-live-server-amd64.iso`), em inglês, sem os *snaps* sugeridos |
| Nome da VM e do servidor | `lifeguard-vps` |
| Hardware | 2 GB de memória, 2 processadores, disco de 25 GB que cresce aos poucos, BIOS |
| Usuário | `gabriel` |
| Rede | NAT, com redirecionamento `127.0.0.1:2222` (Windows) → `22` (VM) |
| SSH | OpenSSH marcado na instalação |

- A instalação desassistida do VirtualBox foi pulada: a instalação foi feita tela por tela, como vai ser na VM alugada.
- A porta 2222 escuta só no `127.0.0.1`: ninguém da rede de casa alcança o SSH.
- O VirtualBox ainda registra a VM como "Ubuntu 25.04" (não conhece o 26.04). É só o rótulo.

**Entrar:** `ssh gabriel@127.0.0.1 -p 2222`, do terminal do Windows. Conferido: `sudo ss -tlnp | grep :22` mostra o `sshd` em `LISTEN` na porta 22.

**Pendência:** o teclado da janela do VirtualBox (console da VM) ficou com o layout errado. Pelo SSH vale o teclado do Windows. Arrumar com `sudo dpkg-reconfigure keyboard-configuration`, que deve ser rodado de dentro do SSH.

### Próximos passos da fase 1
Atualizar o sistema, firewall (`ufw`), entrar por chave em vez de senha, Java, PostgreSQL, Nginx, e por fim o LifeGuard rodando.
