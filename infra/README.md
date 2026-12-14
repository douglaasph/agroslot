# AgroSlot — Infra

Serviços de apoio usados pela API (`crud-api-backend`):

| Pasta | Serviço | Para que serve |
|---|---|---|
| `database` | PostgreSQL 16 | Banco de dados |
| `bucket` | MinIO | Armazenamento das fotos das plantas |

## Requisitos

- **Docker** com o Docker Compose (Docker Desktop no Windows e no Mac)

## PostgreSQL

### Subir

```bash
cd infra/database
docker compose up -d
```

| Campo | Valor |
|---|---|
| Host | `localhost` |
| Porta | `5432` |
| Banco | `agroslot_db` |
| Usuário | `agroslot_user` |
| Senha | `agroslot_pass_dev` |

As tabelas são criadas pelo `schema.sql` **apenas na primeira vez**, quando o volume ainda está vazio. Se você mudar o `schema.sql`, precisa recriar o banco.

### Recriar do zero

**Isso apaga todos os dados do banco.**

```bash
docker compose down -v
docker compose up -d
```

## MinIO

### Subir

```bash
cd infra/bucket
docker compose up -d
```

| Campo | Valor |
|---|---|
| API | `http://localhost:9000` |
| Console web | `http://localhost:9001` |
| Usuário | `minioadmin` |
| Senha | `minioadmin123` |

### Criar o bucket (só na primeira vez)

O bucket não é criado automaticamente:

1. Abra o console em `http://localhost:9001` e entre com as credenciais acima.
2. Vá em **Buckets → Create Bucket**.
3. Crie um bucket chamado `agroslot.images`.

Os arquivos ficam salvos em `infra/bucket/docs`, que é ignorado pelo Git.

## Comandos úteis

Rode dentro da pasta do serviço (`database` ou `bucket`):

```bash
docker compose ps        # mostra se está rodando
docker compose logs -f   # acompanha os logs
docker compose down      # para o serviço (os dados continuam salvos)
```

## Observação

O `docker-compose.yml` da raiz do projeto sobe esses mesmos serviços, com os mesmos nomes de container e os mesmos dados. Use um ou outro: se tentar subir os dois ao mesmo tempo, dá conflito de nome e de porta.
