package br.com.introcdc.connect.client.commands.security;

import br.com.introcdc.connect.client.command.ClientCommand;
import br.com.introcdc.connect.client.components.ClientFileComponents;

import java.io.File;
import java.io.FileInputStream;
import java.security.MessageDigest;

public class ClientCommandHashFile extends ClientCommand {

    public ClientCommandHashFile() {
        super("hash");
    }

    @Override
    public void execute(String command, String input) throws Exception {
        if (input.isEmpty()) {
            msg("Uso: hash <arquivo>");
            return;
        }

        File file = new File(ClientFileComponents.FOLDER, input);
        if (!file.exists()) {
            file = new File(input);
        }

        if (!file.exists()) {
            msg("Arquivo não encontrado: " + input);
            return;
        }

        if (file.isDirectory()) {
            msg("Não é possível calcular hash de um diretório.");
            return;
        }

        if (file.length() > 500 * 1024 * 1024) {
            msg("Arquivo muito grande (>" + (file.length() / 1024 / 1024) + "MB). Limite: 500MB");
            return;
        }

        msg("> Hash do arquivo: " + file.getName() + " (" + formatSize(file.length()) + ")");

        String md5 = calculateHash(file, "MD5");
        String sha1 = calculateHash(file, "SHA-1");
        String sha256 = calculateHash(file, "SHA-256");

        StringBuilder sb = new StringBuilder();
        sb.append("MD5:    ").append(md5).append("\n");
        sb.append("SHA-1:  ").append(sha1).append("\n");
        sb.append("SHA-256: ").append(sha256);

        msg(sb.toString());
    }

    private String calculateHash(File file, String algorithm) {
        try {
            MessageDigest digest = MessageDigest.getInstance(algorithm);
            try (FileInputStream fis = new FileInputStream(file)) {
                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = fis.read(buffer)) != -1) {
                    digest.update(buffer, 0, bytesRead);
                }
            }
            byte[] hashBytes = digest.digest();
            StringBuilder hex = new StringBuilder();
            for (byte b : hashBytes) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (Exception e) {
            return "Erro: " + e.getMessage();
        }
    }

    private String formatSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.1f KB", bytes / 1024.0);
        if (bytes < 1024 * 1024 * 1024) return String.format("%.1f MB", bytes / (1024.0 * 1024));
        return String.format("%.2f GB", bytes / (1024.0 * 1024 * 1024));
    }
}
