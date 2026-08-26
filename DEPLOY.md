# Deploy — Portal VidaMais

Backend (Spring Boot + MySQL) na **Railway**, frontend (Angular) na **Vercel**.

| Peça | Repositório | Plataforma |
|---|---|---|
| Backend | `wesleydearaujoteixeira/AgendamentoHospitalar` (pasta `consultas`) | Railway |
| Banco | — | Railway (MySQL gerenciado) |
| Frontend | `wesleydearaujoteixeira/AgendamentoHospitalar-Front` | Vercel |

## 1. Backend na Railway

O serviço faz build pelo `consultas/Dockerfile` (multi-stage, Java 21).
**Root Directory do serviço precisa ser `consultas`.**

### Variáveis de ambiente

| Variável | Valor | Obrigatória |
|---|---|---|
| `SPRING_DATASOURCE_URL` | `jdbc:mysql://${{MySQL.MYSQLHOST}}:${{MySQL.MYSQLPORT}}/${{MySQL.MYSQLDATABASE}}` | sim |
| `DB_USERNAME` | `${{MySQL.MYSQLUSER}}` | sim |
| `DB_PASSWORD` | `${{MySQL.MYSQLPASSWORD}}` | sim |
| `JWT_SECRET` | string aleatória, **mínimo 32 caracteres** | sim |
| `GOOGLE_CLIENT_ID` | client ID do Google Cloud | sim |
| `GOOGLE_CLIENT_SECRET` | client secret do Google Cloud | sim |
| `APP_FRONTEND_URL` | URL da Vercel, ex. `https://portal-vidamais.vercel.app` | sim |
| `APP_CORS_ALLOWED_ORIGINS` | mesma URL da Vercel (aceita várias, separadas por vírgula) | sim |
| `PORT` | injetada pela Railway — **não definir manualmente** | não |

As referências `${{MySQL.*}}` são a sintaxe da Railway para apontar para o
serviço de banco; ajuste o nome `MySQL` se o serviço tiver outro nome.

## 2. Frontend na Vercel

`vercel.json` já define build, output (`dist/agendamento-hospitalar-front/browser`)
e o rewrite de SPA que evita 404 ao dar F5 em rotas do Angular.

A URL do backend **não** é variável de ambiente: ela é compilada no bundle via
`src/environments/environment.prod.ts`. Depois que o backend subir, troque o
placeholder pela URL real da Railway e refaça o deploy:

```ts
// src/environments/environment.prod.ts
apiUrl: 'https://SEU-BACKEND.up.railway.app',
```

## 3. Google OAuth (Google Cloud Console)

Em *APIs & Services → Credentials → OAuth 2.0 Client ID*:

- **Authorized redirect URIs** → adicionar
  `https://SEU-BACKEND.up.railway.app/login/oauth2/code/google`
- **Authorized JavaScript origins** → adicionar
  `https://SEU-FRONT.vercel.app`

Sem isso o login com Google devolve `redirect_uri_mismatch`.

## 4. Ordem correta

1. Subir o **MySQL** na Railway.
2. Subir o **backend** com as variáveis acima (`APP_FRONTEND_URL` pode ficar
   provisório e ser corrigido no passo 5).
3. Anotar a URL pública do backend.
4. Atualizar `environment.prod.ts` com essa URL e subir o **frontend** na Vercel.
5. Voltar na Railway e corrigir `APP_FRONTEND_URL` e `APP_CORS_ALLOWED_ORIGINS`
   com a URL final da Vercel.
6. Cadastrar as URLs no Google Cloud Console (passo 3).

## Rodando local

Nada mudou: todos os valores têm default de desenvolvimento.

```bash
docker compose up --build      # MySQL + backend
cd ../AgendamentoHospitalar-Front && npm start   # Angular em :4200
```
