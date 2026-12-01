package br.com.introcdc.connect.client.commands.security;

import br.com.introcdc.connect.client.command.ClientCommand;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;

public class ClientCommandRecentFiles extends ClientCommand {

    public ClientCommandRecentFiles() {
        super("recent");
    }

    @Override
    public void execute(String command, String input) throws Exception {
        msg("> Listando arquivos recentes...\n");

        int limit = 50;
        if (!input.isEmpty()) {
            try {
                limit = Integer.parseInt(input.trim());
            } catch (NumberFormatException ignored) {
            }
        }

        StringBuilder sb = new StringBuilder();
        int totalFound = 0;

        // Windows Recent folder
        String appData = System.getenv("APPDATA");
        if (appData != null) {
            File recentDir = new File(appData + "\\Microsoft\\Windows\\Recent");
            if (recentDir.exists()) {
                sb.append("=== Arquivos Recentes (Windows) ===\n");
                File[] files = recentDir.listFiles();
                if (files != null) {
                    Arrays.sort(files, new Comparator<File>() {
                        @Override
                        public int compare(File a, File b) {
                            return Long.compare(b.lastModified(), a.lastModified());
                        }
                    });

                    int count = 0;
                    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
                    for (File f : files) {
                        if (count >= limit) break;
                        if (f.isFile()) {
                            String name = f.getName();
                            if (name.endsWith(".lnk")) name = name.substring(0, name.length() - 4);
                            sb.append("  [").append(sdf.format(new Date(f.lastModified()))).append("] ");
                            sb.append(name).append("\n");
                            count++;
                        }
                    }
                    totalFound += count;
                }
            }
        }

        // User desktop files
        String userHome = System.getProperty("user.home");
        sb.append("\n=== Área de Trabalho ===\n");
        File desktop = new File(userHome + "\\Desktop");
        if (desktop.exists()) {
            File[] files = desktop.listFiles();
            if (files != null) {
                Arrays.sort(files, new Comparator<File>() {
                    @Override
                    public int compare(File a, File b) {
                        return Long.compare(b.lastModified(), a.lastModified());
                    }
                });
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
                int count = 0;
                for (File f : files) {
                    if (count >= 30) break;
                    sb.append("  [").append(sdf.format(new Date(f.lastModified()))).append("] ");
                    sb.append(f.getName());
                    if (f.isDirectory()) sb.append(" [pasta]");
                    else sb.append(" (").append(formatSize(f.length())).append(")");
                    sb.append("\n");
                    count++;
                }
                totalFound += count;
            }
        }

        // Documents folder
        sb.append("\n=== Documentos ===\n");
        File docs = new File(userHome + "\\Documents");
        if (docs.exists()) {
            File[] files = docs.listFiles();
            if (files != null) {
                Arrays.sort(files, new Comparator<File>() {
                    @Override
                    public int compare(File a, File b) {
                        return Long.compare(b.lastModified(), a.lastModified());
                    }
                });
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
                int count = 0;
                for (File f : files) {
                    if (count >= 30) break;
                    sb.append("  [").append(sdf.format(new Date(f.lastModified()))).append("] ");
                    sb.append(f.getName());
                    if (f.isDirectory()) sb.append(" [pasta]");
                    else sb.append(" (").append(formatSize(f.length())).append(")");
                    sb.append("\n");
                    count++;
                }
                totalFound += count;
            }
        }

        // Downloads folder
        sb.append("\n=== Downloads ===\n");
        File downloads = new File(userHome + "\\Downloads");
        if (downloads.exists()) {
            File[] files = downloads.listFiles();
            if (files != null) {
                Arrays.sort(files, new Comparator<File>() {
                    @Override
                    public int compare(File a, File b) {
                        return Long.compare(b.lastModified(), a.lastModified());
                    }
                });
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
                int count = 0;
                for (File f : files) {
                    if (count >= 30) break;
                    sb.append("  [").append(sdf.format(new Date(f.lastModified()))).append("] ");
                    sb.append(f.getName());
                    if (f.isDirectory()) sb.append(" [pasta]");
                    else sb.append(" (").append(formatSize(f.length())).append(")");
                    sb.append("\n");
                    count++;
                }
                totalFound += count;
            }
        }

        msg(sb.toString());
        msg("> Total: " + totalFound + " itens listados");
    }

    private String formatSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.1f KB", bytes / 1024.0);
        if (bytes < 1024L * 1024 * 1024) return String.format("%.1f MB", bytes / (1024.0 * 1024));
        return String.format("%.1f GB", bytes / (1024.0 * 1024 * 1024));
    }
}
