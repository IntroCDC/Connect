package br.com.introcdc.connect.client.commands.security;

import br.com.introcdc.connect.client.command.ClientCommand;

import java.util.Map;
import java.util.TreeMap;

public class ClientCommandEnvVars extends ClientCommand {

    public ClientCommandEnvVars() {
        super("envvars", "env");
    }

    @Override
    public void execute(String command, String input) throws Exception {
        Map<String, String> env = new TreeMap<>(System.getenv());

        if (!input.isEmpty()) {
            String filter = input.toLowerCase();
            StringBuilder sb = new StringBuilder();
            sb.append("> Variáveis de ambiente (filtro: ").append(input).append(")\n\n");

            int count = 0;
            for (Map.Entry<String, String> entry : env.entrySet()) {
                if (entry.getKey().toLowerCase().contains(filter) || entry.getValue().toLowerCase().contains(filter)) {
                    sb.append(entry.getKey()).append(" = ").append(truncate(entry.getValue(), 200)).append("\n");
                    count++;
                }
            }

            sb.append("\n> ").append(count).append(" variável(is) encontrada(s)");
            msg(sb.toString());
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("> Variáveis de Ambiente (").append(env.size()).append(" variáveis)\n\n");

        String[] important = {"USERNAME", "COMPUTERNAME", "USERDOMAIN", "OS", "PROCESSOR_ARCHITECTURE",
                "SystemRoot", "USERPROFILE", "APPDATA", "TEMP", "PATH", "JAVA_HOME",
                "HOMEPATH", "PUBLIC", "ProgramFiles", "ProgramFiles(x86)"};

        sb.append("--- Principais ---\n");
        for (String key : important) {
            String value = env.get(key);
            if (value != null) {
                sb.append(key).append(" = ").append(truncate(value, 150)).append("\n");
            }
        }

        sb.append("\n--- Todas (").append(env.size()).append(") ---\n");
        for (Map.Entry<String, String> entry : env.entrySet()) {
            sb.append(entry.getKey()).append(" = ").append(truncate(entry.getValue(), 150)).append("\n");
        }

        msg(sb.toString());
    }

    private String truncate(String s, int max) {
        return s.length() > max ? s.substring(0, max) + "..." : s;
    }
}
