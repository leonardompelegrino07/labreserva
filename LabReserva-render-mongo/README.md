# Sobre o projeto

LabReserva organiza a agenda de laboratórios do campus. Alunos solicitam horários e cancelam suas reservas dentro do prazo. Professores fazem reservas confirmadas e recorrentes. Administradores também aprovam ou recusam solicitações, mantêm os laboratórios, cancelam reservas e acompanham indicadores.

## Tecnologias e arquitetura da versão hospedada

Java 17, Jakarta Servlet 6.1, JSP/JSTL, Gson, Maven, Tomcat 11 em Docker e MongoDB Atlas (driver Java síncrono 5.2.1). Os controllers, DTOs, filtros, validadores e regras de negócio do projeto original foram mantidos. Os DAOs foram adaptados para coleções `usuarios`, `laboratorios`, `reservas` e `controle`. IDs numéricos são preservados por contadores. Transações MongoDB e um documento de controle serializam mutações, incluindo a verificação de conflitos e recorrências. O dashboard utiliza os dados dessas coleções. O banco deve suportar transações multidocumento.

## Publicação no Render

1. Crie um cluster no [MongoDB Atlas](https://www.mongodb.com/atlas), com suporte a transações, e um usuário de banco com acesso `readWrite` ao banco exclusivo `labreserva`. Configure a lista de IPs permitidos com os IPs de saída do Render. Copie a URI de conexão para Java; codifique caracteres especiais na senha da URI.
2. Envie o conteúdo **desta pasta** a um repositório Git. No [Render](https://dashboard.render.com/), crie um Web Service Docker a partir desse repositório ou importe o Blueprint `render.yaml`. Se usar o repositório com ambas as versões, informe `LabReserva-render-mongo` como Root Directory ao criar o Web Service manualmente.
3. Configure os segredos `MONGODB_URI` e `LABRESERVA_SEED_PASSWORD` (senha exclusiva de pelo menos 12 caracteres) no painel do Render. `MONGODB_DATABASE` é opcional e tem padrão `labreserva`. Não publique segredos no Git.
4. Inicie o deploy. O Docker compila o WAR e o Tomcat disponibiliza a aplicação na raiz do domínio. Abra `/login`. O health check usa essa rota. O seed inicial cria 4 laboratórios, 6 usuários e 8 reservas fictícias, apenas uma vez, em uma transação. Utilize um banco vazio exclusivo para a primeira execução.
5. Entre com uma das contas abaixo. Todas usam a senha inicial escolhida em `LABRESERVA_SEED_PASSWORD`, não a senha pública original. Essas contas são fictícias e destinadas à demonstração privada; não compartilhe a senha administrativa em uma publicação pública. Alterar a variável após o seed não redefine as senhas já gravadas.

| Perfil | Contas de demonstração |
| --- | --- |
| Admin | admin@labreserva.test |
| Professor | ana@labreserva.test, bruno@labreserva.test |
| Aluno | carla@labreserva.test, daniel@labreserva.test, elisa@labreserva.test |

### Importador CSV

Após `mvn package dependency:copy-dependencies`, defina `MONGODB_URI`, `MONGODB_DATABASE` e `LABRESERVA_ADMIN_PASSWORD` no ambiente e execute (Linux/macOS):

```sh
java -cp 'target/classes:target/dependency/*' br.edu.ifsp.labreserva.cli.ImportadorReservas arquivo.csv admin@labreserva.test
```

O importador utiliza o banco já inicializado. Cabeçalho: `laboratorioId,data,inicio,fim,participantes,finalidade`. Data ISO e hora HH:mm; cada linha é independente.

O `schema.sql`, o `context-mysql-original.xml` e o `README-original-mysql.md` permanecem como referência histórica e não são necessários para o deploy MongoDB.

## API e Postman

Importe a coleção e o ambiente em `postman/`. Selecione o ambiente, ajuste `baseUrl` para o domínio HTTPS do Render (sem `/labreserva`) e `senhaDemo` para a senha inicial escolhida e execute a coleção em ordem no Collection Runner com o armazenamento de cookies habilitado. Use uma base de teste inicializada pelo seed e sem os dados deixados por uma execução anterior. Comece com o cookie de sessão limpo. O teste troca de perfil por login e logout e valida respostas de sucesso e os erros 400, 401, 403, 404, 409 e 422.

### Verificação histórica (versão MySQL original)

A coleção foi executada no Newman contra Tomcat 11.0.15 e MySQL 8, com 26 requisições e 38 verificações aprovadas. [Resultado da execução](postman/resultado-newman.png).

Também foram verificados o conflito entre duas reservas simultâneas, a ausência de inserções parciais quando uma recorrência falha, e a continuação da importação após uma linha inválida.

## Telas

- `/login` — [autenticação](telas/login.png)
- `/agenda` — [grade e seleção de laboratório e semana](telas/agenda.png)
- `/reservas/nova` — [solicitação ou reserva recorrente](telas/nova-reserva.png)
- `/minhas-reservas` — [consulta e cancelamento](telas/minhas-reservas.png)
- `/admin/pendentes` — [aprovação e recusa](telas/pendentes.png)
- `/admin/laboratorios` — [cadastro, edição e ativação](telas/laboratorios.png)
- `/admin/dashboard` — [indicadores agregados](telas/dashboard.png)

## Autores

- Eduardo Silva
- Leonardo Martins

Prontuários e contribuições individuais: a confirmar pelos autores.


As imagens e resultados Newman incluídos são registros da versão original, anteriores à atualização visual e à migração.
