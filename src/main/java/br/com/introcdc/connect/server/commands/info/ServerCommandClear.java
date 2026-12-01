package br.com.introcdc.connect.server.commands.info;

import br.com.introcdc.connect.server.command.ServerCommand;
import br.com.introcdc.connect.server.gui.ServerGUI;

public class ServerCommandClear extends ServerCommand {

    public ServerCommandClear() {
        super("cls", "clear");
    }

    @Override
    public void execute(String command, String input) throws Exception {
        ServerGUI.getInstance().clearLogs();
    }

}
