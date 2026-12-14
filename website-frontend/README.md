# AgroSlot — Website

Site do **AgroSlot**, feito com React, TypeScript e Vite. Tem duas páginas:

| Rota | Página |
|---|---|
| `/` | Landing page do projeto |
| `/redefinir-senha?token=...` | Formulário de nova senha, aberto pelo link do e-mail de recuperação |

## Requisitos

- **Node.js 20** ou mais recente
- A API (`crud-api-backend`) rodando, para a página de redefinição de senha

## 1. Instale as dependências

Na pasta `website-frontend`:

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
VITE_API_URL=http://localhost:8080
```

## 3. Execute

```bash
npm run dev
```

O site abre em `http://localhost:5173`. Depois de mudar o `.env`, pare (`Ctrl+C`) e rode de novo.

Para a API aceitar as requisições do site, o `WEBSITE_URL` da API precisa ser exatamente `http://localhost:5173`.

### Testar a redefinição de senha

1. No app, use "Esqueci minha senha".
2. Abra o link que chega no e-mail. Ele aponta para `http://localhost:5173/redefinir-senha?token=...`.

Abrir `/redefinir-senha` sem token redireciona para a página inicial.

### Versão de produção

```bash
npm run build
npm run preview
```

O `build` gera os arquivos em `dist/`, e o `preview` serve essa versão em `http://localhost:4173`.

## Rodando só o site com Docker

Na raiz do projeto:

```bash
docker compose up --build website
```

O site fica em `http://localhost:5173`. Nesse modo, alterações no código só aparecem depois de rodar o `--build` de novo.
