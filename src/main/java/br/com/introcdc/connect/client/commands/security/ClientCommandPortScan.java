package br.com.introcdc.connect.client.commands.security;

import br.com.introcdc.connect.client.command.ClientCommand;

import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class ClientCommandPortScan extends ClientCommand {

    public ClientCommandPortScan() {
        super("portscan");
    }

    private static final int[] COMMON_PORTS = {
            21, 22, 23, 25, 53, 80, 110, 111, 135, 139, 143, 443, 445, 993, 995,
            1433, 1521, 3306, 3389, 5432, 5900, 6379, 8080, 8443, 8888, 27017
    };

    private static final String[] PORT_NAMES = {
            "FTP", "SSH", "Telnet", "SMTP", "DNS", "HTTP", "POP3", "RPC", "MSRPC", "NetBIOS", "IMAP", "HTTPS", "SMB", "IMAPS", "POP3S",
            "MSSQL", "Oracle", "MySQL", "RDP", "PostgreSQL", "VNC", "Redis", "HTTP-Proxy", "HTTPS-Alt", "HTTP-Alt", "MongoDB"
    };

    @Override
    public void execute(String command, String input) throws Exception {
        if (input.isEmpty()) {
            msg("Uso: portscan <ip> [porta-inicio] [porta-fim]");
            msg("Exemplo: portscan 192.168.1.1");
            msg("Exemplo: portscan 192.168.1.1 1 1024");
            return;
        }

        String[] args = input.split(" ");
        String host = args[0];

        if (args.length >= 3) {
            int startPort = Integer.parseInt(args[1]);
            int endPort = Integer.parseInt(args[2]);
            msg("> Port Scan em " + host + " (" + startPort + "-" + endPort + ")...");
            scanRange(host, startPort, endPort);
        } else {
            msg("> Port Scan em " + host + " (portas comuns)...");
            scanCommon(host);
        }
    }

    private void scanCommon(String host) {
        ExecutorService executor = Executors.newFixedThreadPool(20);
        List<Future<String>> futures = new ArrayList<>();

        for (int i = 0; i < COMMON_PORTS.length; i++) {
            final int port = COMMON_PORTS[i];
            final String name = PORT_NAMES[i];
            futures.add(executor.submit(() -> {
                if (isPortOpen(host, port, 1500)) {
                    return "[ABERTA] " + port + "/" + name;
                }
                return null;
            }));
        }

        int openCount = 0;
        for (Future<String> future : futures) {
            try {
                String result = future.get(3, TimeUnit.SECONDS);
                if (result != null) {
                    msg(result);
                    openCount++;
                }
            } catch (Exception ignored) {
            }
        }

        executor.shutdown();
        msg("> Scan finalizado: " + openCount + " porta(s) aberta(s) de " + COMMON_PORTS.length + " testadas");
    }

    private void scanRange(String host, int startPort, int endPort) {
        ExecutorService executor = Executors.newFixedThreadPool(50);
        List<Future<String>> futures = new ArrayList<>();

        for (int port = startPort; port <= endPort; port++) {
            final int p = port;
            futures.add(executor.submit(() -> {
                if (isPortOpen(host, p, 800)) {
                    return "[ABERTA] Porta " + p;
                }
                return null;
            }));
        }

        int openCount = 0;
        for (Future<String> future : futures) {
            try {
                String result = future.get(3, TimeUnit.SECONDS);
                if (result != null) {
                    msg(result);
                    openCount++;
                }
            } catch (Exception ignored) {
            }
        }

        executor.shutdown();
        msg("> Scan finalizado: " + openCount + " porta(s) aberta(s) de " + (endPort - startPort + 1) + " testadas");
    }

    private boolean isPortOpen(String host, int port, int timeout) {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), timeout);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
