# Sobre o projeto

LabReserva organiza a agenda de laboratórios do campus. Alunos solicitam horários e cancelam suas reservas dentro do prazo. Professores fazem reservas confirmadas e recorrentes. Administradores também aprovam ou recusam solicitações, mantêm os laboratórios, cancelam reservas e acompanham indicadores.

## Tecnologias

- Java 17 ou superior, Jakarta Servlet 6.1, JSP e Tomcat 11
- MySQL 8, JDBC Connector/J 9.2.0 e pool de conexões do Tomcat
- JSTL 3.0.1, Gson 2.11.0 e Maven 3
- Postman Collection v2.1

## Como executar

1. Execute `schema.sql` como administrador do MySQL em uma instância de desenvolvimento. O script cria o banco `labreserva` e popula dados fictícios. Crie um usuário local `labreserva` e conceda SELECT, INSERT e UPDATE nas tabelas desse banco.
2. Copie o JAR do Connector/J para `CATALINA_BASE/lib`. Configure o segredo do banco como propriedade Java `labreserva.db.password` nas opções de inicialização do Tomcat. O recurso JNDI está em `src/main/webapp/META-INF/context.xml`. Ajuste host, porta e usuário ao ambiente de execução.
3. Rode `mvn clean package` e copie `target/labreserva.war` para `CATALINA_BASE/webapps`. Abra `http://localhost:8080/labreserva/login`.
4. Use as contas fictícias abaixo com a senha de demonstração `LabReservaDemo2026!`. Os hashes usam PBKDF2-HMAC-SHA256 com sal independente.

| Perfil | Contas de demonstração |
| --- | --- |
| Admin | admin@labreserva.test |
| Professor | ana@labreserva.test, bruno@labreserva.test |
| Aluno | carla@labreserva.test, daniel@labreserva.test, elisa@labreserva.test |

### Importador

Após compilar, execute a classe `br.edu.ifsp.labreserva.cli.ImportadorReservas` com `target/classes` e o JAR do Connector/J no classpath. Passe o caminho do CSV e o e-mail de um administrador. A senha pode ser fornecida pelo console ou pela variável `LABRESERVA_ADMIN_PASSWORD`. Defina `LABRESERVA_DB_PASSWORD`, e se necessário `LABRESERVA_DB_URL` e `LABRESERVA_DB_USER`.

O cabeçalho é `laboratorioId,data,inicio,fim,participantes,finalidade`. Use data ISO (`AAAA-MM-DD`) e horas no formato `HH:mm`. Campos com vírgulas podem ser escritos entre aspas duplas. Cada linha é processada independentemente e passa pelas mesmas regras da criação de uma reserva avulsa via web.

## Arquitetura

Os Page Controllers recebem os formulários e encaminham para JSPs protegidos em WEB-INF. Um envio válido redireciona com 303 e uma confirmação de uso único. O Front Controller resolve as rotas da API em Commands e usa DTOs para a entrada e a saída. A agenda pública expõe apenas data, início e fim das faixas ocupadas.

O filtro de encoding aplica UTF-8. A auditoria vem em seguida para registrar também bloqueios dos filtros posteriores. A autenticação consulta a sessão existente. A autorização verifica o perfil das rotas administrativas depois da autenticação. O listener registra a conexão na subida e mantém o contador de sessões.

Os serviços recebem o usuário autenticado e coordenam validadores e DAOs JDBC. Em criação, recorrência e aprovação, a transação bloqueia a linha do laboratório para serializar alterações que podem disputar a mesma faixa. A criação por aluno também bloqueia seu cadastro para impedir que pedidos simultâneos o façam ultrapassar o limite de duas reservas. Ocorrências recorrentes são validadas em conjunto antes da inserção. O prazo de 30 dias é aplicado a cada ocorrência.

A aplicação web usa o pool JNDI. Cada operação fecha a conexão e uma falha dentro de uma transação aciona rollback. O importador roda em um processo independente e usa DriverManager com configurações do ambiente.

A sessão guarda o perfil autenticado e expira em 30 minutos. O último laboratório e o e-mail escolhido para lembrança ficam em cookies de 30 dias, pois são preferências que devem persistir entre sessões.

## API e Postman

Importe a coleção e o ambiente em `postman/`. Selecione o ambiente, ajuste `baseUrl` e execute a coleção em ordem no Collection Runner com o armazenamento de cookies habilitado. Use uma base inicializada pelo script e sem os dados deixados por uma execução anterior. Comece com o cookie de sessão limpo. O teste troca de perfil por login e logout e valida respostas de sucesso e os erros 400, 401, 403, 404, 409 e 422.

### Verificação local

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
