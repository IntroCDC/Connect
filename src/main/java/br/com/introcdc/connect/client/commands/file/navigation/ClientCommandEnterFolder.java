package br.com.introcdc.connect.client.commands.file.navigation;
/*
 * Written by IntroCDC, Bruno Coêlho at 15/01/2025 - 16:34
 */

import br.com.introcdc.connect.client.command.ClientCommand;
import br.com.introcdc.connect.client.components.ClientFileComponents;

import java.io.File;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;

public class ClientCommandEnterFolder extends ClientCommand {

    public ClientCommandEnterFolder() {
        super("cd");
    }

    @Override
    public void execute(String command, String input) throws Exception {
        input = input
                .replace("user.dir", System.getProperty("user.dir"))
                .replace("user.home", System.getProperty("user.home"))
                .replace("user.name", System.getProperty("user.name"));
        if (input.isEmpty()) {
            msg("Digite um arquivo ou pasta!");
            return;
        }
        if (input.equalsIgnoreCase("..")) {
            File access = new File(ClientFileComponents.FOLDER).getParentFile();
            if (access == null) {
                msg("Não foi possível acessar uma pasta anterior!");
                return;
            }
            ClientFileComponents.FOLDER = access.getAbsolutePath();
            msg("Acessado: " + access.getAbsolutePath());
            return;
        }
        File file = ClientFileComponents.file(input);
        if (!file.exists()) {
            msg("Pasta não encontrada: " + file.getAbsolutePath());
            return;
        }
        if (file.getName().toLowerCase().endsWith(".lnk")) {
            try {
                String target = resolveShortcut(file);
                if (target != null) {
                    File targetFile = new File(target);
                    if (targetFile.exists() && targetFile.isDirectory()) {
                        ClientFileComponents.FOLDER = targetFile.getAbsolutePath();
                        msg("Acessado (atalho): " + targetFile.getAbsolutePath());
                        return;
                    }
                }
            } catch (Exception ignored) {
            }
            msg("Não é possível resolver o atalho: " + file.getAbsolutePath());
            return;
        }
        if (file.isDirectory() && file.listFiles() != null) {
            ClientFileComponents.FOLDER = file.getAbsolutePath();
            msg("Acessado: " + file.getAbsolutePath());
        } else {
            msg("Não é possível acessar esta pasta: " + file.getAbsolutePath());
        }
    }

    private static String resolveShortcut(File lnkFile) {
        try (RandomAccessFile raf = new RandomAccessFile(lnkFile, "r")) {
            byte[] header = new byte[4];
            raf.read(header);
            if (header[0] != 0x4C) return null;

            raf.seek(0x14);
            int flags = Integer.reverseBytes(raf.readInt());
            boolean hasShellItemIdList = (flags & 0x01) != 0;

            int offset = 0x4C;
            if (hasShellItemIdList) {
                raf.seek(offset);
                short idListSize = Short.reverseBytes(raf.readShort());
                offset += 2 + idListSize;
            }

            raf.seek(offset);
            int fileInfoSize = Integer.reverseBytes(raf.readInt());
            int fileInfoHeaderSize = Integer.reverseBytes(raf.readInt());
            int localBasePathOffset = Integer.reverseBytes(raf.readInt());

            raf.seek(offset + localBasePathOffset);
            byte[] pathBytes = new byte[fileInfoSize - localBasePathOffset];
            raf.read(pathBytes);
            int end = 0;
            while (end < pathBytes.length && pathBytes[end] != 0) end++;
            return new String(pathBytes, 0, end, StandardCharsets.ISO_8859_1);
        } catch (Exception e) {
            return null;
        }
    }

}
