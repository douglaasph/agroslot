# AgroSlot

Sistema de gestão agrícola para monitoramento individual de plantas de soja. Cada plantação é organizada como uma matriz de slots (linhas × colunas), e cada slot guarda uma planta com o seu histórico de fotos. Ao enviar a foto de uma folha, um modelo de visão computacional diagnostica a planta como saudável ou com uma destas doenças: ferrugem-asiática, crestamento bacteriano ou mosaico viral.

O projeto é dividido em:

| Pasta | O que é |
|---|---|
| `app-frontend` | App mobile (React Native + Expo) |
| `website-frontend` | Site (React + Vite): landing page e redefinição de senha |
| `crud-api-backend` | API principal (Java + Spring Boot) |
| `ml-service-backend` | Serviço de IA que faz o diagnóstico (Python + FastAPI + TensorFlow) |
| `infra` | Banco de dados (PostgreSQL) e armazenamento de imagens (MinIO) |

## Como rodar

### Pré-requisitos

- **Docker** com o Docker Compose:
  - **Windows e Mac:** instale o [Docker Desktop](https://www.docker.com/products/docker-desktop/) e deixe ele aberto enquanto usa o projeto.
  - **Linux:** instale o [Docker Engine](https://docs.docker.com/engine/install/) e o plugin `docker-compose-plugin`. Para rodar sem `sudo`, adicione seu usuário ao grupo `docker` (`sudo usermod -aG docker $USER`) e entre de novo na sessão.
- App **Expo Go** no celular, que precisa estar no mesmo Wi-Fi do computador

Para conferir se está tudo instalado:

```bash
docker compose version
```

### 1. Configure o `.env`

No terminal, entre na pasta do projeto e copie o arquivo de exemplo:

| Sistema | Comando |
|---|---|
| Linux / Mac | `cp .env.example .env` |
| Windows (PowerShell) | `Copy-Item .env.example .env` |
| Windows (CMD) | `copy .env.example .env` |

Abra o `.env` em qualquer editor e preencha:

**`HOST_IP`**: o IP do seu computador na rede Wi-Fi. É por ele que o celular acessa a API.

| Sistema | Comando | O que procurar |
|---|---|---|
| Windows | `ipconfig` | "Endereço IPv4" do adaptador Wi-Fi |
| Mac | `ipconfig getifaddr en0` | O próprio resultado |
| Linux | `hostname -I` | O primeiro endereço |

**`APP_JWT_SECRET` e `PASSWORD_RESET_SECRET`**: textos longos e aleatórios, um diferente do outro. Gere cada um com:

| Sistema | Comando |
|---|---|
| Linux / Mac | `openssl rand -base64 48` |
| Windows (PowerShell) | `[Convert]::ToBase64String((1..48 \| ForEach-Object { Get-Random -Maximum 256 }))` |

**`MAIL_*`**: dados do e-mail que envia as mensagens. No Gmail, use uma [senha de app](https://myaccount.google.com/apppasswords), não a senha normal.

Esse é o único arquivo de configuração necessário.

### 2. Suba o projeto

O comando é o mesmo nos três sistemas:

```bash
docker compose up --build
```

A primeira execução demora alguns minutos, porque o Docker baixa as dependências e monta as imagens.

### 3. Acesse

| Serviço | Endereço |
|---|---|
| API | http://localhost:8080 |
| Serviço de IA | http://localhost:8000 |
| Site | http://localhost:5173 |
| Console do MinIO | http://localhost:9001 |
| PostgreSQL | `localhost:5432` |

Para abrir o app, veja o QR code com:

```bash
docker compose logs -f app
```

e escaneie com o Expo Go.

### Se o celular não conectar

O firewall do computador precisa liberar as portas `8080` (API), `9000` (imagens) e `8081` (Expo):

- **Windows:** quando o Docker pedir, permita o acesso em redes privadas. Se não pedir, abra o PowerShell como administrador e rode:
  ```powershell
  New-NetFirewallRule -DisplayName "AgroSlot" -Direction Inbound -Protocol TCP -LocalPort 8080,9000,8081 -Action Allow
  ```
- **Mac:** se o firewall estiver ativo, permita o Docker em *Ajustes do Sistema → Rede → Firewall → Opções*.
- **Linux (com `ufw`):**
  ```bash
  sudo ufw allow 8080,9000,8081/tcp
  ```

Confira também se o `HOST_IP` do `.env` ainda está certo, porque o IP pode mudar quando o roteador reinicia. Se mudar, atualize e rode `docker compose up --build` de novo.

### Comandos úteis

```bash
docker compose down              # para tudo
docker compose up -d --build     # sobe em segundo plano
docker compose logs -f backend   # logs de um serviço
```
