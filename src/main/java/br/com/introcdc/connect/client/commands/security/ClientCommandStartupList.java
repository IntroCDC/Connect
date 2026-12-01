package br.com.introcdc.connect.client.commands.security;

import br.com.introcdc.connect.client.command.ClientCommand;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;

public class ClientCommandStartupList extends ClientCommand {

    public ClientCommandStartupList() {
        super("startup");
    }

    @Override
    public void execute(String command, String input) throws Exception {
        StringBuilder sb = new StringBuilder();
        sb.append("> Programas de Inicialização\n\n");

        if (System.getProperty("os.name").toLowerCase().contains("win")) {
            sb.append("--- Pasta Startup do Usuário ---\n");
            String startupPath = System.getenv("APPDATA") + "\\Microsoft\\Windows\\Start Menu\\Programs\\Startup";
            listFolder(sb, startupPath);

            sb.append("\n--- Pasta Startup Global ---\n");
            String globalStartup = System.getenv("ProgramData") + "\\Microsoft\\Windows\\Start Menu\\Programs\\StartUp";
            listFolder(sb, globalStartup);

            sb.append("\n--- Registro (Run) ---\n");
            listRegistryRun(sb, "HKLM\\SOFTWARE\\Microsoft\\Windows\\CurrentVersion\\Run", "HKLM (Máquina)");
            listRegistryRun(sb, "HKCU\\SOFTWARE\\Microsoft\\Windows\\CurrentVersion\\Run", "HKCU (Usuário)");

            sb.append("\n--- Tarefas Agendadas ---\n");
            listScheduledTasks(sb);

            sb.append("\n--- Serviços em Execução (auto) ---\n");
            listAutoServices(sb);
        } else {
            sb.append("Sistema não-Windows. Verificando crontab e systemd...\n");
            listLinuxStartup(sb);
        }

        msg(sb.toString());
    }

    private void listFolder(StringBuilder sb, String path) {
        File folder = new File(path);
        if (!folder.exists() || !folder.isDirectory()) {
            sb.append("  Pasta não encontrada: ").append(path).append("\n");
            return;
        }
        File[] files = folder.listFiles();
        if (files == null || files.length == 0) {
            sb.append("  (vazio)\n");
            return;
        }
        for (File f : files) {
            if (f.getName().equals("desktop.ini")) continue;
            sb.append("  ").append(f.getName()).append("\n");
        }
    }

    private void listRegistryRun(StringBuilder sb, String key, String label) {
        try {
            Process process = Runtime.getRuntime().exec("reg query \"" + key + "\"");
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            boolean found = false;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty() && !line.startsWith("HKEY") && line.contains("REG_")) {
                    sb.append("  [").append(label).append("] ").append(line).append("\n");
                    found = true;
                }
            }
            if (!found) sb.append("  [").append(label).append("] (nenhuma entrada)\n");
            process.waitFor();
        } catch (Exception e) {
            sb.append("  Erro ao ler registro: ").append(e.getMessage()).append("\n");
        }
    }

    private void listScheduledTasks(StringBuilder sb) {
        try {
            Process process = Runtime.getRuntime().exec("schtasks /query /fo LIST /v");
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            int count = 0;
            String taskName = "";
            while ((line = reader.readLine()) != null && count < 30) {
                if (line.contains("TaskName") || line.contains("Nome da Tarefa")) {
                    taskName = line.substring(line.indexOf(":") + 1).trim();
                }
                if ((line.contains("Status") && (line.contains("Ready") || line.contains("Running") || line.contains("Pronto")))
                        || (line.contains("Estado") && line.contains("Pronto"))) {
                    if (!taskName.startsWith("\\Microsoft")) {
                        sb.append("  ").append(taskName).append("\n");
                        count++;
                    }
                }
            }
            if (count == 0) sb.append("  (nenhuma tarefa personalizada)\n");
            process.waitFor();
        } catch (Exception e) {
            sb.append("  Erro: ").append(e.getMessage()).append("\n");
        }
    }

    private void listAutoServices(StringBuilder sb) {
        try {
            Process process = Runtime.getRuntime().exec("sc query type= service state= running");
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            int count = 0;
            while ((line = reader.readLine()) != null && count < 25) {
                if (line.contains("DISPLAY_NAME") || line.contains("NOME_DE_EXIBI")) {
                    sb.append("  ").append(line.substring(line.indexOf(":") + 1).trim()).append("\n");
                    count++;
                }
            }
            process.waitFor();
        } catch (Exception e) {
            sb.append("  Erro: ").append(e.getMessage()).append("\n");
        }
    }

    private void listLinuxStartup(StringBuilder sb) {
        try {
            Process process = Runtime.getRuntime().exec("crontab -l");
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.startsWith("#") && !line.isEmpty()) {
                    sb.append("  [cron] ").append(line).append("\n");
                }
            }
            process.waitFor();
        } catch (Exception ignored) {
            sb.append("  Sem crontab\n");
        }
    }
}
