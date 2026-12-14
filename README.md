# 3D Print Hub — Back-End

API REST da **3D Print Hub**, uma loja online de impressão 3D: catálogo de produtos, carrinho e encomendas, pedidos personalizados com upload de ficheiros 3D, gestão de utilizadores e painel de administração.

Projeto da UC Laboratório de Projeto (CTeSP em Desenvolvimento Web e Dispositivos Móveis, ESTG — P.Porto).

## Equipa (Back-End)

| Elemento | Área | Papel |
| --- | --- | --- |
| Miguel Pinto | Utilizadores, segurança e notificações | Líder e Scrum Master do back-end; DevOps e Azure |
| Renato Moreira | Catálogo, materiais, stock e estatísticas | Administração da base de dados |
| Bruno Gonçalo | Pedidos de impressão personalizada | Qualidade (Postman, relatório de bugs) |
| Sandro Rocha | Carrinho, encomendas, pagamentos e fila de produção | Documentação da API (Swagger) |

## Versão online

| | Endereço |
| --- | --- |
| API | https://printhub-api-b3gvajhde8bfg4hy.belgiumcentral-01.azurewebsites.net |
| Swagger UI | https://printhub-api-b3gvajhde8bfg4hy.belgiumcentral-01.azurewebsites.net/swagger-ui.html |
| Front-End | https://3dprinthub-front.azurewebsites.net |

### Contas de demonstração

| Perfil | Email | Palavra-passe |
| --- | --- | --- |
| Administrador | `admin@printhub.pt` | `password123` |
| Cliente | `cliente@printhub.pt` | `password123` |
| Administrador (dados finais) | `demo.admin@3dprinthub.pt` | `Admin#Demo2026` |
| Cliente (dados finais) | `demo.cliente1@3dprinthub.pt` | `Cliente1#Demo2026` |
| Cliente (dados finais) | `demo.cliente2@3dprinthub.pt` | `Cliente2#Demo2026` |

As contas `demo.*` são criadas pela migração `V2026_12_06_1500__dados_demonstracao_finais.sql`, que também acrescenta 18 encomendas em todos os estados (`PENDING_PAYMENT`, `PAID`, `PRINTING`, `COMPLETED`, `SHIPPED` e `CANCELLED`), 3 pedidos personalizados (`PENDING`, `APPROVED` e `REJECTED`), 6 notificações e stock às cores. São contas só de demonstração.

A API está alojada no plano gratuito (F1) do Azure App Service. Depois de cerca de 20 minutos sem pedidos, a aplicação adormece e o primeiro pedido seguinte pode demorar uns 30 segundos a responder.

## Tecnologias

- Java 21 e Spring Boot 4 (Web MVC, Data JPA, Validation, Security)
- Autenticação com JWT (Spring Security OAuth2 Resource Server), palavras-passe com BCrypt
- MySQL 8.4 (Azure Database for MySQL — Flexible Server)
- Flyway para as migrações da base de dados
- springdoc-openapi (Swagger UI)
- JUnit 5 e Mockito
- Maven (com Maven Wrapper incluído)
- GitHub Actions (CI) e Azure App Service (produção)

## Pré-requisitos

| Ferramenta | Versão | Notas |
| --- | --- | --- |
| Java (JDK) | 21 ou superior | `java -version` |
| Maven | 3.9 ou superior | Opcional: o projeto inclui o Maven Wrapper (`mvnw` / `mvnw.cmd`) |
| MySQL | 8.x | A equipa usa o servidor no Azure; também funciona um MySQL local com SSL ativo |
| Git | qualquer versão recente | |

Para usar o servidor MySQL do Azure, o IP público do teu computador tem de estar autorizado na firewall do servidor (portal Azure → `mysql-3dprinthub` → **Rede** → **Adicionar o endereço IP do cliente atual**).

## Variáveis de ambiente

A aplicação não guarda credenciais no código: lê tudo de variáveis de ambiente.

| Variável | Obrigatória | Descrição | Valor por defeito |
| --- | --- | --- | --- |
| `DB_HOST` | Sim | Servidor MySQL (ex.: `mysql-3dprinthub.mysql.database.azure.com`) | — |
| `DB_NAME` | Não | Nome da base de dados | `loja_dev` |
| `DB_USER` | Sim | Utilizador da aplicação (leitura e escrita de dados) | — |
| `DB_PASSWORD` | Sim | Palavra-passe do `DB_USER` | — |
| `DB_MIGRATION_USER` | Sim | Utilizador com permissões para criar e alterar tabelas (usado pelo Flyway) | — |
| `DB_MIGRATION_PASSWORD` | Sim | Palavra-passe do `DB_MIGRATION_USER` | — |
| `JWT_SECRET` | Sim | Chave para assinar os tokens JWT (mínimo 32 caracteres) | — |
| `CORS_ALLOWED_ORIGINS` | Não | Endereços do front-end autorizados, separados por vírgula | `http://localhost:5173` |
| `FRONTEND_URL` | Não | Endereço do front-end usado nos links de recuperação da palavra-passe | `http://localhost:5173` |
| `APP_UPLOADS_DIR` | Não | Pasta onde são guardados os ficheiros 3D enviados | `uploads` |

As credenciais da base de dados são partilhadas pela equipa por canal privado e **nunca** devem ser colocadas no repositório.

Para gerar uma chave `JWT_SECRET` nova no PowerShell (fica copiada para a área de transferência):

```powershell
$b = New-Object byte[] 48; [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($b); [Convert]::ToBase64String($b) | Set-Clipboard
```

## Executar localmente

### 1. Clonar o repositório

```bash
git clone https://github.com/BrunoGoncalo101/3DPrintHub_BackEnd.git
cd 3DPrintHub_BackEnd
```

### 2. Definir as variáveis de ambiente

**No IntelliJ IDEA (recomendado):** abrir o projeto (botão direito no `pom.xml` → **Add as Maven Project**), ir a **Run → Edit Configurations → PrinthubApplication → Environment variables** e acrescentar as variáveis da tabela acima. Manter **Store as project file** desligado, para as credenciais não irem para o repositório.

**No PowerShell** (válidas só para a janela aberta):

```powershell
$env:DB_HOST = "mysql-3dprinthub.mysql.database.azure.com"
$env:DB_USER = "<utilizador>"
$env:DB_PASSWORD = "<palavra-passe>"
$env:DB_MIGRATION_USER = "<utilizador-migracoes>"
$env:DB_MIGRATION_PASSWORD = "<palavra-passe-migracoes>"
$env:JWT_SECRET = "<chave-gerada>"
```

**No Linux / macOS:**

```bash
export DB_HOST=mysql-3dprinthub.mysql.database.azure.com
export DB_USER=<utilizador>
# ... restantes variáveis
```

### 3. Arrancar a aplicação

Com o Maven Wrapper (não precisa de Maven instalado):

```powershell
# Windows
.\mvnw.cmd spring-boot:run
```

```bash
# Linux / macOS
./mvnw spring-boot:run
```

Ou, com o Maven instalado:

```bash
mvn spring-boot:run
```

No arranque, o Flyway aplica automaticamente as migrações em falta. A aplicação está pronta quando aparecer `Started PrinthubApplication` no log.

- API: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html
- Especificação OpenAPI: http://localhost:8080/v3/api-docs

### 4. Testar no Swagger

1. `POST /auth/register` para criar uma conta.
2. `POST /auth/login` e copiar o valor de `token` da resposta.
3. Carregar em **Authorize** no topo do Swagger e colar o token.

Para tornar uma conta administradora, um administrador usa `PATCH /admin/users/{id}/profile` com o perfil `ADMIN`. Numa base de dados sem nenhum administrador, o primeiro tem de ser criado em SQL:

```sql
UPDATE utilizadores SET perfil = 'ADMIN' WHERE email = '<email>';
```

O perfil é lido da base de dados em cada pedido, por isso a alteração tem efeito imediato, sem novo login.

## Testes

```powershell
# Windows
.\mvnw.cmd test
```

```bash
# Linux / macOS
./mvnw test
# ou
mvn test
```

Os testes unitários e de integração usam mocks e **não precisam de ligação à base de dados nem de variáveis de ambiente**. O teste `contextLoads` está desativado de propósito, porque precisaria de uma base de dados real.

A coleção do Postman com os endpoints está em `docs/`.

## Gerar o `.jar`

```powershell
.\mvnw.cmd -B package -DskipTests
```

O ficheiro fica em `target/printhub-0.0.1-SNAPSHOT.jar` e pode ser executado com:

```bash
java -jar target/printhub-0.0.1-SNAPSHOT.jar
```

## Base de dados e migrações

As migrações estão em `src/main/resources/db/migration` e seguem o formato:

```
V2026_MM_DD_HHMM__descricao_curta.sql
```

Regras da equipa:

- A data e a hora no nome correspondem ao momento em que a migração foi criada.
- **Nunca** alterar uma migração que já tenha sido aplicada. Para corrigir algo, criar uma migração nova.
- Ninguém altera tabelas à mão. O Hibernate está em `ddl-auto=validate`: confirma que as entidades batem certo com as tabelas, mas nunca as altera.
- Depois de fazer `pull` de uma migração nova, fazer merge da `main` na branch de trabalho antes de arrancar o backend.

| Base de dados | Uso |
| --- | --- |
| `loja_dev` | Desenvolvimento da equipa |
| `loja_demo` | Versão online (Azure) e apresentações |

## Segurança

- Rotas públicas: Swagger, `/auth/**` (registo, login e recuperação da palavra-passe), `GET` do catálogo (`/products`, `/categories`, `/materials`, `/colors`, `/images`) e compra como convidado (`POST /orders/guest`).
- `/admin/**` e a aprovação, rejeição e produção dos pedidos personalizados (`PATCH /custom-requests/**`): só administradores.
- Restantes rotas: exigem sessão iniciada (cabeçalho `Authorization: Bearer <token>`).
- Contas bloqueadas por um administrador recebem `403` no login e em todos os pedidos, mesmo com um token válido.
- As ações de escrita em `/admin/**` ficam registadas na auditoria (`GET /admin/audit-logs`).

Todos os erros seguem o mesmo formato:

```json
{ "error": "Mensagem legível", "code": 401 }
```

## Publicação no Azure

A API corre no Azure App Service (Linux, Java 21) e liga-se ao Azure Database for MySQL. As variáveis de ambiente da tabela acima estão configuradas em **printhub-api → Definições → Variáveis de ambiente**, com `DB_NAME=loja_demo`, mais estas definições próprias do App Service:

| Variável | Valor | Para quê |
| --- | --- | --- |
| `SERVER_PORT` | `80` | Porta usada pelo App Service |
| `APP_UPLOADS_DIR` | `/home/uploads` | Pasta persistente para os ficheiros 3D |
| `JAVA_OPTS` | `-XX:TieredStopAtLevel=1` | Arranque mais rápido no plano F1 |
| `WEBSITES_CONTAINER_START_TIME_LIMIT` | `1800` | Tempo máximo de arranque (segundos) |
| `SPRING_MAIN_LAZY_INITIALIZATION` | `true` | Reduz o processamento no arranque |

Publicação manual com a Azure CLI:

```powershell
az login --tenant renatastico1gmail.onmicrosoft.com
.\mvnw.cmd -B package -DskipTests
az webapp deploy --resource-group rg-3dprinthub --name printhub-api --src-path target\printhub-0.0.1-SNAPSHOT.jar --type jar
```

Para acompanhar o arranque:

```powershell
az webapp log tail -n printhub-api -g rg-3dprinthub
```

O plano F1 tem um limite de 60 minutos de processador por dia. Se for atingido, a API fica indisponível até à reposição diária (meia-noite UTC).

## Integração contínua

| Workflow | Quando corre | O que faz |
| --- | --- | --- |
| `.github/workflows/backend-ci.yml` | Push e pull requests | Compila o projeto e corre os testes |
| `.github/workflows/backend-deploy.yml` | Push para a `main` | Gera o `.jar` e publica-o no Azure App Service |

## Organização do código

```
src/main/java/pt/utp/estg/pp/printhub/
├── config/       Segurança, JWT, CORS e auditoria
├── controller/   Endpoints REST
├── dto/          Objetos de pedido e resposta
├── entity/       Entidades JPA
├── exception/    Exceções e tratamento global de erros
├── model/        Enumerações (perfis, estados)
├── repository/   Repositórios Spring Data
└── service/      Lógica de negócio
src/main/resources/
├── application.properties
└── db/migration/ Migrações Flyway
```

## Fluxo de trabalho Git

- Ninguém trabalha diretamente na `main`: uma branch por tarefa.
- Branches no formato `tipo/<nº-do-item>-descricao`, por exemplo `feat/100-admin-users` ou `fix/flyway-migration-versions`.
- Commits com a referência ao item do Azure Boards, por exemplo `feat(auth): add password reset AB#80`, para ficarem ligados automaticamente.
- Prefixos: `feat`, `fix`, `docs`, `test`, `ci`, `refactor`, `chore`.
- Antes de cada merge na `main`, correr os testes (`mvnw test`).
