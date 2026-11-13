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

**Teclado do console (resolvido em 16/10):** o layout da janela do VirtualBox estava errado. Se voltar a acontecer: `sudo dpkg-reconfigure keyboard-configuration`, rodado pelo SSH.

### 2. Sistema atualizado (13/11/2026) ✅

`sudo apt update` (88 pacotes com versão nova) e `sudo apt upgrade`. Não pediu reinício: `ls /var/run/reboot-required` respondeu `No such file or directory`.

### 3. Firewall (13/11/2026) ✅

Ordem que importa: liberar o SSH **antes** de ligar o firewall, senão a conexão cai (na VM alugada não haveria janela do VirtualBox para voltar).

```
sudo ufw allow OpenSSH
sudo ufw enable
sudo ufw status
```

Resultado: `Status: active`, só `OpenSSH` liberado (IPv4 e IPv6). As portas 80 e 443 entram junto com o Nginx.

### 4. Entrada só por chave SSH (13/11/2026) ✅

- Chave usada: o par `id_ed25519` que já existia no Windows. A pública foi para `~/.ssh/authorized_keys` da VM (pasta `700`, arquivo `600`), a partir do PowerShell:
  ```
  type $env:USERPROFILE\.ssh\id_ed25519.pub | ssh gabriel@127.0.0.1 -p 2222 "mkdir -p ~/.ssh && chmod 700 ~/.ssh && cat >> ~/.ssh/authorized_keys && chmod 600 ~/.ssh/authorized_keys"
  ```
- Senha e `root` desligados no arquivo `/etc/ssh/sshd_config.d/00-lifeguard.conf`. O `00` faz o arquivo ser lido primeiro (no SSH vale a primeira regra encontrada):
  ```
  PasswordAuthentication no
  PermitRootLogin no
  ```
- Aplicado com `sudo sshd -t` (sem erro) e `sudo systemctl reload ssh`, mantendo a sessão aberta como rede de segurança.
- Testado em outro terminal: com chave entra direto; `ssh -o PubkeyAuthentication=no gabriel@127.0.0.1 -p 2222` é recusado com `Permission denied (publickey)`.

### Próximos passos da fase 1
Java, PostgreSQL, Nginx (com as portas 80 e 443 no `ufw`) e por fim o LifeGuard rodando. Pelo plano de 100 dias, só depois de gastos e entradas prontos no app.
