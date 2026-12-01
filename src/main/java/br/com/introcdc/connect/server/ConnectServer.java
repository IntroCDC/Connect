package br.com.introcdc.connect.server;
/*
 * Written by IntroCDC, Bruno Coêlho at 13/01/2025 - 13:47
 */

import br.com.introcdc.connect.Connect;
import br.com.introcdc.connect.server.command.ServerCommand;
import br.com.introcdc.connect.server.command.ServerCommandEnum;
import br.com.introcdc.connect.server.components.ServerAudioComponents;
import br.com.introcdc.connect.server.components.ServerControlComponents;
import br.com.introcdc.connect.server.components.ServerFileComponents;
import br.com.introcdc.connect.server.connection.ClientHandler;
import br.com.introcdc.connect.server.connection.SocketKeepAlive;
import br.com.introcdc.connect.server.gui.ServerGUI;

import javax.swing.*;
import java.io.DataInputStream;
import java.io.File;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class ConnectServer {

    public static void main(String[] args) {
        startServer();
    }

    public static final ScheduledExecutorService EXECUTOR =
            Executors.newScheduledThreadPool(10);

    public static final ExecutorService CLIENT_POOL =
            new ThreadPoolExecutor(4, 200, 60L, TimeUnit.SECONDS,
                    new SynchronousQueue<Runnable>(),
                    new ThreadFactory() {
                        private final AtomicInteger count = new AtomicInteger(0);

                        @Override
                        public Thread newThread(Runnable r) {
                            Thread t = new Thread(r, "Client-Handler-" + count.incrementAndGet());
                            t.setDaemon(true);
                            return t;
                        }
                    });

    public static final int MAX_CLIENTS = 500;

    public static Runnable runnable(Runnable runnable) {
        return () -> {
            try {
                runnable.run();
            } catch (Exception exception) {
                exception.printStackTrace();
            }
        };
    }

    public static final Map<Integer, ClientHandler> CLIENTS = new ConcurrentHashMap<>();
    public static final Set<Integer> TESTING = ConcurrentHashMap.newKeySet();
    public static volatile int SELECTED_CLIENT = 0;
    public static final List<String> CONNECTED_KEYS = new CopyOnWriteArrayList<>();
    public static volatile boolean DISCONNECT_DUPLICATE = false;
    public static final AtomicLong BYTES_SENT = new AtomicLong(0);
    public static final AtomicLong BYTES_RECEIVED = new AtomicLong(0);
    private static final AtomicInteger ID_COUNTER = new AtomicInteger(0);

    public static void addBytes(long bytes, boolean sent) {
        if (sent) {
            BYTES_SENT.addAndGet(bytes);
        } else {
            BYTES_RECEIVED.addAndGet(bytes);
        }
    }

    public static void handleCommand(String command) {
        String lower = command.toLowerCase();

        if (ServerCommand.handleCommand(lower)) {
            return;
        }
        if (SELECTED_CLIENT == 0) {
            msg("Cliente não selecionado!");
        } else {
            if (lower.startsWith("send ")) {
                ServerFileComponents.sendFile(command.substring(5));
            } else if (lower.startsWith("chat ")) {
                ClientHandler.handleChat(command.substring(5));
            } else if (lower.startsWith("audio ")) {
                ServerAudioComponents.handleAudio(command.substring(6));
            } else if (lower.equalsIgnoreCase("update")) {
                ServerFileComponents.handleUpdate();
            } else {
                if (SELECTED_CLIENT == -1) {
                    if (CLIENTS.isEmpty()) {
                        msg("Não possui nenhum cliente conectado no momento!");
                    } else {
                        msg("Enviando o comando \"" + command + "\" para " + CLIENTS.size() + " clientes!");
                        for (ClientHandler clientHandler : new ArrayList<>(CLIENTS.values())) {
                            clientHandler.send(command);
                        }
                    }
                } else {
                    ClientHandler client = CLIENTS.get(SELECTED_CLIENT);
                    client.send(command);
                }
            }
        }
    }

    public static void msg(String message) {
        msg(message, true);
    }

    public static void msg(String message, boolean fast) {
        ServerGUI.log(message);
    }

    public static void startServer() {
        new File("connect").mkdir();
        ServerGUI.showGUI();
        ServerCommandEnum.registerCommands();
        new Thread(ServerControlComponents::startControlServer).start();
        new Thread(ConnectServer::startServerConsole).start();

        new Thread(() -> {
            try (ServerSocket serverSocket = new ServerSocket(Connect.PORT)) {
                msg("Servidor iniciado na porta " + Connect.PORT + " (máx " + MAX_CLIENTS + " clientes)", false);
                new Thread(() -> ServerGUI.getInstance().monitorTraffic()).start();
                for (; ; ) {
                    Socket clientSocket = serverSocket.accept();
                    CLIENT_POOL.execute(() -> {
                        try {
                            DataInputStream dis = new DataInputStream(clientSocket.getInputStream());
                            String handshake = dis.readUTF();
                            if (handshake.equals("MAIN")) {
                                if (CLIENTS.size() >= MAX_CLIENTS) {
                                    msg("Limite de clientes atingido (" + MAX_CLIENTS + "), conexão recusada: " + clientSocket.getInetAddress());
                                    clientSocket.close();
                                    return;
                                }
                                int id = ID_COUNTER.incrementAndGet();
                                TESTING.add(id);
                                ClientHandler handler = new ClientHandler(clientSocket, id);
                                SocketKeepAlive keepAlive = new SocketKeepAlive(handler);
                                handler.setKeepAlive(keepAlive);
                                CLIENT_POOL.execute(keepAlive);
                                CLIENT_POOL.execute(handler);
                                CLIENTS.put(id, handler);
                                ServerGUI.addClient(String.valueOf(id));
                                TESTING.remove(id);
                            } else if (handshake.startsWith("SECONDARY:")) {
                                String[] parts = handshake.split(":");
                                String key = parts[1];
                                String type = parts[2];
                                ClientHandler handler = null;
                                for (ClientHandler ch : CLIENTS.values()) {
                                    if (ch.getClientKey() != null && ch.getClientKey().equals(key)) {
                                        handler = ch;
                                        break;
                                    }
                                }
                                if (type.equals("CONTROL")) {
                                    ServerControlComponents.controlSockets.put(clientSocket);
                                } else if (type.equals("SEND_FILE")) {
                                    ServerFileComponents.sendFileSockets.put(clientSocket);
                                } else if (handler != null) {
                                    switch (type) {
                                        case "ICON_WEBCAM":
                                            handler.iconWebcamSockets.put(clientSocket);
                                            break;
                                        case "ICON_SCREEN":
                                            handler.iconScreenSockets.put(clientSocket);
                                            break;
                                        case "WEBCAM":
                                            handler.webcamSockets.put(clientSocket);
                                            break;
                                        case "SCREEN":
                                            handler.screenSockets.put(clientSocket);
                                            break;
                                        case "VIEW":
                                            handler.viewSockets.put(clientSocket);
                                            break;
                                        case "AUDIO_USER":
                                            handler.audioUserSockets.put(clientSocket);
                                            break;
                                        case "AUDIO_SERVER":
                                            handler.audioServerSockets.put(clientSocket);
                                            break;
                                        case "RECEIVE_FILE":
                                            handler.receiveFileSockets.put(clientSocket);
                                            break;
                                        default:
                                            clientSocket.close();
                                    }
                                } else {
                                    clientSocket.close();
                                }
                            } else {
                                clientSocket.close();
                            }
                        } catch (Exception exception) {
                            try {
                                clientSocket.close();
                            } catch (Exception ex) {
                            }
                        }
                    });
                }
            } catch (Exception exception) {
                msg("Ocorreu um erro ao receber uma conexão! (" + exception.getMessage() + ")");
                if (exception.getMessage() != null && exception.getMessage().contains("Address already in use")) {
                    JOptionPane.showMessageDialog(null, "Já possui um servidor rodando neste computador!", "Erro", JOptionPane.ERROR_MESSAGE);
                    System.exit(0);
                }
            }
        }).start();
    }

    public static void startServerConsole() {
        Scanner scanner = new Scanner(System.in);
        if (ServerGUI.getInstance() == null) {
            msg("Para ajuda com comandos, digite: help");
        }
        while (true) {
            String command = scanner.nextLine();
            handleCommand(command);
        }
    }

}
