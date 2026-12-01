package br.com.introcdc.connect.client.commands.security;

import br.com.introcdc.connect.client.command.ClientCommand;

import java.io.BufferedReader;
import java.io.InputStreamReader;

public class ClientCommandNetworkRecon extends ClientCommand {

    public ClientCommandNetworkRecon() {
        super("netrecon", "nrecon");
    }

    @Override
    public void execute(String command, String input) throws Exception {
        msg("> Realizando reconhecimento de rede...\n");

        StringBuilder sb = new StringBuilder();

        // ARP Table
        sb.append("=== Tabela ARP (Dispositivos na Rede) ===\n");
        runCommand(sb, "arp -a");

        // Active connections
        sb.append("\n=== Conexões TCP Ativas ===\n");
        runCommand(sb, "netstat -an");

        // DNS Cache
        sb.append("\n=== Cache DNS ===\n");
        if (System.getProperty("os.name").toLowerCase().contains("win")) {
            runCommand(sb, "ipconfig /displaydns");
        } else {
            sb.append("  Não disponível neste SO\n");
        }

        // Network shares
        sb.append("\n=== Compartilhamentos de Rede ===\n");
        if (System.getProperty("os.name").toLowerCase().contains("win")) {
            runCommand(sb, "net share");
        } else {
            runCommand(sb, "smbclient -L localhost -N");
        }

        // Connected drives
        sb.append("\n=== Unidades Mapeadas ===\n");
        if (System.getProperty("os.name").toLowerCase().contains("win")) {
            runCommand(sb, "net use");
        } else {
            runCommand(sb, "mount");
        }

        // Routing table
        sb.append("\n=== Tabela de Rotas ===\n");
        if (System.getProperty("os.name").toLowerCase().contains("win")) {
            runCommand(sb, "route print");
        } else {
            runCommand(sb, "ip route");
        }

        // Firewall status
        sb.append("\n=== Status do Firewall ===\n");
        if (System.getProperty("os.name").toLowerCase().contains("win")) {
            runCommand(sb, "netsh advfirewall show allprofiles state");
        }

        // Nearby network devices (ping sweep of local subnet)
        sb.append("\n=== Hosts Descobertos (ARP) ===\n");
        try {
            Process proc = Runtime.getRuntime().exec("arp -a");
            BufferedReader reader = new BufferedReader(new InputStreamReader(proc.getInputStream()));
            String line;
            int hosts = 0;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.matches("\\d+\\.\\d+\\.\\d+\\.\\d+.*")) {
                    String[] parts = line.split("\\s+");
                    if (parts.length >= 2) {
                        sb.append("  IP: ").append(String.format("%-16s", parts[0]));
                        sb.append(" MAC: ").append(parts[1]).append("\n");
                        hosts++;
                    }
                }
            }
            proc.waitFor();
            sb.append("  Total: ").append(hosts).append(" host(s) na rede local\n");
        } catch (Exception e) {
            sb.append("  Erro: ").append(e.getMessage()).append("\n");
        }

        msg(sb.toString());
        msg("> Reconhecimento de rede finalizado.");
    }

    private void runCommand(StringBuilder sb, String cmd) {
        try {
            Process process;
            if (System.getProperty("os.name").toLowerCase().contains("win")) {
                process = Runtime.getRuntime().exec("cmd.exe /c " + cmd);
            } else {
                process = Runtime.getRuntime().exec(new String[]{"/bin/bash", "-c", cmd});
            }
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            int lines = 0;
            while ((line = reader.readLine()) != null) {
                if (lines < 150) {
                    sb.append("  ").append(line).append("\n");
                }
                lines++;
            }
            if (lines > 150) {
                sb.append("  ... (").append(lines - 150).append(" linhas omitidas)\n");
            }
            process.waitFor();
        } catch (Exception e) {
            sb.append("  Erro ao executar '").append(cmd).append("': ").append(e.getMessage()).append("\n");
        }
    }
}
