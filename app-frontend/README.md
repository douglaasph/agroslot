# AgroSlot — App Mobile

App mobile do **AgroSlot**, feito com React Native e Expo. Roda no celular pelo **Expo Go**.

## Requisitos

- **Node.js 20** ou mais recente
- App **Expo Go** no celular (Android ou iOS), atualizado para a versão do SDK do projeto
- Celular e computador **no mesmo Wi-Fi**
- A API (`crud-api-backend`) rodando

## 1. Instale as dependências

Na pasta `app-frontend`:

```bash
npm install
```

## 2. Configure o `.env`

| Sistema | Comando |
|---|---|
| Linux / Mac | `cp .env.example .env` |
| Windows (PowerShell) | `Copy-Item .env.example .env` |

O arquivo tem uma única variável, o endereço da API:

```
EXPO_PUBLIC_API_BASE_URL=http://192.168.0.10:8080
```

**Não use `localhost` se for testar no celular.** Dentro do celular, `localhost` é o próprio celular. Use o IP do computador na rede:

| Sistema | Comando | O que procurar |
|---|---|---|
| Windows | `ipconfig` | "Endereço IPv4" do adaptador Wi-Fi |
| Mac | `ipconfig getifaddr en0` | O próprio resultado |
| Linux | `hostname -I` | O primeiro endereço |

| Onde o app roda | Valor |
|---|---|
| Celular com Expo Go | `http://<IP do computador>:8080` |
| Emulador Android | `http://10.0.2.2:8080` |
| Navegador (versão web) | `http://localhost:8080` |

## 3. Execute

```bash
npx expo start
```

Escaneie o QR code que aparece no terminal:
- **Android:** pelo próprio Expo Go.
- **iOS:** pela câmera do iPhone.

Para abrir a versão web, aperte `w` no terminal.

**Sempre que mudar o `.env`**, reinicie limpando o cache. As variáveis são embutidas no código e o Expo pode continuar usando o valor antigo:

```bash
npx expo start -c
```

## Rodando só o app com Docker

Na raiz do projeto, com o `.env` da raiz preenchido (veja o README principal):

```bash
docker compose up --build app
docker compose logs -f app
```

O segundo comando mostra o QR code. Nesse modo, alterações no código só aparecem depois de rodar o `--build` de novo. Para desenvolver, prefira o `npx expo start`.

## Problemas comuns

| Problema | O que fazer |
|---|---|
| `Failed to connect to localhost:8080` | O `EXPO_PUBLIC_API_BASE_URL` está com `localhost`. Troque pelo IP do computador e rode `npx expo start -c` |
| O celular não conecta mesmo com o IP certo | O firewall do computador está bloqueando. Libere as portas `8080` e `8081`. Teste abrindo `http://<IP>:8080` no navegador do celular |
| O Expo Go diz que o projeto é incompatível | Atualize o Expo Go na loja de apps |
| Parou de funcionar de um dia para o outro | O IP do computador mudou. Confira de novo e atualize o `.env` |
