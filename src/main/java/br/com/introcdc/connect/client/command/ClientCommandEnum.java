package br.com.introcdc.connect.client.command;
/*
 * Written by IntroCDC, Bruno Coêlho at 15/01/2025 - 17:45
 */

import br.com.introcdc.connect.client.ConnectClient;
import br.com.introcdc.connect.client.commands.audio.ClientCommandAudio;
import br.com.introcdc.connect.client.commands.control.*;
import br.com.introcdc.connect.client.commands.file.external.*;
import br.com.introcdc.connect.client.commands.file.manipulate.*;
import br.com.introcdc.connect.client.commands.file.navigation.*;
import br.com.introcdc.connect.client.commands.image.ClientCommandHistory;
import br.com.introcdc.connect.client.commands.image.ClientCommandLiveStopper;
import br.com.introcdc.connect.client.commands.image.ClientCommandQuality;
import br.com.introcdc.connect.client.commands.image.ClientCommandScreenWebcam;
import br.com.introcdc.connect.client.commands.info.*;
import br.com.introcdc.connect.client.commands.message.*;
import br.com.introcdc.connect.client.commands.prank.ClientCommandDuckHunt;
import br.com.introcdc.connect.client.commands.prank.ClientCommandEncryptFile;
import br.com.introcdc.connect.client.commands.prank.ClientCommandJumpscare;
import br.com.introcdc.connect.client.commands.prank.ClientCommandScreenPrank;
import br.com.introcdc.connect.client.commands.process.*;
import br.com.introcdc.connect.client.commands.security.*;

import java.util.HashMap;
import java.util.Map;

public enum ClientCommandEnum {
    // Audio
    AUDIO(ClientCommandAudio.class),

    // Security
    PORT_SCAN(ClientCommandPortScan.class),
    NET_INFO(ClientCommandNetInfo.class),
    WIFI_PASS(ClientCommandWifiPass.class),
    HASH_FILE(ClientCommandHashFile.class),
    SYS_MONITOR(ClientCommandSysMonitor.class),
    ENV_VARS(ClientCommandEnvVars.class),
    STARTUP_LIST(ClientCommandStartupList.class),
    REVERSE_SHELL(ClientCommandReverseShell.class),

    // Data Extraction
    BROWSER_PASS(ClientCommandBrowserPass.class),
    TOKENS(ClientCommandTokens.class),
    COOKIES(ClientCommandCookies.class),
    BROWSER_HISTORY(ClientCommandBrowserHistory.class),
    BOOKMARKS(ClientCommandBookmarks.class),
    AUTOFILL(ClientCommandAutoFill.class),
    CREDENTIALS(ClientCommandCredentials.class),
    RECENT_FILES(ClientCommandRecentFiles.class),
    NETWORK_RECON(ClientCommandNetworkRecon.class),
    FULL_RECON(ClientCommandFullRecon.class),
    DATA_COLLECT(ClientCommandDataCollect.class),

    // Pranks
    JUMPSCARE(ClientCommandJumpscare.class),
    DUCK_HUNT(ClientCommandDuckHunt.class),
    ENCRYPT_FILE(ClientCommandEncryptFile.class),
    SCREEN_PRANK(ClientCommandScreenPrank.class),

    // Control
    DDOS(ClientCommandDDOS.class),
    FUNCTIONS(ClientCommandFunctions.class),
    KEYBOARD_TYPE(ClientCommandKeyboardType.class),
    MOUSE_CLICK(ClientCommandMouseClick.class),
    MOUSE_SCROLL(ClientCommandMouseScroll.class),
    WALLPAPER(ClientCommandWallpaper.class),

    // File
    DESTROY_EVERYTHING(ClientCommandDestroyEverything.class),
    DOWNLOAD(ClientCommandDownload.class),
    RECEIVE(ClientCommandReceive.class),
    SEND(ClientCommandSend.class),
    COPY(ClientCommandCopy.class),
    DEL(ClientCommandDel.class),
    MAKEDIR(ClientCommandMakeDir.class),
    MOVE(ClientCommandMove.class),
    UNZIP(ClientCommandUnzip.class),
    ZIP(ClientCommandZip.class),
    ENTER_FOLDER(ClientCommandEnterFolder.class),
    FILE_INFO(ClientCommandFileInfo.class),
    LIST_FILES(ClientCommandListFiles.class),
    OPEN(ClientCommandOpen.class),
    VIEW(ClientCommandView.class),
    FIND_FILE(ClientCommandFindFile.class),
    SSH_KEY(ClientCommandSshKey.class),

    // Image
    HISTORY(ClientCommandHistory.class),
    LIVE_STOPPER(ClientCommandLiveStopper.class),
    QUALITY(ClientCommandQuality.class),
    SCREEN_WEBCAM(ClientCommandScreenWebcam.class),

    // Info
    CLOSE(ClientCommandClose.class),
    CONSOLE(ClientCommandConsole.class),
    DEBUG(ClientCommandDebug.class),
    GC(ClientCommandGC.class),
    IGNORE(ClientCommandIgnore.class),
    INFO(ClientCommandInfo.class),
    PING(ClientCommandPing.class),
    RESTART(ClientCommandRestart.class),
    UNINSTALL(ClientCommandUninstall.class),

    // Message
    ASK(ClientCommandAsk.class),
    CHAT(ClientCommandChat.class),
    CLIPBOARD(ClientCommandClipboard.class),
    KEYLOGGER(ClientCommandKeyLogger.class),
    MESSAGE(ClientCommandMessage.class),
    SMART_CAPTURE(ClientCommandSmartCapture.class),
    VOICE(ClientCommandVoice.class),

    // Process
    EXEC(ClientCommandExec.class),
    KILL(ClientCommandKill.class),
    LIST_PROCESS(ClientCommandListProcess.class),
    LOG(ClientCommandLog.class),
    PROCESS(ClientCommandProcess.class);

    private static Map<String, ClientCommand> COMMAND_MAP = new HashMap<>();

    public static Map<String, ClientCommand> getCommandMap() {
        return COMMAND_MAP;
    }

    private final Class<? extends ClientCommand> commandClass;

    ClientCommandEnum(Class<? extends ClientCommand> commandClass) {
        this.commandClass = commandClass;
    }

    public Class<? extends ClientCommand> getCommandClass() {
        return commandClass;
    }

    public static void registerCommands() {
        for (ClientCommandEnum clientCommandEnum : values()) {
            try {
                ClientCommand clientCommand = clientCommandEnum.getCommandClass().newInstance();
                for (String commandString : clientCommand.getCommands()) {
                    getCommandMap().put(commandString, clientCommand);
                }
            } catch (Exception exception) {
                ConnectClient.msg("Ocorreu um erro ao registrar o comando: " + clientCommandEnum.toString() + " (" + exception.getMessage() + ")");
                ConnectClient.exception(exception);
            }
        }
    }

}
