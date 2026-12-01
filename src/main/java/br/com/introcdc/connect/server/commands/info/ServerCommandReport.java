package br.com.introcdc.connect.server.commands.info;
/*
 * Written by IntroCDC, Bruno Coêlho at 01/12/2026 - 00:00
 */

import br.com.introcdc.connect.server.command.ServerCommand;
import br.com.introcdc.connect.server.components.ServerReportComponents;

public class ServerCommandReport extends ServerCommand {

    public ServerCommandReport() {
        super("report", "relatorio", "relatório");
    }

    @Override
    public void execute(String command, String input) throws Exception {
        new Thread(ServerReportComponents::generateReport).start();
    }

}
