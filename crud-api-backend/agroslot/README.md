# AgroSlot — CRUD API Backend

API principal do **AgroSlot**. Cuida do cadastro e login de usuários (JWT), das plantações, das plantas e do histórico de fotos. As imagens vão para o MinIO, e o diagnóstico é pedido ao `ml-service-backend`.

| Item | Valor |
|---|---|
| Linguagem | Java 21 |
| Framework | Spring Boot 4.1.1 |
| Build | Maven (wrapper incluso: `mvnw`) |
| Porta | `8080` |

## Requisitos

- **JDK 21** ou mais recente
- **Docker**, para subir o PostgreSQL e o MinIO
- **Serviço de IA** (`ml-service-backend`) rodando, para o diagnóstico das fotos
- Opcional: uma conta de e-mail com SMTP (por exemplo, Gmail com [senha de app](https://myaccount.google.com/apppasswords)). Sem ela a API funciona, só o envio de e-mails falha.

## 1. Suba as dependências

A API precisa do PostgreSQL e do MinIO. Veja como subir os dois no [`infra/README.md`](../../infra/README.md).

O serviço de IA está explicado no [`ml-service-backend/README.md`](../../ml-service-backend/README.md).

## 2. Configure o `.env`

Na pasta `crud-api-backend/agroslot`:

| Sistema | Comando |
|---|---|
| Linux / Mac | `cp .env.example .env` |
| Windows (PowerShell) | `Copy-Item .env.example .env` |

Preencha os valores que faltam (veja a tabela de [variáveis de ambiente](#variáveis-de-ambiente)). Os segredos (`APP_JWT_SECRET` e `PASSWORD_RESET_SECRET`) podem ser gerados com:

| Sistema | Comando |
|---|---|
| Linux / Mac | `openssl rand -base64 48` |
| Windows (PowerShell) | `[Convert]::ToBase64String((1..48 \| ForEach-Object { Get-Random -Maximum 256 }))` |

A API lê o `.env` **da pasta em que é executada**. Por isso, rode sempre a partir de `crud-api-backend/agroslot`. No IntelliJ, confira se o *Working directory* da configuração de execução aponta para essa pasta.

## 3. Execute

| Sistema | Comando |
|---|---|
| Linux / Mac | `./mvnw spring-boot:run` |
| Windows | `.\mvnw.cmd spring-boot:run` |

Quando aparecer `Started AgroslotApplication`, a API está em `http://localhost:8080`.

Pelo IntelliJ, basta rodar a classe `AgroslotApplication`.

### Gerar o JAR

```bash
./mvnw clean package -DskipTests
java -jar target/agroslot-0.0.1-SNAPSHOT.jar
```

No Windows, use `.\mvnw.cmd` no lugar de `./mvnw`.

## 4. Confira se subiu

```bash
curl -i -X POST http://localhost:8080/auth/register -H "Content-Type: application/json" -d "{\"nome\":\"Usuario de Teste\",\"email\":\"teste@exemplo.com\",\"password\":\"Senha@123\"}"
```

Resposta esperada: `201 Created`. No PowerShell, use `curl.exe` no lugar de `curl`.

## Rodando só a API com Docker

Na raiz do projeto, com o `.env` da raiz preenchido (veja o README principal):

```bash
docker compose up --build backend
```

Isso sobe também o PostgreSQL, o MinIO e o serviço de IA, que são as dependências da API.

## Variáveis de ambiente

**Obrigatórias** (a API não sobe sem elas):

| Variável | Para que serve |
|---|---|
| `DB_USER` / `DB_PASSWORD` | Usuário e senha do PostgreSQL |
| `MINIO_ACCESS_KEY` / `MINIO_SECRET_KEY` | Credenciais do MinIO |
| `APP_JWT_SECRET` | Segredo dos tokens de login (Base64, mínimo de 32 bytes) |
| `PASSWORD_RESET_SECRET` | Segredo do token do link de redefinição de senha |
| `WEBSITE_URL` | Endereço do site. Liberado no CORS e usado no link de redefinição de senha (`<WEBSITE_URL>/redefinir-senha?token=...`) |
| `EXPO_URL` | Endereço da versão web do app, liberado no CORS |
| `ML_SERVICE_URL` | Endereço do serviço de IA |

**Com valor padrão:**

| Variável | Padrão | Observação |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/agroslot_db` | |
| `MINIO_URL` | `http://localhost:9000` | Endereço que a API usa para enviar as imagens |
| `MINIO_PUBLIC_URL` | `http://localhost:9000` | Endereço usado nos links das imagens. Para o celular conseguir abrir, use o IP do computador (ex.: `http://192.168.0.10:9000`) |
| `MINIO_BUCKET_NAME` | `agroslot.images` | O bucket precisa existir |
| `APP_JWT_EXPIRATION_MS` | `86400000` (24 h) | |
| `MAIL_HOST` / `MAIL_PORT` | `localhost` / `1025` | |
| `MAIL_USER` / `MAIL_PASSWORD` | vazio | |
| `MAIL_FROM` | `nao-responda@ecoa.com` | |
| `JPA_SHOW_SQL` | `true` | Mostra as queries no log |

## Problemas comuns

| Erro | Causa |
|---|---|
| `Could not resolve placeholder '...'` | Falta essa variável no `.env`, ou a API foi executada de outra pasta |
| `http://${ML_SERVICE_URL} is malformed` | `ML_SERVICE_URL` não está definida |
| `Connection refused` na porta `5432` | O PostgreSQL não está rodando |
| `Schema-validation: missing table` | O banco não tem as tabelas. A API não cria tabelas (`ddl-auto=validate`), elas vêm do `infra/database/schema.sql` |
| Upload de imagem falha | O bucket do MinIO não existe |
