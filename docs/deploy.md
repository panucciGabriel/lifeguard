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

### 5. Java (13/11/2026) ✅

`sudo apt install openjdk-25-jdk-headless`, a mesma versão do Windows. `headless` = sem a parte gráfica, que um servidor não usa. `java -version`: `openjdk version "25.0.5.0.3" 2026-10-24`.

### 6. PostgreSQL (13/11/2026) ✅

`sudo apt install postgresql`. Versão 18.6, a mesma do Windows. Escuta só na própria VM: `sudo ss -tlnp | grep 5432` mostra `127.0.0.1:5432`. O banco e o usuário do LifeGuard ainda não foram criados.

### 7. Nginx (13/11/2026) ✅

```
sudo apt install nginx
sudo ufw allow 'Nginx HTTP'
curl -I http://localhost        # HTTP/1.1 200 OK
```

Só a porta 80 foi liberada; a 443 (HTTPS) fica para a VM alugada, que terá domínio. Para ver do Windows, um segundo redirecionamento no NAT, também preso ao `127.0.0.1`:

```
& "C:\Program Files\Oracle\VirtualBox\VBoxManage.exe" controlvm lifeguard-vps natpf1 "http,tcp,127.0.0.1,8080,,80"
```

`http://127.0.0.1:8080` no navegador do Windows abre a página "Welcome to nginx!".

| Windows | VM | Para quê |
|---------|----|----------|
| `127.0.0.1:2222` | `22` | SSH |
| `127.0.0.1:8080` | `80` | Nginx |

### 8. Banco e usuário do LifeGuard (13/11/2026) ✅

Mesmo desenho do Windows (`setup.md`): usuário `lifeguard`, dono do banco `lifeguard`. As tabelas ficam para o Flyway, quando o back-end subir.

```
openssl rand -base64 24          # senha nova e forte, guardada fora do repositório
sudo -u postgres psql
CREATE USER lifeguard;
\password lifeguard              # só isso na linha; a senha vai nas duas perguntas
CREATE DATABASE lifeguard OWNER lifeguard;
\q
psql -h 127.0.0.1 -U lifeguard -d lifeguard -c "SELECT current_user;"   # responde: lifeguard
```

- A senha **não vai dentro de comando** (`CREATE USER ... PASSWORD '...'`), porque o histórico guarda tudo o que é digitado.
- **Cuidado:** colada na mesma linha do `\password`, a senha é ignorada pelo psql, mas fica no histórico (`/var/lib/postgresql/.psql_history`).
- A senha é diferente da do Windows.

### 9. Snapshot da VM (13/11/2026) ✅

Um ponto de salvamento: se algo quebrar depois, a VM volta para este estado. Tirado com a VM **desligada** (`sudo poweroff`), por ser mais limpo e menor (não guarda a memória). `VBoxManage list runningvms` vazio confirma que ela desligou.

```
& "C:\Program Files\Oracle\VirtualBox\VBoxManage.exe" snapshot lifeguard-vps take "fase1-passo8" --description "13/11/2026: atualizada, firewall, só chave SSH, Java 25, PostgreSQL 18.6 com o banco lifeguard, Nginx"
& "C:\Program Files\Oracle\VirtualBox\VBoxManage.exe" snapshot lifeguard-vps list
```

- Saiu primeiro como `false-passo8` (erro de digitação) e foi renomeado com `snapshot lifeguard-vps edit "false-passo8" --name "fase1-passo8"`.
- O `*` no `list` marca o snapshot atual: o que for feito depois fica "em cima" dele.
- Para voltar (com a VM desligada): `VBoxManage snapshot lifeguard-vps restore "fase1-passo8"`.
- Nome sem acento e sem espaço. Na VM alugada, o equivalente é o snapshot do painel do provedor.
- **Segundo snapshot, `fase1-passo12` (14/11/2026)**, depois dos passos 10 a 12, também com a VM desligada. Descrição: "14/11/2026: + Node 24, fuso de Brasília, swap 2 GB conferido". O `list` mostra a árvore: `fase1-passo12` recuado embaixo de `fase1-passo8`, com o `*`.

### 10. Node.js (14/11/2026) ✅

O Next.js precisa do Node. Regra: a mesma versão principal do Windows (Node 24, `setup.md`).

- `apt-cache policy nodejs` mostrou só o **22** do Ubuntu (`Candidate: 22.22.1`). Funcionaria com o Next.js 16 (que pede 20.9 ou mais), mas não bate com o Windows. Escolha: o repositório da **NodeSource**, com o 24.
- O script foi **baixado e lido antes de rodar** (nada de `curl ... | sudo bash`):
  ```
  curl -fsSL https://deb.nodesource.com/setup_24.x -o nodesource_setup.sh
  grep -in "key" nodesource_setup.sh
  ```
  Ele salva a chave de assinatura em `/usr/share/keyrings/nodesource.gpg` (linha 64), cadastra `deb.nodesource.com` com `Signed-By:` apontando para ela (linha 89) e roda o `apt update`. Só isso.
- `sudo bash nodesource_setup.sh` e `apt-cache policy nodejs`: `Candidate: 24.22.3-1nodesource1`, com prioridade **600** contra **500** do Ubuntu (o maior ganha).
- `sudo apt install nodejs`. O `npm` vem junto: **não** instalar o pacote `npm` do Ubuntu, que misturaria as versões.
- `node -v` → `v24.22.3` · `npm -v` → `11.19.1`. No Windows: Node `24.14.0`, npm 11. A versão principal bate.
- `rm nodesource_setup.sh` no fim.

### 11. Fuso horário (14/11/2026) ✅

O padrão de servidor é UTC: 00:06 em Brasília aparecia como 03:06, o que joga um gasto feito às 23h para o dia seguinte nos logs.

```
timedatectl                                      # Time zone: Etc/UTC
sudo timedatectl set-timezone America/Sao_Paulo
timedatectl                                      # Local time 00:08 -03 · Universal time 03:08 UTC
```

- `System clock synchronized: yes` e `NTP service: active`: o relógio é acertado pela internet. O `RTC time` (relógio da placa virtual) pode ficar uns minutos diferente; não importa.
- **Pendente:** o PostgreSQL guarda o próprio fuso (`timezone` no `postgresql.conf`), gravado em UTC na instalação. Conferir quando o back-end subir, junto com o tipo das datas no banco.

### 12. Swap (14/11/2026) ✅ (já existia)

O instalador do Ubuntu Server criou um swap sozinho, então não foi preciso criar nada.

```
free -h          # Mem: 1.6Gi total · Swap: 2.0Gi
swapon --show    # /swap.img  file  2G
```

- A memória aparece como 1,6 GiB, e não 2 GB: parte fica reservada para o sistema e o vídeo virtual.
- 2 GB de swap são uma reserva suficiente para Java + PostgreSQL + Next.js nessa VM. Se o `free -h` mostrar o swap muito usado com o app rodando, é sinal de dar mais memória à VM (ou escolher um plano maior na VM alugada).

### Próximos passos da fase 1
Back-end e front-end rodando na VM como serviços e o Nginx encaminhando `/api` para o Spring Boot e o resto para o Next.js.
