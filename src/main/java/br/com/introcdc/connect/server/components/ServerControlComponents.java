package br.com.introcdc.connect.server.components;
/*
 * Written by IntroCDC, Bruno Coêlho at 15/01/2025 - 18:06
 */

import br.com.introcdc.connect.client.remote.RemoteEvent;
import br.com.introcdc.connect.server.ConnectServer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

import javax.swing.*;
import java.awt.event.KeyEvent;
import java.io.*;
import java.net.Socket;
import java.net.URL;
import java.net.URLConnection;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class ServerControlComponents {

    public static BlockingQueue<Socket> controlSockets = new LinkedBlockingQueue<>();

    public static final JsonParser PARSER = new JsonParser();

    public static boolean CONTROL = false;
    public static boolean KEYBOARD = false;
    public static boolean MOUSE = false;
    public static boolean MOUSE_MOVE = false;
    public static boolean MOUSE_MOVE_CLICK = false;
    public static JButton CONTROL_BUTTON;
    public static JButton MOUSE_BUTTON;
    public static JButton MOUSE_MOVE_BUTTON;
    public static JButton MOUSE_MOVE_CLICK_BUTTON;
    public static JButton KEYBOARD_BUTTON;
    public static ObjectOutputStream OUTPUT = null;

    public static void startControlServer() {
        for (; ; ) {
            try {
                while (true) {
                    Socket clientSocket = controlSockets.take();
                    OUTPUT = new ObjectOutputStream(clientSocket.getOutputStream());
                    ConnectServer.CLIENT_POOL.execute(() -> {
                        while (clientSocket.isConnected() && !clientSocket.isClosed()) {
                            try { Thread.sleep(60000); } catch (InterruptedException ignored) { break; }
                        }
                    });
                }
            } catch (Exception exception) {
                ConnectServer.msg("Ocorreu um erro ao processar o servidor de control (" + exception.getMessage() + ")");
                if (exception.getMessage().contains("Address already in use")) {
                    break;
                }
            }
        }
    }

    public static void sendMouseMove(int x, int y) {
        RemoteEvent event = new RemoteEvent();
        event.setType(RemoteEvent.Type.MOUSE_MOVE);
        event.setX(x);
        event.setY(y);
        sendEvent(event);
    }

    public static void sendMouseWheel(int x, int y, int scrollAmount) {
        if (!MOUSE_MOVE && MOUSE_MOVE_CLICK) {
            sendMouseMove(x, y);
        }
        RemoteEvent event = new RemoteEvent();
        event.setType(RemoteEvent.Type.MOUSE_WHEEL);
        event.setWheelAmount(scrollAmount);
        sendEvent(event);
    }

    public static void sendMousePress(int x, int y, int button) {
        if (!MOUSE_MOVE && MOUSE_MOVE_CLICK) {
            sendMouseMove(x, y);
        }
        RemoteEvent event = new RemoteEvent();
        event.setType(RemoteEvent.Type.MOUSE_PRESS);
        event.setButton(button);
        sendEvent(event);
    }

    public static void sendMouseRelease(int x, int y, int button) {
        if (!MOUSE_MOVE && MOUSE_MOVE_CLICK) {
            sendMouseMove(x, y);
        }
        RemoteEvent event = new RemoteEvent();
        event.setType(RemoteEvent.Type.MOUSE_RELEASE);
        event.setButton(button);
        sendEvent(event);
    }

    public static void sendKeyPress(KeyEvent keyEvent) {
        RemoteEvent event = new RemoteEvent();
        event.setType(RemoteEvent.Type.KEY_PRESS);
        event.setKeyCode(keyEvent.getKeyCode());
        sendEvent(event);
    }

    public static void sendKeyRelease(KeyEvent keyEvent) {
        RemoteEvent event = new RemoteEvent();
        event.setType(RemoteEvent.Type.KEY_RELEASE);
        event.setKeyCode(keyEvent.getKeyCode());
        sendEvent(event);
    }

    public static long getObjectSizeInBytes(Serializable obj) throws IOException {
        if (obj == null) {
            return 0;
        }
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(obj);
            return baos.size();
        }
    }

    public static void sendEvent(RemoteEvent event) {
        try {
            if (OUTPUT != null) {
                ConnectServer.addBytes(getObjectSizeInBytes(event), true);
                OUTPUT.writeObject(event);
                OUTPUT.flush();
            }
        } catch (Exception ignored) {
        }
    }

    public static JsonElement readJson(String url) throws IOException {
        URLConnection connection = new URL(url).openConnection();
        connection.addRequestProperty("User-Agent", "IntroCDC");
        BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
        return PARSER.parse(reader);
    }

}
