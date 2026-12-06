# LabReserva

Sistema web para organizar a agenda e as reservas dos laboratórios do campus.

## Estrutura

- **`LabReserva-local/`** — versão de desenvolvimento local com Java 17, JSP/JSTL, Tomcat 11 e MySQL 8 via JDBC.
- **`LabReserva-render-mongo/`** — versão hospedada com Java 17, JSP/JSTL, Tomcat 11 em Docker e MongoDB Atlas.

As versões são independentes e não sincronizam os bancos de dados. O projeto local continua adequado para desenvolvimento e testes com MySQL; a versão Render usa MongoDB.

## Publicação no Render

O `render.yaml` deste repositório configura um Web Service Docker usando `LabReserva-render-mongo/` como diretório raiz.

1. Conecte este repositório ao Render e crie o Blueprint.
2. Informe `MONGODB_URI` e `LABRESERVA_SEED_PASSWORD` no painel do Render. Não coloque esses valores no Git.
3. O banco utilizado pelo serviço é `labreserva_render`, separado de outras bases que possam existir no cluster Atlas.
4. A primeira inicialização cria os dados fictícios de demonstração em uma base vazia. Use uma senha de demonstração exclusiva com pelo menos 12 caracteres.

A instância Render está configurada para o plano gratuito. Serviços gratuitos podem entrar em suspensão após períodos sem tráfego.

## Testes

Cada versão contém sua documentação e coleção Postman. Para testar a versão hospedada, configure `baseUrl` com o domínio HTTPS gerado pelo Render e `senhaDemo` com a senha definida em `LABRESERVA_SEED_PASSWORD`.

## Autores

- Eduardo Silva
- Leonardo Martins

Prontuários e contribuições individuais: a confirmar pelos autores.
