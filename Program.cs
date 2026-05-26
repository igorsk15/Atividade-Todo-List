using System;
using System.Linq;
using System.Threading;
using TodoList.Data;
using TodoList.Services;
using TodoList.Utils;


try
{
    Database.Inicializar();
}
catch (Exception ex)
{
    Console.ForegroundColor = ConsoleColor.Red;
    Console.WriteLine("Erro ao conectar no MySQL:");
    Console.WriteLine(ex.Message);
    Console.WriteLine("\nVerifique a connection string em Data/Database.cs");
    Console.ResetColor();
    Console.ReadKey();
    return;
}

// ── INÍCIO DA ANIMAÇÃO DE CARREGAMENTO ──
Console.Clear();
Console.ForegroundColor = ConsoleColor.DarkGreen;

Console.WriteLine(" 💻 🌿 Inicializando sistema...\n");
Thread.Sleep(600);
Console.WriteLine(" > inicializando tarefas.exe...");
Thread.Sleep(800);
Console.WriteLine(" > executando: organizar_vida()");
Thread.Sleep(900);
Console.WriteLine(" > erro: memória não encontrada 😂");
Thread.Sleep(1000);
Console.WriteLine(" > foco.exe não está respondendo...");
Thread.Sleep(1200);
Console.WriteLine(" > salvando ideias antes que evaporarem... 🌿");
Thread.Sleep(800);
Console.WriteLine(" > tarefas.log aberto com sucesso");
Thread.Sleep(600);

Console.ResetColor();
// ── FIM DA ANIMAÇÃO DE CARREGAMENTO ──

TaskService service = new();

bool running = true;

while (running)
{
    Console.Clear();

    // ── Início da Interface Visual Melhorada ──
    Console.ForegroundColor = ConsoleColor.Green;
    Console.WriteLine(" ╔═════════════════════════════════════════╗");
    Console.WriteLine(" ║                                         ║");
    Console.WriteLine(" ║             🌿 GREEN LIST 🌿           ║");
    Console.WriteLine(" ║                                         ║");
    Console.WriteLine(" ║                                         ║");
    Console.WriteLine(" ╠═════════════════════════════════════════╣");
    Console.ResetColor();
    Console.WriteLine(" ║                                         ║");
    Console.WriteLine(" ║   [ 1 ] ➕ Adicionar nova tarefa        ║");
    Console.WriteLine(" ║   [ 2 ] 📋 Listar todas as tarefas      ║");
    Console.WriteLine(" ║   [ 3 ] ✅ Concluir tarefa              ║");
    Console.WriteLine(" ║   [ 4 ] ✏️ Editar tarefa                ║");
    Console.WriteLine(" ║   [ 5 ] 🗑️ Remover tarefa               ║");
    Console.WriteLine(" ║   [ 6 ] ⏳ Ver apenas pendentes         ║");
    Console.WriteLine(" ║   [ 7 ] 🎉 Ver apenas concluídas        ║");
    Console.WriteLine(" ║                                         ║");
    Console.ForegroundColor = ConsoleColor.Red;
    Console.WriteLine(" ║   [ 0 ] 🚪 Sair do sistema              ║");
    Console.ForegroundColor = ConsoleColor.Green;
    Console.WriteLine(" ╚═════════════════════════════════════════╝");
    Console.ResetColor();
    Console.WriteLine();
    Console.ForegroundColor = ConsoleColor.DarkGreen;
    Console.Write("  > Escolha uma opção: ");
    Console.ResetColor();
    // ── Fim da Interface Visual Melhorada ──

    string? opcao = Console.ReadLine()?.Trim();

    switch (opcao)
    {
        case "1": AdicionarTarefa();   break;
        case "2": ListarTarefas();     break;
        case "3": ConcluirTarefa();    break;
        case "4": EditarTarefa();      break;
        case "5": RemoverTarefa();     break;
        case "6": FiltrarPendentes();  break;
        case "7": FiltrarConcluidas(); break;
        case "0": running = false;     break;
        default:
            Display.Erro("Opção inválida. Tente novamente.");
            break;
    }
}

Console.Clear();
Console.ForegroundColor = ConsoleColor.Green;
Console.WriteLine("\n > sistema encerrado. não confie na memória, use isso novamente! 👋\n");
Console.ResetColor();

// ── Funções de interface

void AdicionarTarefa()
{
    Display.Header("Nova tarefa");

    Console.Write("Título: ");
    string? titulo = Console.ReadLine();

    if (string.IsNullOrWhiteSpace(titulo))
    {
        Display.Erro("Título não pode ser vazio.");
        return;
    }

    service.AddTask(titulo.Trim());
    Display.Sucesso($"Tarefa \"{titulo.Trim()}\" adicionada!");
}

void ListarTarefas()
{
    Display.ShowTasks(service.GetAll(), "Todas as tarefas");
}

void ConcluirTarefa()
{
    var pendentes = service.GetPendingTasks();

    if (!pendentes.Any())
    {
        Display.Header("Concluir tarefa");
        Display.Erro("Nenhuma tarefa pendente.");
        return;
    }

    Display.ShowTasks(pendentes, "Concluir tarefa");

    Console.Write("ID da tarefa para concluir: ");

    if (!int.TryParse(Console.ReadLine(), out int id))
    {
        Display.Erro("ID inválido.");
        return;
    }

    bool ok = service.CompleteTask(id);

    if (ok)
        Display.Sucesso($"Tarefa #{id} marcada como concluída!");
    else
        Display.Erro($"Tarefa #{id} não encontrada.");
}

void EditarTarefa()
{
    Display.ShowTasks(service.GetAll(), "Editar tarefa");

    Console.Write("ID da tarefa para editar: ");

    if (!int.TryParse(Console.ReadLine(), out int id))
    {
        Display.Erro("ID inválido.");
        return;
    }

    Console.Write("Novo título: ");
    string? novoTitulo = Console.ReadLine();

    if (string.IsNullOrWhiteSpace(novoTitulo))
    {
        Display.Erro("Título não pode ser vazio.");
        return;
    }

    bool ok = service.EditTask(id, novoTitulo.Trim());

    if (ok)
        Display.Sucesso($"Tarefa #{id} atualizada!");
    else
        Display.Erro($"Tarefa #{id} não encontrada.");
}

void RemoverTarefa()
{
    Display.ShowTasks(service.GetAll(), "Remover tarefa");

    Console.Write("ID da tarefa para remover: ");

    if (!int.TryParse(Console.ReadLine(), out int id))
    {
        Display.Erro("ID inválido.");
        return;
    }

    Console.Write($"Confirmar remoção da tarefa #{id}? (s/n): ");
    string? conf = Console.ReadLine()?.Trim().ToLower();

    if (conf != "s")
    {
        Display.Erro("Remoção cancelada.");
        return;
    }

    bool ok = service.RemoveTask(id);

    if (ok)
        Display.Sucesso($"Tarefa #{id} removida!");
    else
        Display.Erro($"Tarefa #{id} não encontrada.");
}

void FiltrarPendentes()
{
    Display.ShowTasks(service.GetPendingTasks(), "Tarefas pendentes");
}

void FiltrarConcluidas()
{
    Display.ShowTasks(service.GetCompletedTasks(), "Tarefas concluídas");
}