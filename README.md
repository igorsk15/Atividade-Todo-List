📝 TodoList — C# Console App
Aplicação de lista de tarefas em console desenvolvida em C# com persistência em MySQL via Dapper.

🛠️ Tecnologias

C# / .NET 8
MySQL (via XAMPP)
Dapper — micro-ORM para execução de SQL
MySqlConnector — driver MySQL para .NET


📁 Estrutura do Projeto
TodoList/
├── Models/
│   └── TaskItem.cs        # Entidade: Id, Title, IsCompleted, CreatedAt
├── Services/
│   └── TaskService.cs     # CRUD completo usando Dapper
├── Data/
│   └── Database.cs        # Connection string + criação automática do banco
├── Utils/
│   └── Display.cs         # Exibição no console com cores
├── Program.cs             # Menu e fluxo de navegação
└── README.md

⚙️ Configuração
1. Pré-requisitos

.NET SDK 8+
XAMPP com MySQL rodando

2. Configurar a connection string
Abra Data/Database.cs e ajuste os dois trechos com seus dados:
csharp"Server=localhost;" +
"Port=3306;"        +
"Database=todolist_db;" +
"User ID=root;"     +
"Password=;"        +   // XAMPP não tem senha por padrão
"CharSet=utf8mb4;"
3. Criar o banco no MySQL
Abra o terminal e execute:
bashmysql -u root
sqlCREATE DATABASE todolist_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE todolist_db;

CREATE TABLE Tasks (
    Id          INT          NOT NULL AUTO_INCREMENT,
    Title       VARCHAR(255) NOT NULL,
    IsCompleted TINYINT(1)   NOT NULL DEFAULT 0,
    CreatedAt   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (Id)
);

A tabela também é criada automaticamente na primeira execução do programa.


▶️ Como executar
bash# Restaurar pacotes
dotnet restore

# Rodar
dotnet run

📋 Funcionalidades
OpçãoAção1Adicionar tarefa2Listar todas as tarefas3Concluir tarefa (por ID)4Editar tarefa (por ID)5Remover tarefa (por ID)6Filtrar tarefas pendentes7Filtrar tarefas concluídas0Sair


📌 Observações

O banco e a tabela são criados automaticamente na primeira execução
Dados persistem entre sessões via MySQL
Sem dependências externas além do Dapper e MySqlConnector
