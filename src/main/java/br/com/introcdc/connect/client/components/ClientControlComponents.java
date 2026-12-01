package br.com.introcdc.connect.client.components;
/*
 * Written by IntroCDC, Bruno Coêlho at 15/01/2025 - 16:56
 */

import br.com.introcdc.connect.Connect;
import br.com.introcdc.connect.client.ConnectClient;
import br.com.introcdc.connect.client.remote.RemoteEvent;
import com.github.sarxos.webcam.Webcam;
import com.sun.jna.Native;
import com.sun.jna.platform.win32.User32;
import com.sun.jna.platform.win32.WinDef;
import oshi.SystemInfo;

import java.awt.*;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.io.DataOutputStream;
import java.io.ObjectInputStream;
import java.net.Socket;
import java.util.concurrent.TimeUnit;

public class ClientControlComponents {

    // Control Variables
    public static Robot ROBOT_INSTANCE;
    public static boolean ROBOT = true;
    private static volatile SystemInfo SYSTEM_INFO;

    public static SystemInfo getSystemInfo() {
        if (SYSTEM_INFO == null) {
            try {
                SYSTEM_INFO = new SystemInfo();
            } catch (Throwable ignored) {
            }
        }
        return SYSTEM_INFO;
    }

    public static void startUpdater() {
        ConnectClient.EXECUTOR.scheduleAtFixedRate(ConnectClient.runnable(ClientControlComponents::sendBasicInfo), 1, 30, TimeUnit.SECONDS);
    }

    public static void sendBasicInfo() {
        int displays = 0;
        int webcams = 0;
        try {
            SystemInfo si = getSystemInfo();
            if (si != null) displays = si.getHardware().getDisplays().size();
        } catch (Throwable ignored) {
        }
        try {
            webcams = Webcam.getWebcams().size();
        } catch (Throwable ignored) {
        }
        String window = "";
        try {
            window = getActiveWindowTitle();
        } catch (Throwable ignored) {
        }
        try {
            ConnectClient.msg("updateinfo " + displays + " " + webcams + " " + window);
        } catch (Throwable ignored) {
        }
    }

    public static void typeString(Robot robot, String text) {
        try {
            for (char c : text.toCharArray()) {
                try {
                    int keyCode = KeyEvent.getExtendedKeyCodeForChar(c);
                    if (KeyEvent.CHAR_UNDEFINED == keyCode) {
                        continue;
                    }

                    if (Character.isUpperCase(c) || ClientFileComponents.isSpecialCharacter(c)) {
                        robot.keyPress(KeyEvent.VK_SHIFT);
                    }

                    robot.keyPress(keyCode);
                    robot.keyRelease(keyCode);

                    if (Character.isUpperCase(c) || ClientFileComponents.isSpecialCharacter(c)) {
                        robot.keyRelease(KeyEvent.VK_SHIFT);
                    }

                    robot.delay(50);

                } catch (IllegalArgumentException ignored) {
                }
            }
            ConnectClient.msg("Texto " + text + " digitado!");
        } catch (Exception exception) {
            ConnectClient.msg("Ocorreu um erro ao digitar um texto! (" + exception.getMessage() + ")");
            ConnectClient.exception(exception);
        }
    }

    public static void clickLeft(Robot robot) {
        robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);
        robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);
    }

    public static void clickRight(Robot robot) {
        robot.mousePress(InputEvent.BUTTON3_DOWN_MASK);
        robot.mouseRelease(InputEvent.BUTTON3_DOWN_MASK);
    }

    public static void clickMiddle(Robot robot) {
        robot.mousePress(InputEvent.BUTTON2_DOWN_MASK);
        robot.mouseRelease(InputEvent.BUTTON2_DOWN_MASK);
    }

    public static void startControlClient() {
        try (Socket socket = new Socket(Connect.IP, Connect.PORT)) {
            new DataOutputStream(socket.getOutputStream()).writeUTF("SECONDARY:" + ConnectClient.KEY + ":CONTROL");
            try (ObjectInputStream ois = new ObjectInputStream(socket.getInputStream())) {

                while (ClientImageComponents.SCREEN_LIVE) {
                    Object obj = ois.readObject();
                    if (obj instanceof RemoteEvent) {
                        RemoteEvent event = (RemoteEvent) obj;
                        handleEvent(ROBOT_INSTANCE, event);
                    }
                }
            }
        } catch (Exception exception) {
            ConnectClient.msg("Ocorreu um erro ao processar a mensagem de controle remoto (" + exception.getMessage() + ")");
            ConnectClient.exception(exception);
        }
    }

    public static void handleEvent(Robot robot, RemoteEvent event) {
        if (event.getType() == RemoteEvent.Type.MOUSE_MOVE) {
            robot.mouseMove(ClientImageComponents.CURRENT_SCREEN_X + event.getX(), ClientImageComponents.CURRENT_SCREEN_Y + event.getY());
        } else if (event.getType() == RemoteEvent.Type.MOUSE_PRESS) {
            robot.mousePress(getMouseMask(event.getButton()));
        } else if (event.getType() == RemoteEvent.Type.MOUSE_RELEASE) {
            robot.mouseRelease(getMouseMask(event.getButton()));
        } else if (event.getType() == RemoteEvent.Type.KEY_PRESS) {
            robot.keyPress(event.getKeyCode());
        } else if (event.getType() == RemoteEvent.Type.KEY_RELEASE) {
            robot.keyRelease(event.getKeyCode());
        } else if (event.getType() == RemoteEvent.Type.MOUSE_WHEEL) {
            robot.mouseWheel(event.getWheelAmount());
        }
    }

    public static int getMouseMask(int button) {
        if (button == 2) {
            return InputEvent.BUTTON2_DOWN_MASK;
        } else if (button == 3) {
            return InputEvent.BUTTON3_DOWN_MASK;
        } else {
            return InputEvent.BUTTON1_DOWN_MASK;
        }
    }

    public static String getActiveWindowTitle() {
        try {
            char[] buffer = new char[1024];
            WinDef.HWND hwnd = User32.INSTANCE.GetForegroundWindow();
            User32.INSTANCE.GetWindowText(hwnd, buffer, buffer.length);
            return Native.toString(buffer).trim();
        } catch (Throwable throwable) {
            return "";
        }
    }

}
