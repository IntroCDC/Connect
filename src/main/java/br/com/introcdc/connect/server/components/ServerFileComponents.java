package br.com.introcdc.connect.server.components;
/*
 * Written by IntroCDC, Bruno Coêlho at 15/01/2025 - 18:21
 */

import br.com.introcdc.connect.client.components.ClientInstallComponents;
import br.com.introcdc.connect.server.ConnectServer;
import br.com.introcdc.connect.server.components.settings.FileInfo;
import br.com.introcdc.connect.server.connection.ClientHandler;
import br.com.introcdc.connect.server.gui.ServerGUI;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.*;
import java.net.Socket;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class ServerFileComponents {

    public static BlockingQueue<Socket> sendFileSockets = new LinkedBlockingQueue<>();

    public static final Pattern LINE_PATTERN = Pattern.compile("^(?<slash>/?)\\[(?<index>\\d+)\\]\\s+(?<name>.*?)\\s*\\|\\s*(?<info>.+)$");
    public static JFrame FRAME = null;

    private static void handleCommand(String cmd, boolean client) {
        if (client) {
            ServerGUI.sendDirectCommand(cmd);
        } else {
            ConnectServer.handleCommand(cmd);
        }
    }

    public static void createFileNavigator(List<FileInfo> originalList, String title) {
        final List<FileInfo> fileList = new ArrayList<>(originalList);
        fileList.sort(Comparator.comparing(FileInfo::isDirectory, Comparator.reverseOrder())
                .thenComparing(FileInfo::getFileName, String.CASE_INSENSITIVE_ORDER));
        fileList.add(0, new FileInfo(true, "Voltar", "..", -1));

        int extended = -1;
        if (FRAME != null) {
            FRAME.dispose();
            extended = FRAME.getExtendedState();
        }
        FRAME = new JFrame(title);
        FRAME.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        FRAME.setSize(1200, 700);
        FRAME.setLocationRelativeTo(null);

        try {
            ImageIcon icon = new ImageIcon(ConnectServer.class.getResource("/eye.png"));
            FRAME.setIconImage(icon.getImage());
        } catch (Exception ignored) {
        }

        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
            if (ServerGUI.DARK_MODE) {
                UIManager.put("control", new Color(12, 14, 20));
                UIManager.put("text", Color.WHITE);
                UIManager.put("nimbusBase", new Color(18, 30, 49));
                UIManager.put("nimbusFocus", new Color(0, 255, 170));
                UIManager.put("nimbusLightBackground", new Color(16, 18, 24));
                UIManager.put("info", new Color(16, 18, 24));
                UIManager.put("nimbusSelectionBackground", new Color(80, 225, 200));
                UIManager.put("nimbusSelectedText", Color.BLACK);
                UIManager.put("nimbusDisabledText", new Color(120, 120, 120));
                UIManager.put("OptionPane.background", new Color(12, 14, 20));
                UIManager.put("Panel.background", new Color(12, 14, 20));
                UIManager.put("TextField.background", new Color(20, 22, 30));
                UIManager.put("TextField.foreground", Color.WHITE);
            }
        } catch (Exception ignored) {
        }

        final Color BG = new Color(10, 12, 18);
        final Color BG_ROW_HOVER = new Color(24, 40, 50);
        final Color BG_ROW_SELECTED = new Color(20, 60, 55);
        final Color ACCENT = new Color(40, 255, 200);
        final Color ACCENT_DIM = new Color(40, 255, 200, 70);
        final Color TEXT = new Color(220, 255, 245);
        final Color TEXT_DIM = new Color(130, 180, 170);
        final Color DANGER = new Color(255, 90, 90);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);

        // ═══════════ HEADER: breadcrumb + search + stats ═══════════
        JPanel header = new NeonGradientPanel(new Color(14, 16, 24), BG);
        header.setLayout(new BorderLayout(12, 0));
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, ACCENT_DIM),
                BorderFactory.createEmptyBorder(10, 16, 10, 16)
        ));

        String pathText = title.replaceAll("\\(\\d+ arquivos\\)", "").trim();
        if (pathText.startsWith("> Pasta ")) pathText = pathText.substring(8);
        final String currentFolderPath = pathText.trim();
        JPanel breadcrumb = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        breadcrumb.setOpaque(false);
        breadcrumb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        breadcrumb.setToolTipText("Clique direito para copiar o caminho");
        breadcrumb.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e)) {
                    java.awt.datatransfer.StringSelection sel = new java.awt.datatransfer.StringSelection(currentFolderPath);
                    Toolkit.getDefaultToolkit().getSystemClipboard().setContents(sel, null);
                    JOptionPane.showMessageDialog(FRAME, "Caminho copiado:\n" + currentFolderPath, "Copiado", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });
        String[] pathParts = pathText.split("[\\\\/]");
        for (int i = 0; i < pathParts.length; i++) {
            if (pathParts[i].isEmpty()) continue;
            if (breadcrumb.getComponentCount() > 0) {
                JLabel sep = new JLabel("  ›  ");
                sep.setFont(new Font("Consolas", Font.PLAIN, 14));
                sep.setForeground(TEXT_DIM);
                breadcrumb.add(sep);
            }
            JLabel part = new JLabel(pathParts[i]);
            part.setFont(new Font("Consolas", i == pathParts.length - 1 ? Font.BOLD : Font.PLAIN, 14));
            part.setForeground(i == pathParts.length - 1 ? ACCENT : TEXT);
            breadcrumb.add(part);
        }

        int folderCount = 0, fileCount = 0;
        for (FileInfo fi : fileList) {
            if (fi.getIndex() == -1) continue;
            if (fi.isDirectory()) folderCount++;
            else fileCount++;
        }
        JLabel statsLabel = new JLabel(folderCount + " pastas, " + fileCount + " arquivos");
        statsLabel.setFont(new Font("Consolas", Font.PLAIN, 12));
        statsLabel.setForeground(TEXT_DIM);

        JPanel headerLeft = new JPanel(new BorderLayout(0, 2));
        headerLeft.setOpaque(false);
        headerLeft.add(breadcrumb, BorderLayout.CENTER);
        headerLeft.add(statsLabel, BorderLayout.SOUTH);

        JTextField searchField = new JTextField(15);
        searchField.setFont(new Font("Consolas", Font.PLAIN, 13));
        searchField.setForeground(TEXT);
        searchField.setBackground(new Color(20, 22, 30));
        searchField.setCaretColor(ACCENT);
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACCENT_DIM, 1, true),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        searchField.setToolTipText("Filtrar arquivos...");
        JPanel searchWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        searchWrap.setOpaque(false);
        JLabel searchIcon = new JLabel("Buscar:");
        searchIcon.setFont(new Font("Consolas", Font.PLAIN, 12));
        searchIcon.setForeground(TEXT_DIM);
        searchWrap.add(searchIcon);
        searchWrap.add(searchField);

        header.add(headerLeft, BorderLayout.CENTER);
        header.add(searchWrap, BorderLayout.EAST);

        // ═══════════ COLUMN HEADER ═══════════
        JPanel colHeader = new JPanel(new BorderLayout(10, 0));
        colHeader.setBackground(new Color(14, 16, 22));
        colHeader.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(30, 35, 45)),
                BorderFactory.createEmptyBorder(6, 16, 6, 16)
        ));
        JPanel colLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        colLeft.setOpaque(false);
        JLabel colIcon = new JLabel("");
        colIcon.setPreferredSize(new Dimension(30, 20));
        colLeft.add(colIcon);
        JLabel colName = new JLabel("Nome");
        colName.setFont(new Font("Consolas", Font.BOLD, 12));
        colName.setForeground(TEXT_DIM);
        colLeft.add(colName);
        JPanel colRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        colRight.setOpaque(false);
        JLabel colSize = new JLabel("Tamanho / Info");
        colSize.setFont(new Font("Consolas", Font.BOLD, 12));
        colSize.setForeground(TEXT_DIM);
        colSize.setPreferredSize(new Dimension(200, 20));
        colSize.setHorizontalAlignment(SwingConstants.RIGHT);
        colRight.add(colSize);
        JLabel colIdx = new JLabel("#");
        colIdx.setFont(new Font("Consolas", Font.BOLD, 12));
        colIdx.setForeground(TEXT_DIM);
        colIdx.setPreferredSize(new Dimension(40, 20));
        colRight.add(colIdx);
        colHeader.add(colLeft, BorderLayout.CENTER);
        colHeader.add(colRight, BorderLayout.EAST);

        // ═══════════ FILE LIST (table-style rows) ═══════════
        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(BG);

        AtomicReference<JPanel> selectedRow = new AtomicReference<>(null);
        AtomicReference<FileInfo> selectedFileInfo = new AtomicReference<>(null);
        java.util.List<JPanel> allRows = new ArrayList<>();

        for (final FileInfo fileInfo : fileList) {
            final JPanel row = new JPanel(new BorderLayout(10, 0)) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setColor(getBackground());
                    g2.fillRect(0, 0, getWidth(), getHeight());
                    g2.dispose();
                }
            };
            row.setBackground(BG);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            row.setPreferredSize(new Dimension(0, 40));
            row.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(30, 35, 45)),
                    BorderFactory.createEmptyBorder(4, 16, 4, 16)
            ));

            boolean isRAT = fileInfo.getFileName().equalsIgnoreCase(ClientInstallComponents.LOCAL_FILE);

            String ico;
            Color icoColor;
            if (fileInfo.getIndex() == -1) {
                ico = "←";
                icoColor = ACCENT;
            } else if (fileInfo.isDirectory()) {
                ico = "📁";
                icoColor = new Color(255, 220, 100);
            } else if (isRAT) {
                ico = "⚠";
                icoColor = DANGER;
            } else {
                ico = "📄";
                icoColor = new Color(160, 200, 220);
            }
            JLabel iconLbl = new JLabel(ico);
            iconLbl.setFont(new Font("SansSerif", Font.PLAIN, 18));
            iconLbl.setForeground(icoColor);
            iconLbl.setPreferredSize(new Dimension(30, 30));

            JLabel nameLbl = new JLabel(fileInfo.getFileName());
            nameLbl.setFont(new Font("Consolas", fileInfo.isDirectory() ? Font.BOLD : Font.PLAIN, 13));
            nameLbl.setForeground(isRAT ? DANGER : (fileInfo.isDirectory() ? new Color(160, 255, 230) : TEXT));

            JLabel sizeLbl = new JLabel(fileInfo.getFileSize());
            sizeLbl.setFont(new Font("Consolas", Font.PLAIN, 12));
            sizeLbl.setForeground(TEXT_DIM);
            sizeLbl.setHorizontalAlignment(SwingConstants.RIGHT);
            sizeLbl.setPreferredSize(new Dimension(200, 30));

            JLabel indexLbl = new JLabel(fileInfo.getIndex() >= 0 ? "[" + fileInfo.getIndex() + "]" : "");
            indexLbl.setFont(new Font("Consolas", Font.PLAIN, 11));
            indexLbl.setForeground(new Color(80, 100, 120));
            indexLbl.setPreferredSize(new Dimension(40, 30));

            JPanel leftSide = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
            leftSide.setOpaque(false);
            leftSide.add(iconLbl);
            leftSide.add(nameLbl);

            JPanel rightSide = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 2));
            rightSide.setOpaque(false);
            rightSide.add(sizeLbl);
            rightSide.add(indexLbl);

            row.add(leftSide, BorderLayout.CENTER);
            row.add(rightSide, BorderLayout.EAST);

            row.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (SwingUtilities.isRightMouseButton(e)) {
                        JPanel old = selectedRow.get();
                        if (old != null) old.setBackground(BG);
                        row.setBackground(BG_ROW_SELECTED);
                        selectedRow.set(row);
                        selectedFileInfo.set(fileInfo);
                        JPopupMenu menu = new JPopupMenu();
                        String separator = currentFolderPath.contains("/") ? "/" : "\\";
                        final String fullPath;
                        if (fileInfo.getIndex() == -1) {
                            fullPath = currentFolderPath;
                        } else {
                            fullPath = currentFolderPath + separator + fileInfo.getFileName();
                        }
                        JMenuItem copyPath = new JMenuItem("Copiar Caminho: " + fullPath);
                        copyPath.addActionListener(new java.awt.event.ActionListener() {
                            @Override
                            public void actionPerformed(java.awt.event.ActionEvent ae) {
                                java.awt.datatransfer.StringSelection sel = new java.awt.datatransfer.StringSelection(fullPath);
                                Toolkit.getDefaultToolkit().getSystemClipboard().setContents(sel, null);
                            }
                        });
                        menu.add(copyPath);
                        JMenuItem copyName = new JMenuItem("Copiar Nome: " + fileInfo.getFileName());
                        copyName.addActionListener(new java.awt.event.ActionListener() {
                            @Override
                            public void actionPerformed(java.awt.event.ActionEvent ae) {
                                java.awt.datatransfer.StringSelection sel = new java.awt.datatransfer.StringSelection(fileInfo.getFileName());
                                Toolkit.getDefaultToolkit().getSystemClipboard().setContents(sel, null);
                            }
                        });
                        menu.add(copyName);
                        menu.show(row, e.getX(), e.getY());
                        return;
                    }
                    if (e.getClickCount() == 2) {
                        if (fileInfo.isDirectory()) {
                            if (fileInfo.getIndex() == -1) {
                                handleCommand("cd ..", true);
                            } else {
                                handleCommand("cd i:" + fileInfo.getIndex(), true);
                            }
                            handleCommand("ls", true);
                        } else {
                            handleCommand("receive i:" + fileInfo.getIndex(), true);
                        }
                    } else {
                        JPanel old = selectedRow.get();
                        if (old != null) old.setBackground(BG);
                        row.setBackground(BG_ROW_SELECTED);
                        selectedRow.set(row);
                        selectedFileInfo.set(fileInfo);
                    }
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    if (row != selectedRow.get()) row.setBackground(BG_ROW_HOVER);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    if (row != selectedRow.get()) row.setBackground(BG);
                }
            });

            row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            listPanel.add(row);
            allRows.add(row);
        }

        // Search filter
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void filter() {
                String query = searchField.getText().toLowerCase().trim();
                for (int i = 0; i < allRows.size(); i++) {
                    FileInfo fi = fileList.get(i);
                    boolean visible = query.isEmpty() || fi.getFileName().toLowerCase().contains(query);
                    allRows.get(i).setVisible(visible);
                }
                listPanel.revalidate();
            }

            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                filter();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                filter();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                filter();
            }
        });

        JScrollPane scrollPane = new JScrollPane(listPanel);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.getVerticalScrollBar().setUnitIncrement(20);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(BG);
        scrollPane.setColumnHeaderView(colHeader);
        tweakScrollbars(scrollPane);

        // ═══════════ TOOLBAR (grouped buttons at bottom) ═══════════
        JPanel toolbar = new NeonGradientPanel(new Color(12, 14, 20), new Color(8, 10, 16));
        toolbar.setLayout(new BorderLayout());
        toolbar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, ACCENT_DIM),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));

        JPanel btnGroups = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        btnGroups.setOpaque(false);

        // --- Navigation ---
        btnGroups.add(toolbarBtn("← Voltar", TEXT, new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                handleCommand("cd ..", true);
                handleCommand("ls", true);
            }
        }));
        btnGroups.add(toolbarBtn("Entrar", TEXT, new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                String fn = JOptionPane.showInputDialog(FRAME, "Nome da pasta:", "Entrar", JOptionPane.QUESTION_MESSAGE);
                if (fn != null && !fn.trim().isEmpty()) {
                    handleCommand("cd " + fn.trim(), true);
                    handleCommand("ls", true);
                }
            }
        }));
        btnGroups.add(toolbarBtn("↻ Atualizar", ACCENT, new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                handleCommand("ls", true);
            }
        }));
        btnGroups.add(toolbarSep());

        // --- View ---
        btnGroups.add(toolbarBtn("Detalhes", TEXT, new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                FileInfo sel = selectedFileInfo.get();
                if (sel != null && sel.getIndex() != -1) handleCommand("fileinfo i:" + sel.getIndex(), true);
                else
                    JOptionPane.showMessageDialog(FRAME, sel == null ? "Nenhum item selecionado!" : "N/A para esta pasta!", "Aviso", JOptionPane.WARNING_MESSAGE);
            }
        }));
        btnGroups.add(toolbarBtn("Visualizar", TEXT, new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                FileInfo sel = selectedFileInfo.get();
                if (sel != null && sel.getIndex() != -1) handleCommand("view i:" + sel.getIndex(), true);
                else
                    JOptionPane.showMessageDialog(FRAME, sel == null ? "Nenhum item selecionado!" : "N/A para esta pasta!", "Aviso", JOptionPane.WARNING_MESSAGE);
            }
        }));
        btnGroups.add(toolbarBtn("Abrir", TEXT, new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                FileInfo sel = selectedFileInfo.get();
                if (sel != null && sel.getIndex() != -1) handleCommand("open i:" + sel.getIndex(), true);
                else
                    JOptionPane.showMessageDialog(FRAME, sel == null ? "Nenhum item selecionado!" : "N/A!", "Aviso", JOptionPane.WARNING_MESSAGE);
            }
        }));
        btnGroups.add(toolbarAccentBtn("Buscar no PC", new Color(255, 200, 80), new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                String query = JOptionPane.showInputDialog(FRAME, "Nome do arquivo para buscar no cliente:", "Buscar Arquivo", JOptionPane.QUESTION_MESSAGE);
                if (query != null && !query.trim().isEmpty()) handleCommand("findfile " + query.trim(), true);
            }
        }));
        btnGroups.add(toolbarSep());

        // --- Transfer ---
        btnGroups.add(toolbarAccentBtn("↓ Receber", ACCENT, new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                FileInfo sel = selectedFileInfo.get();
                if (sel != null && sel.getIndex() != -1) handleCommand("receive i:" + sel.getIndex(), true);
                else
                    JOptionPane.showMessageDialog(FRAME, sel == null ? "Nenhum item selecionado!" : "N/A!", "Aviso", JOptionPane.WARNING_MESSAGE);
            }
        }));
        btnGroups.add(toolbarAccentBtn("↑ Enviar", ACCENT, new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                String fn = JOptionPane.showInputDialog(FRAME, "Arquivo/pasta para enviar (de /connect):", "Enviar", JOptionPane.QUESTION_MESSAGE);
                if (fn != null && !fn.trim().isEmpty()) handleCommand("send " + fn.trim(), true);
            }
        }));
        btnGroups.add(toolbarAccentBtn("↓ URL", new Color(100, 200, 255), new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                String url = JOptionPane.showInputDialog(FRAME, "URL para baixar no cliente:", "Download", JOptionPane.QUESTION_MESSAGE);
                if (url != null && !url.trim().isEmpty()) handleCommand("download " + url.trim(), true);
            }
        }));
        btnGroups.add(toolbarSep());

        // --- Modify ---
        btnGroups.add(toolbarBtn("Mover", TEXT, new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                FileInfo sel = selectedFileInfo.get();
                if (sel != null && sel.getIndex() != -1) {
                    String d = JOptionPane.showInputDialog(FRAME, "Destino para '" + sel.getFileName() + "':", "Mover", JOptionPane.QUESTION_MESSAGE);
                    if (d != null && !d.trim().isEmpty()) {
                        handleCommand("move i:" + sel.getIndex() + " " + d, true);
                        handleCommand("ls", true);
                    }
                } else JOptionPane.showMessageDialog(FRAME, "Nenhum item selecionado!");
            }
        }));
        btnGroups.add(toolbarBtn("Copiar", TEXT, new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                FileInfo sel = selectedFileInfo.get();
                if (sel != null && sel.getIndex() != -1) {
                    String d = JOptionPane.showInputDialog(FRAME, "Destino para copiar '" + sel.getFileName() + "':", "Copiar", JOptionPane.QUESTION_MESSAGE);
                    if (d != null && !d.trim().isEmpty()) {
                        handleCommand("copy i:" + sel.getIndex() + " " + d, true);
                        handleCommand("ls", true);
                    }
                } else JOptionPane.showMessageDialog(FRAME, "Nenhum item selecionado!");
            }
        }));
        btnGroups.add(toolbarBtn("Zipar", TEXT, new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                FileInfo sel = selectedFileInfo.get();
                if (sel != null && sel.getIndex() != -1) handleCommand("zip i:" + sel.getIndex(), true);
                else JOptionPane.showMessageDialog(FRAME, "Nenhum item selecionado!");
            }
        }));
        btnGroups.add(toolbarBtn("Deszipar", TEXT, new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                FileInfo sel = selectedFileInfo.get();
                if (sel != null && sel.getIndex() != -1) handleCommand("unzip i:" + sel.getIndex(), true);
                else JOptionPane.showMessageDialog(FRAME, "Nenhum item selecionado!");
            }
        }));
        btnGroups.add(toolbarSep());

        // --- Create/Delete ---
        btnGroups.add(toolbarAccentBtn("+ Pasta", new Color(130, 255, 180), new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                String fn = JOptionPane.showInputDialog(FRAME, "Nome da nova pasta:", "Criar Pasta", JOptionPane.QUESTION_MESSAGE);
                if (fn != null && !fn.trim().isEmpty()) {
                    handleCommand("mkdir " + fn.trim(), true);
                    handleCommand("ls", true);
                }
            }
        }));
        btnGroups.add(toolbarBtn("Copiar Caminho", new Color(180, 220, 255), new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                FileInfo sel = selectedFileInfo.get();
                String separator = currentFolderPath.contains("/") ? "/" : "\\";
                String path;
                if (sel != null && sel.getIndex() != -1) {
                    path = currentFolderPath + separator + sel.getFileName();
                } else {
                    path = currentFolderPath;
                }
                java.awt.datatransfer.StringSelection selection = new java.awt.datatransfer.StringSelection(path);
                Toolkit.getDefaultToolkit().getSystemClipboard().setContents(selection, null);
                JOptionPane.showMessageDialog(FRAME, "Caminho copiado:\n" + path, "Copiado", JOptionPane.INFORMATION_MESSAGE);
            }
        }));
        btnGroups.add(toolbarBtn("Deletar", DANGER, new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                FileInfo sel = selectedFileInfo.get();
                if (sel != null && sel.getIndex() != -1) {
                    int c = JOptionPane.showConfirmDialog(FRAME, "Deletar '" + sel.getFileName() + "'?", "Confirmar", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                    if (c == JOptionPane.YES_OPTION) {
                        handleCommand("del i:" + sel.getIndex(), true);
                        handleCommand("ls", true);
                    }
                } else JOptionPane.showMessageDialog(FRAME, "Nenhum item selecionado!");
            }
        }));

        toolbar.add(btnGroups, BorderLayout.CENTER);

        root.add(header, BorderLayout.NORTH);
        root.add(scrollPane, BorderLayout.CENTER);
        root.add(toolbar, BorderLayout.SOUTH);

        FRAME.setContentPane(root);
        if (ServerGUI.DARK_MODE) SwingUtilities.updateComponentTreeUI(FRAME);
        FRAME.setVisible(true);
        if (extended != -1) FRAME.setExtendedState(extended);
    }

    private static JButton toolbarBtn(String text, final Color fg, java.awt.event.ActionListener action) {
        final JButton b = new JButton(text);
        b.setFont(new Font("Consolas", Font.BOLD, 11));
        b.setForeground(fg);
        b.setBackground(new Color(22, 24, 32));
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(50, 60, 75), 1, true),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(action);
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                b.setBackground(new Color(30, 45, 55));
                b.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(40, 255, 200, 120), 1, true),
                        BorderFactory.createEmptyBorder(6, 10, 6, 10)));
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                b.setBackground(new Color(22, 24, 32));
                b.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(50, 60, 75), 1, true),
                        BorderFactory.createEmptyBorder(6, 10, 6, 10)));
            }
        });
        return b;
    }

    private static JButton toolbarAccentBtn(String text, final Color accent, java.awt.event.ActionListener action) {
        final JButton b = new JButton(text);
        b.setFont(new Font("Consolas", Font.BOLD, 11));
        b.setForeground(new Color(10, 12, 18));
        b.setBackground(accent);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(action);
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                b.setBackground(accent.brighter());
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                b.setBackground(accent);
            }
        });
        return b;
    }

    private static JSeparator toolbarSep() {
        JSeparator sep = new JSeparator(JSeparator.VERTICAL);
        sep.setPreferredSize(new Dimension(1, 24));
        sep.setForeground(new Color(50, 60, 75));
        return sep;
    }

    public static void readFolder(File folder, Map<String, String> files, String base) {
        for (File file : folder.listFiles()) {
            if (file.isDirectory()) {
                readFolder(file, files, base + "/" + file.getName());
            } else {
                files.put(base + "/" + file.getName(), base + "/" + file.getName());
            }
        }
    }

    public static void createZip(File folder, File destiny) throws IOException {
        Map<String, String> files = new HashMap<>();
        readFolder(folder, files, folder.getName());
        createZip(files, destiny);
    }

    public static void createZip(Map<String, String> files, File destiny) throws IOException {
        if (!destiny.exists()) {
            destiny.createNewFile();
        }

        int BUFFER = 2048;
        BufferedInputStream origin;
        FileOutputStream dest = new FileOutputStream(destiny);
        ZipOutputStream out = new ZipOutputStream(new BufferedOutputStream(dest));
        for (String file : files.keySet()) {
            byte[] data = new byte[BUFFER];
            FileInputStream fileInput = new FileInputStream(file);
            origin = new BufferedInputStream(fileInput, BUFFER);
            ZipEntry entry = new ZipEntry(files.get(file));
            out.putNextEntry(entry);
            int count;
            while ((count = origin.read(data, 0, BUFFER)) != -1) {
                out.write(data, 0, count);
                out.flush();
            }
            origin.close();
        }
        out.flush();
        out.close();
    }

    public static void deleteFile(File file) {
        if (file.exists()) {
            deleteFile(file.toPath());
        }
    }

    public static void deleteFile(Path path) {
        try {
            Files.walkFileTree(path, new SimpleFileVisitor<Path>() {

                private FileVisitResult handleException(IOException exception) {
                    return FileVisitResult.TERMINATE;
                }

                @Override
                public FileVisitResult postVisitDirectory(Path dir, IOException exception) throws IOException {
                    if (exception != null) {
                        return handleException(exception);
                    }
                    Files.delete(dir);
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                    Files.delete(file);
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult visitFileFailed(Path file, IOException exception) {
                    return handleException(exception);
                }
            });
        } catch (Exception ignored) {
        }
    }

    public static void sendFile(String input) {
        File file = new File("connect/" + input);
        if (!file.exists()) {
            ConnectServer.msg("Arquivo não encontrado para envio!");
            return;
        }
        boolean temp = false;
        if (file.isDirectory()) {
            temp = true;
            ConnectServer.msg("Pasta " + file.getName() + " sendo zipada para envio...");
            try {
                ServerFileComponents.createZip(file, new File("connect/file.zip"));
            } catch (Exception exception) {
                ConnectServer.msg("Ocorreu um erro ao zipar a pasta " + file.getName());
                return;
            }
            file = new File("connect/file.zip");
        }
        ConnectServer.msg("Preparando-se para enviar arquivo" + (ConnectServer.SELECTED_CLIENT == -1 ? " para todos os clientes..." : "..."));
        File fileToSend = file;
        boolean temporary = temp;
        ConnectServer.EXECUTOR.schedule(ConnectServer.runnable(() -> new Thread(() -> {
            int toSend = 1;
            if (ConnectServer.SELECTED_CLIENT == -1) {
                if (ConnectServer.CLIENTS.isEmpty()) {
                    ConnectServer.msg("Não possui nenhum cliente conectado no momento!");
                } else {
                    Collection<ClientHandler> clientHandlerList = new ArrayList<>(ConnectServer.CLIENTS.values());
                    toSend = clientHandlerList.size();
                    for (ClientHandler clientHandler : clientHandlerList) {
                        clientHandler.send("send " + fileToSend.getName());
                    }
                }
            } else {
                ClientHandler client = ConnectServer.CLIENTS.get(ConnectServer.SELECTED_CLIENT);
                client.send("send " + fileToSend.getName());
            }

            try {
                int connected = 0;
                while (connected < toSend) {
                    try (Socket clientSocket = sendFileSockets.take();
                         DataOutputStream dos = new DataOutputStream(clientSocket.getOutputStream());
                         BufferedInputStream bis = new BufferedInputStream(new FileInputStream(fileToSend))) {
                        connected++;
                        try {
                            dos.writeUTF(fileToSend.getName());
                            dos.flush();
                            dos.writeUTF(fileToSend.getName());
                            dos.flush();
                            dos.writeUTF("temp:" + temporary);
                            dos.flush();

                            byte[] buffer = new byte[4096];
                            int bytesRead;
                            while ((bytesRead = bis.read(buffer)) != -1) {
                                dos.write(buffer, 0, bytesRead);
                                ConnectServer.addBytes(fileToSend.length(), true);
                            }
                        } catch (Exception exception) {
                            ConnectServer.msg("Ocorreu um erro ao enviar um arquivo via socket pós conexão!");
                        }
                    } catch (Exception exception) {
                        ConnectServer.msg("Ocorreu um erro ao enviar um arquivo via socket...");
                    }
                }

                if (temporary) {
                    ServerFileComponents.deleteFile(fileToSend);
                }
            } catch (Exception exception) {
                ConnectServer.msg("Ocorreu um erro ao enviar o arquivo para o cliente! (" + exception.getMessage() + ")");
            }
        }).start()), 100, TimeUnit.MILLISECONDS);
    }

    public static void handleUpdate() {
        File connectFile = new File("connect/Connect.jar");
        if (!connectFile.exists()) {
            JOptionPane.showMessageDialog(null, "Crie uma build no botão 'Criar Build' para enviar uma atualização!", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }

        sendFile("Connect.jar");
    }

    // ======== VISUAIS AUXILIARES (dentro de ServerFileComponents) ========
    private static Color accent() {
        return new Color(40, 255, 200);
    }

    private static Color accentSoft() {
        return new Color(40, 255, 200, 90);
    }

    private static JButton neonButton(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("Consolas", Font.BOLD, 12));
        b.setForeground(new Color(14, 16, 20));
        b.setBackground(accent());
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(120, 255, 230), 1, true),
                BorderFactory.createEmptyBorder(8, 14, 8, 14)
        ));
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                b.setBackground(new Color(80, 255, 225));
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                b.setBackground(accent());
            }
        });
        return b;
    }

    private static JButton ghostButton(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("Consolas", Font.BOLD, 12));
        b.setForeground(new Color(210, 255, 245));
        b.setBackground(new Color(24, 26, 34));
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(accentSoft(), 1, true),
                BorderFactory.createEmptyBorder(8, 14, 8, 14)
        ));
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                b.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(accent(), 1, true),
                        BorderFactory.createEmptyBorder(8, 14, 8, 14)
                ));
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                b.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(accentSoft(), 1, true),
                        BorderFactory.createEmptyBorder(8, 14, 8, 14)
                ));
            }
        });
        return b;
    }

    private static JButton ghostDangerButton(String text) {
        JButton b = ghostButton(text);
        b.setForeground(new Color(255, 180, 180));
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(255, 90, 90, 160), 1, true),
                BorderFactory.createEmptyBorder(8, 14, 8, 14)
        ));
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                b.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(255, 120, 120), 1, true),
                        BorderFactory.createEmptyBorder(8, 14, 8, 14)
                ));
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                b.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(255, 90, 90, 160), 1, true),
                        BorderFactory.createEmptyBorder(8, 14, 8, 14)
                ));
            }
        });
        return b;
    }

    // Painel com degradê sutil
    private static class NeonGradientPanel extends JPanel {
        private final Color c1, c2;

        NeonGradientPanel(Color c1, Color c2) {
            this.c1 = c1;
            this.c2 = c2;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            GradientPaint gp = new GradientPaint(0, 0, c1, 0, h, c2);
            g2.setPaint(gp);
            g2.fillRect(0, 0, w, h);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Scrollbars temáticas sem libs extras
    private static void tweakScrollbars(JScrollPane sp) {
        sp.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(40, 255, 200, 90), 1, true),
                BorderFactory.createEmptyBorder(2, 2, 2, 2)
        ));
        sp.getVerticalScrollBar().setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = new Color(40, 255, 200, 100);
                this.trackColor = new Color(14, 16, 22);
            }
        });
        sp.getHorizontalScrollBar().setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = new Color(40, 255, 200, 100);
                this.trackColor = new Color(14, 16, 22);
            }
        });
    }

}
