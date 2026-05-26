package org.example.ui;

import org.example.model.Task;
import org.example.service.TaskService;
import org.example.service.TaskService.FilterType;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class MainWindow extends JFrame {

    // === PALETA DE CORES (estilo moderno) ===
    private static final Color BG_PRINCIPAL = new Color(248, 250, 252);
    private static final Color BG_CARD = Color.WHITE;
    private static final Color BG_SIDEBAR = new Color(30, 41, 59);
    private static final Color BG_HEADER = new Color(99, 102, 241);
    private static final Color ROXO_HOVER = new Color(79, 70, 229);
    private static final Color VERDE = new Color(34, 197, 94);
    private static final Color VERDE_HOVER = new Color(22, 163, 74);
    private static final Color LARANJA = new Color(249, 115, 22);
    private static final Color LARANJA_HOVER = new Color(234, 88, 12);
    private static final Color VERMELHO = new Color(239, 68, 68);
    private static final Color VERMELHO_HOVER = new Color(220, 38, 38);
    private static final Color TEXTO_ESCURO = new Color(15, 23, 42);
    private static final Color TEXTO_MEDIO = new Color(71, 85, 105);
    private static final Color TEXTO_CLARO = new Color(148, 163, 184);
    private static final Color BORDA_SUAVE = new Color(226, 232, 240);
    private static final Color LINHA_HOVER = new Color(241, 245, 249);

    // === FONTES ===
    private static final Font FONTE_TITULAO = new Font("Segoe UI", Font.BOLD, 24);
    private static final Font FONTE_TITULO = new Font("Segoe UI", Font.BOLD, 16);
    private static final Font FONTE_NORMAL = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font FONTE_BOTAO = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font FONTE_NUMERO = new Font("Segoe UI", Font.BOLD, 28);
    private static final Font FONTE_LABEL = new Font("Segoe UI", Font.PLAIN, 12);

    private final TaskService service;
    private final TaskTableModel tableModel;
    private final JTable table;
    private final JTextField titleField;
    private FilterType filtroAtual = FilterType.ALL;

    // Labels dos cards de stats (atualizadas dinamicamente)
    private JLabel labelTotal;
    private JLabel labelPendentes;
    private JLabel labelConcluidas;

    // Botões da sidebar
    private JButton btnTodas;
    private JButton btnPendentes;
    private JButton btnConcluidas;

    public MainWindow(TaskService service) {
        this.service = service;
        this.tableModel = new TaskTableModel(service.listTasks());
        this.table = new JTable(tableModel);
        this.titleField = new JTextField();

        setupWindow();
        setupComponents();
        atualizarStats();
    }

    private void setupWindow() {
        setTitle("TodoList - Nicolas");
        setSize(1050, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG_PRINCIPAL);
    }

    private void setupComponents() {
        add(criarSidebar(), BorderLayout.WEST);
        add(criarConteudoPrincipal(), BorderLayout.CENTER);
    }

    // === SIDEBAR LATERAL ===
    private JPanel criarSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(BG_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setBorder(new EmptyBorder(30, 20, 20, 20));

        // Logo/Título
        JLabel logo = new JLabel("TodoList");
        logo.setFont(FONTE_TITULAO);
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(logo);

        JLabel subtitulo = new JLabel("Gerencie suas tarefas");
        subtitulo.setFont(FONTE_LABEL);
        subtitulo.setForeground(TEXTO_CLARO);
        subtitulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(subtitulo);

        sidebar.add(Box.createRigidArea(new Dimension(0, 40)));

        // Label "FILTROS"
        JLabel labelFiltros = new JLabel("FILTROS");
        labelFiltros.setFont(new Font("Segoe UI", Font.BOLD, 11));
        labelFiltros.setForeground(TEXTO_CLARO);
        labelFiltros.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(labelFiltros);

        sidebar.add(Box.createRigidArea(new Dimension(0, 15)));

        btnTodas = criarBotaoSidebar("Todas as tarefas", FilterType.ALL);
        btnPendentes = criarBotaoSidebar("Pendentes", FilterType.PENDING);
        btnConcluidas = criarBotaoSidebar("Concluídas", FilterType.COMPLETED);

        sidebar.add(btnTodas);
        sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
        sidebar.add(btnPendentes);
        sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
        sidebar.add(btnConcluidas);

        // Rodapé
        sidebar.add(Box.createVerticalGlue());
        JLabel rodape = new JLabel("by Nicolas");
        rodape.setFont(FONTE_LABEL);
        rodape.setForeground(TEXTO_CLARO);
        rodape.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(rodape);

        return sidebar;
    }

    private JButton criarBotaoSidebar(String texto, FilterType tipo) {
        JButton botao = new JButton(texto);
        botao.setFont(FONTE_BOTAO);
        botao.setForeground(Color.WHITE);
        botao.setBackground(BG_SIDEBAR);
        botao.setBorderPainted(false);
        botao.setFocusPainted(false);
        botao.setHorizontalAlignment(SwingConstants.LEFT);
        botao.setBorder(new EmptyBorder(12, 15, 12, 15));
        botao.setAlignmentX(Component.LEFT_ALIGNMENT);
        botao.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        botao.setCursor(new Cursor(Cursor.HAND_CURSOR));

        botao.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                if (filtroAtual != tipo) {
                    botao.setBackground(new Color(51, 65, 85));
                }
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                if (filtroAtual != tipo) {
                    botao.setBackground(BG_SIDEBAR);
                }
            }
        });

        botao.addActionListener(e -> {
            filtroAtual = tipo;
            atualizarBotoesSidebar();
            refreshTable();
        });

        return botao;
    }

    private void atualizarBotoesSidebar() {
        btnTodas.setBackground(filtroAtual == FilterType.ALL ? BG_HEADER : BG_SIDEBAR);
        btnPendentes.setBackground(filtroAtual == FilterType.PENDING ? BG_HEADER : BG_SIDEBAR);
        btnConcluidas.setBackground(filtroAtual == FilterType.COMPLETED ? BG_HEADER : BG_SIDEBAR);
    }

    // === CONTEÚDO PRINCIPAL ===
    private JPanel criarConteudoPrincipal() {
        JPanel container = new JPanel(new BorderLayout(0, 0));
        container.setBackground(BG_PRINCIPAL);
        container.setBorder(new EmptyBorder(30, 35, 30, 35));

        // Topo: título + cards de stats
        JPanel topo = new JPanel(new BorderLayout(0, 20));
        topo.setBackground(BG_PRINCIPAL);

        JLabel titulo = new JLabel("Minhas Tarefas");
        titulo.setFont(FONTE_TITULAO);
        titulo.setForeground(TEXTO_ESCURO);
        topo.add(titulo, BorderLayout.NORTH);

        topo.add(criarCardsStats(), BorderLayout.CENTER);

        // Input
        JPanel painelInput = criarPainelInput();

        // Junta tudo no topo
        JPanel topoCompleto = new JPanel();
        topoCompleto.setLayout(new BoxLayout(topoCompleto, BoxLayout.Y_AXIS));
        topoCompleto.setBackground(BG_PRINCIPAL);
        topo.setAlignmentX(Component.LEFT_ALIGNMENT);
        painelInput.setAlignmentX(Component.LEFT_ALIGNMENT);
        topoCompleto.add(topo);
        topoCompleto.add(Box.createRigidArea(new Dimension(0, 20)));
        topoCompleto.add(painelInput);

        container.add(topoCompleto, BorderLayout.NORTH);
        container.add(criarPainelTabela(), BorderLayout.CENTER);
        container.add(criarBarraAcoes(), BorderLayout.SOUTH);

        return container;
    }

    private JPanel criarCardsStats() {
        JPanel painel = new JPanel(new GridLayout(1, 3, 15, 0));
        painel.setBackground(BG_PRINCIPAL);

        labelTotal = new JLabel("0");
        labelPendentes = new JLabel("0");
        labelConcluidas = new JLabel("0");

        painel.add(criarCard("Total", labelTotal, BG_HEADER));
        painel.add(criarCard("Pendentes", labelPendentes, LARANJA));
        painel.add(criarCard("Concluídas", labelConcluidas, VERDE));

        return painel;
    }

    private JPanel criarCard(String titulo, JLabel labelNumero, Color corAcento) {
        JPanel card = new JPanel(new BorderLayout(0, 5));
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDA_SUAVE, 1),
                new EmptyBorder(15, 20, 15, 20)
        ));

        JLabel label = new JLabel(titulo);
        label.setFont(FONTE_LABEL);
        label.setForeground(TEXTO_MEDIO);

        labelNumero.setFont(FONTE_NUMERO);
        labelNumero.setForeground(corAcento);

        card.add(label, BorderLayout.NORTH);
        card.add(labelNumero, BorderLayout.CENTER);

        return card;
    }

    private JPanel criarPainelInput() {
        JPanel painel = new JPanel(new BorderLayout(10, 0));
        painel.setBackground(BG_CARD);
        painel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDA_SUAVE, 1),
                new EmptyBorder(8, 15, 8, 8)
        ));
        painel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 55));

        titleField.setFont(FONTE_NORMAL);
        titleField.setBorder(new EmptyBorder(8, 0, 8, 0));
        titleField.setForeground(TEXTO_ESCURO);

        // Placeholder visual
        JLabel placeholder = new JLabel("Digite uma nova tarefa e pressione Enter...");
        placeholder.setFont(FONTE_NORMAL);
        placeholder.setForeground(TEXTO_CLARO);

        JPanel inputContainer = new JPanel(new BorderLayout());
        inputContainer.setBackground(BG_CARD);
        inputContainer.add(titleField, BorderLayout.CENTER);

        JButton addButton = criarBotaoColorido("+ Adicionar Tarefa", BG_HEADER, ROXO_HOVER);
        addButton.setPreferredSize(new Dimension(170, 38));

        painel.add(inputContainer, BorderLayout.CENTER);
        painel.add(addButton, BorderLayout.EAST);

        addButton.addActionListener(e -> handleAdd());
        titleField.addActionListener(e -> handleAdd());

        return painel;
    }

    private JScrollPane criarPainelTabela() {
        table.setFont(FONTE_NORMAL);
        table.setRowHeight(48);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(BORDA_SUAVE);
        table.setSelectionBackground(new Color(224, 231, 255));
        table.setSelectionForeground(TEXTO_ESCURO);
        table.setForeground(TEXTO_ESCURO);
        table.setBackground(BG_CARD);
        table.setIntercellSpacing(new Dimension(0, 0));

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBackground(new Color(248, 250, 252));
        header.setForeground(TEXTO_MEDIO);
        header.setPreferredSize(new Dimension(0, 42));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDA_SUAVE));

        // Renderer customizado com texto riscado em tarefas concluídas
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                if (!isSelected) {
                    c.setBackground(BG_CARD);
                }

                // Verifica se a tarefa está concluída pra riscar o texto
                boolean concluida = (Boolean) table.getModel().getValueAt(row, 2);
                if (concluida && column == 1) {
                    setText("<html><strike>" + value + "</strike></html>");
                    c.setForeground(TEXTO_CLARO);
                } else {
                    c.setForeground(isSelected ? TEXTO_ESCURO : TEXTO_ESCURO);
                }

                setBorder(new EmptyBorder(0, 15, 0, 15));
                return c;
            }
        });

        // Larguras
        table.getColumnModel().getColumn(0).setPreferredWidth(60);
        table.getColumnModel().getColumn(1).setPreferredWidth(400);
        table.getColumnModel().getColumn(2).setPreferredWidth(90);
        table.getColumnModel().getColumn(3).setPreferredWidth(140);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(BORDA_SUAVE, 1));
        scroll.getViewport().setBackground(BG_CARD);
        return scroll;
    }

    private JPanel criarBarraAcoes() {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        painel.setBackground(BG_PRINCIPAL);
        painel.setBorder(new EmptyBorder(15, 0, 0, 0));

        JButton completeButton = criarBotaoColorido("Concluir", VERDE, VERDE_HOVER);
        JButton editButton = criarBotaoColorido("Editar", LARANJA, LARANJA_HOVER);
        JButton removeButton = criarBotaoColorido("Remover", VERMELHO, VERMELHO_HOVER);

        painel.add(completeButton);
        painel.add(editButton);
        painel.add(removeButton);

        completeButton.addActionListener(e -> handleToggleComplete());
        editButton.addActionListener(e -> handleEdit());
        removeButton.addActionListener(e -> handleRemove());

        return painel;
    }

    private JButton criarBotaoColorido(String texto, Color cor, Color corHover) {
        JButton botao = new JButton(texto);
        botao.setFont(FONTE_BOTAO);
        botao.setBackground(cor);
        botao.setForeground(Color.WHITE);
        botao.setFocusPainted(false);
        botao.setBorderPainted(false);
        botao.setPreferredSize(new Dimension(130, 38));
        botao.setCursor(new Cursor(Cursor.HAND_CURSOR));
        botao.setBorder(new EmptyBorder(8, 18, 8, 18));

        botao.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                botao.setBackground(corHover);
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                botao.setBackground(cor);
            }
        });

        return botao;
    }

    // === LÓGICA ===
    private void atualizarStats() {
        int total = service.listTasks().size();
        int concluidas = (int) service.listTasks().stream().filter(Task::isCompleted).count();
        int pendentes = total - concluidas;

        labelTotal.setText(String.valueOf(total));
        labelPendentes.setText(String.valueOf(pendentes));
        labelConcluidas.setText(String.valueOf(concluidas));
    }

    private void handleAdd() {
        String title = titleField.getText();
        try {
            service.addTask(title);
            titleField.setText("");
            refreshTable();
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleToggleComplete() {
        Task selected = getSelectedTask();
        if (selected == null) return;
        service.completeTask(selected.getId(), !selected.isCompleted());
        refreshTable();
    }

    private void handleEdit() {
        Task selected = getSelectedTask();
        if (selected == null) return;
        String newTitle = JOptionPane.showInputDialog(this, "Novo título:", selected.getTitle());
        if (newTitle != null && !newTitle.isBlank()) {
            try {
                service.updateTask(selected.getId(), newTitle);
                refreshTable();
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void handleRemove() {
        Task selected = getSelectedTask();
        if (selected == null) return;
        int confirm = JOptionPane.showConfirmDialog(this,
                "Remover a tarefa '" + selected.getTitle() + "'?",
                "Confirmação", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            service.removeTask(selected.getId());
            refreshTable();
        }
    }

    private Task getSelectedTask() {
        int row = table.getSelectedRow();
        if (row == -1) {
            showError("Selecione uma tarefa na tabela.");
            return null;
        }
        return tableModel.getTaskAt(row);
    }

    private void refreshTable() {
        tableModel.setTasks(service.filterTasks(filtroAtual));
        atualizarStats();
        atualizarBotoesSidebar();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Aviso", JOptionPane.WARNING_MESSAGE);
    }
}