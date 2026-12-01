# Leque de Vagas - API

API REST acadêmica para cadastro e consulta de vagas de tecnologia. O projeto
integra as quatro frentes: vagas, empresas, pessoas, candidaturas, busca,
paginação e estatísticas.

## Tecnologias

- Java 21
- Spring Boot
- Spring Web
- Spring Data JPA
- Jakarta Bean Validation
- PostgreSQL no Supabase (H2 em memória na suíte local)
- Maven Wrapper
- JUnit e MockMvc

## Divisão das frentes

| Frente | Responsabilidade | Integrante |
| --- | --- | --- |
| 1 | Vaga | Davi (`Davi-Carneiro-Dev`) |
| 2 | Empresa | Carlos (`Carlos-Andre-2006`) |
| 3 | Pessoa e candidatura | Davi (`Davi-Carneiro-Dev`) |
| 4 | Busca e estatísticas | Carlos (`Carlos-Andre-2006`) |

## Executar o projeto

Use o JDK 21. No Supabase, crie um projeto vazio e abra **Connect → Session pooler**.
Na raiz do repositório, copie o modelo e preencha o endereço JDBC, o usuário
do pooler (incluindo o sufixo do projeto) e a senha do banco.

```bash
cp .env.example .env
./mvnw spring-boot:run
```

No PowerShell, os comandos equivalentes são:

```powershell
Copy-Item .env.example .env
.\mvnw.cmd spring-boot:run
```

Edite o `.env` antes de executar o segundo comando. Mantenha `?sslmode=require`
na URL JDBC do modelo e use a senha do banco. O Git ignora o `.env`.

A API fica em `http://localhost:8080`. O Hibernate cria as tabelas que
faltam (`ddl-auto=update`), e o Spring carrega os exemplos depois que o
esquema está disponível. O PostgreSQL preserva os dados entre execuções.

## Rotas disponíveis

### Empresas

| Método | Rota | Descrição |
| --- | --- | --- |
| GET | `/empresas?nome=` | Lista as empresas por nome, com filtro por trecho sem distinguir maiúsculas de minúsculas |
| GET | `/empresas/{slug}` | Consulta o perfil público de uma empresa |
| POST | `/empresas` | Cadastra uma empresa |
| PUT | `/empresas/{slug}` | Atualiza uma empresa |
| DELETE | `/empresas/{slug}` | Exclui uma empresa sem vagas |
| GET | `/empresas/{slug}/vagas` | Lista as vagas publicadas pela empresa |

### Vagas, busca e estatísticas

| Método | Rota | Descrição |
| --- | --- | --- |
| GET | `/vagas` | Lista vagas com `page`, `size` e `sort`; tamanho máximo de 20 |
| GET | `/vagas/{id}` | Consulta uma vaga |
| POST | `/vagas` | Cria uma vaga vinculada a uma empresa |
| PUT | `/vagas/{id}` | Atualiza uma vaga |
| DELETE | `/vagas/{id}` | Exclui uma vaga |
| GET | `/vagas/busca` | Filtra e ordena vagas por diferentes critérios |
| GET | `/estatisticas` | Resume os números do catálogo |

O formato e os filtros de `/vagas/busca` são independentes da paginação de
`/vagas`. A busca aceita `area`, `senioridade`, `aceitaIniciante`, `local`,
`empresaSlug` (ou `empresa`), `tecnologia`, `dataInicio`, `dataFim`,
`ordenarPor` e `direcao`. Use datas no formato `AAAA-MM-DD`.

### Pessoas e candidaturas

| Método | Rota | Descrição |
| --- | --- | --- |
| GET | `/pessoas` | Lista as pessoas |
| GET | `/pessoas/{id}` | Consulta uma pessoa |
| POST | `/pessoas` | Cadastra uma pessoa |
| PUT | `/pessoas/{id}` | Atualiza uma pessoa |
| DELETE | `/pessoas/{id}` | Exclui a pessoa e suas candidaturas (204) |
| GET | `/pessoas/{id}/candidaturas` | Lista as candidaturas da pessoa |
| GET | `/pessoas/{id}/candidaturas/{candidaturaId}` | Consulta uma candidatura da pessoa |
| POST | `/pessoas/{id}/candidaturas` | Cria uma candidatura com `vagaId` (201) |
| POST | `/pessoas/{id}/candidaturas/lote` | Registra todos os `vagaIds` numa transação (201) |
| DELETE | `/pessoas/{id}/candidaturas/{candidaturaId}` | Exclui uma candidatura da pessoa (204) |
| GET | `/candidaturas` | Lista ou filtra candidaturas por pessoa e vaga |
| GET | `/candidaturas/{id}` | Consulta uma candidatura |
| POST | `/candidaturas` | Cria uma candidatura |
| PATCH | `/candidaturas/{id}/situacao` | Atualiza a situação da candidatura |
| DELETE | `/candidaturas/{id}` | Exclui uma candidatura |

## Regras principais

- O `slug` da empresa e o e-mail da pessoa são únicos; duplicidades retornam
  HTTP 409.
- Toda vaga deve estar associada a uma empresa existente.
- Empresas com vagas e vagas com candidaturas retornam 409 ao tentar excluí-las.
- Uma pessoa não pode se candidatar duas vezes à mesma vaga.
- Requisições inválidas retornam HTTP 400 e recursos inexistentes retornam
  HTTP 404.

## Mudanças de contrato

- Em relação à API original, `GET /vagas` passou de uma lista para um objeto
  paginado com `conteudo`, `pagina`, `tamanho`, `totalDeElementos` e
  `totalDePaginas`. Use `page=0&size=5&sort=id,asc`. Campos de ordenação
  desconhecidos retornam 400. Os parâmetros da primeira entrega
  (`pagina`, `tamanho`, `ordenarPor`, `direcao`) continuam disponíveis em
  chamadas separadas.
- Vagas podem receber `tecnologias` com nomes do catálogo inicial (Java,
  Spring Boot, React e SQL). O PUT substitui a lista anterior. Nomes
  desconhecidos e empresas inexistentes no corpo da vaga retornam 400.
- O lote recebe `{"vagaIds":[1,2]}`. Uma vaga inexistente, uma candidatura
  em conflito ou uma lista vazia retorna 400 e nenhum item do lote é gravado.
  Uma pessoa inexistente retorna 404.
- A exclusão de uma pessoa passou a responder 204 mesmo quando ela tem
  candidaturas. As candidaturas da pessoa são apagadas na mesma transação.

## Decisões da equipe

- O banco gera os IDs dos exemplos. A carga procura as relações pelo slug
  da empresa, pelo e-mail da pessoa e pelo título da vaga na empresa.
- A regra de uma candidatura por pessoa por vaga também está na tabela.
  Uma transação envolve o lote inteiro, para que uma falha em um item
  reverta os itens anteriores.
- Controllers recebem e devolvem DTOs. O serviço concentra as regras e
  as transações, e os repositórios executam as consultas no banco.

## Exemplos de requisições

Abra [`requisicoes.http`](requisicoes.http) no IntelliJ ou no VS Code com REST
Client. Em um banco criado para a conferência, execute uma requisição de cada
vez, de cima para baixo. Compare o status com o número no título. Se repetir
o roteiro em um banco usado, ajuste os IDs no topo com os valores devolvidos
pelos POSTs, pois o PostgreSQL mantém os dados e as sequências.

Algumas consultas rápidas também podem ser abertas diretamente no navegador:

- `http://localhost:8080/empresas`
- `http://localhost:8080/vagas`
- `http://localhost:8080/pessoas`
- `http://localhost:8080/candidaturas`
- `http://localhost:8080/estatisticas`

## Testes

Para executar toda a suíte automatizada:

```powershell
.\mvnw.cmd test
```

Os testes cobrem serviços, validações, conflitos e endpoints REST com MockMvc.
