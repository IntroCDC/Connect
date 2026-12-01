package br.com.introcdc.connect.client.commands.security;

import br.com.introcdc.connect.client.command.ClientCommand;

import java.net.*;
import java.util.Collections;
import java.util.Enumeration;

public class ClientCommandNetInfo extends ClientCommand {

    public ClientCommandNetInfo() {
        super("netinfo");
    }

    @Override
    public void execute(String command, String input) throws Exception {
        StringBuilder sb = new StringBuilder();
        sb.append("> Informações de Rede\n");

        try {
            InetAddress localHost = InetAddress.getLocalHost();
            sb.append("Hostname: ").append(localHost.getHostName()).append("\n");
            sb.append("IP Local: ").append(localHost.getHostAddress()).append("\n");
        } catch (Exception e) {
            sb.append("Hostname: Indisponível\n");
        }

        sb.append("\n> Interfaces de Rede:\n");
        Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
        int count = 0;

        for (NetworkInterface ni : Collections.list(interfaces)) {
            if (!ni.isUp()) continue;

            count++;
            sb.append("\n[").append(ni.getDisplayName()).append("]\n");
            sb.append("  Nome: ").append(ni.getName()).append("\n");

            byte[] mac = ni.getHardwareAddress();
            if (mac != null) {
                StringBuilder macStr = new StringBuilder();
                for (int i = 0; i < mac.length; i++) {
                    macStr.append(String.format("%02X", mac[i]));
                    if (i < mac.length - 1) macStr.append(":");
                }
                sb.append("  MAC: ").append(macStr).append("\n");
            }

            sb.append("  MTU: ").append(ni.getMTU()).append("\n");
            sb.append("  Loopback: ").append(ni.isLoopback() ? "Sim" : "Não").append("\n");
            sb.append("  Virtual: ").append(ni.isVirtual() ? "Sim" : "Não").append("\n");

            for (InterfaceAddress ia : ni.getInterfaceAddresses()) {
                sb.append("  IP: ").append(ia.getAddress().getHostAddress());
                sb.append("/").append(ia.getNetworkPrefixLength());
                if (ia.getBroadcast() != null) {
                    sb.append(" (Broadcast: ").append(ia.getBroadcast().getHostAddress()).append(")");
                }
                sb.append("\n");
            }
        }

        sb.append("\nTotal de interfaces ativas: ").append(count);

        try {
            sb.append("\nGateway padrão: ").append(getDefaultGateway());
        } catch (Exception ignored) {
        }

        msg(sb.toString());
    }

    private String getDefaultGateway() {
        try {
            Process process = Runtime.getRuntime().exec("cmd /c ipconfig | findstr \"Gateway\"");
            java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.InputStreamReader(process.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.contains(":")) {
                    String gw = line.substring(line.lastIndexOf(":") + 1).trim();
                    if (!gw.isEmpty()) return gw;
                }
            }
        } catch (Exception ignored) {
        }
        return "Indisponível";
    }
}
