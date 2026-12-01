package br.com.introcdc.connect.client.commands.security;

import br.com.introcdc.connect.client.command.ClientCommand;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

public class ClientCommandBookmarks extends ClientCommand {

    private int count;

    public ClientCommandBookmarks() {
        super("bookmarks");
    }

    @Override
    public void execute(String command, String input) throws Exception {
        if (!System.getProperty("os.name").toLowerCase().contains("win")) {
            msg("> Disponível apenas no Windows.");
            return;
        }

        msg("> Extraindo bookmarks dos navegadores...\n");

        List<ClientBrowserUtils.BrowserProfile> browsers = ClientBrowserUtils.findChromiumBrowsers();
        if (browsers.isEmpty()) {
            msg("Nenhum navegador Chromium encontrado.");
            return;
        }

        int totalBookmarks = 0;

        for (ClientBrowserUtils.BrowserProfile browser : browsers) {
            List<String> profiles = ClientBrowserUtils.findProfiles(browser.userDataPath);

            for (String profile : profiles) {
                String profilePath = profile.isEmpty() ? browser.userDataPath : browser.userDataPath + "\\" + profile;
                File bookmarksFile = new File(profilePath, "Bookmarks");
                if (!bookmarksFile.exists()) continue;

                try {
                    String json = new String(Files.readAllBytes(bookmarksFile.toPath()), StandardCharsets.UTF_8);
                    JsonObject root = new JsonParser().parse(json).getAsJsonObject();
                    JsonObject roots = root.getAsJsonObject("roots");
                    if (roots == null) continue;

                    StringBuilder sb = new StringBuilder();
                    sb.append("=== ").append(browser.name);
                    if (!profile.isEmpty()) sb.append(" [").append(profile).append("]");
                    sb.append(" ===\n");

                    count = 0;
                    for (String key : roots.keySet()) {
                        JsonElement element = roots.get(key);
                        if (element.isJsonObject()) {
                            parseBookmarkNode(sb, element.getAsJsonObject(), "  ", input.toLowerCase());
                        }
                    }

                    if (count > 0) {
                        sb.append("  Total: ").append(count).append(" bookmarks\n");
                        msg(sb.toString());
                        totalBookmarks += count;
                    }
                } catch (Exception e) {
                    msg("  Erro ao ler bookmarks " + browser.name + ": " + e.getMessage());
                }
            }
        }

        msg("> Total: " + totalBookmarks + " bookmarks extraídos");
    }

    private void parseBookmarkNode(StringBuilder sb, JsonObject node, String indent, String filter) {
        String type = node.has("type") ? node.get("type").getAsString() : "";

        if ("url".equals(type)) {
            String name = node.has("name") ? node.get("name").getAsString() : "";
            String url = node.has("url") ? node.get("url").getAsString() : "";

            if (!filter.isEmpty()) {
                if (!name.toLowerCase().contains(filter) && !url.toLowerCase().contains(filter)) return;
            }

            sb.append(indent).append(truncate(name, 45)).append("\n");
            sb.append(indent).append("  ").append(truncate(url, 70)).append("\n");
            count++;
        } else if ("folder".equals(type)) {
            String name = node.has("name") ? node.get("name").getAsString() : "Pasta";
            if (node.has("children")) {
                JsonArray children = node.getAsJsonArray("children");
                if (children.size() > 0) {
                    sb.append(indent).append("[").append(name).append("]\n");
                    for (JsonElement child : children) {
                        if (child.isJsonObject()) {
                            parseBookmarkNode(sb, child.getAsJsonObject(), indent + "  ", filter);
                        }
                    }
                }
            }
        }
    }

    private String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() > max ? s.substring(0, max) + "..." : s;
    }
}
