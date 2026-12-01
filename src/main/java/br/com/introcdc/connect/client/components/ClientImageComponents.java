package br.com.introcdc.connect.client.components;
/*
 * Written by IntroCDC, Bruno Coêlho at 15/01/2025 - 17:09
 */

import br.com.introcdc.connect.Connect;
import br.com.introcdc.connect.client.ConnectClient;
import com.github.sarxos.webcam.Webcam;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.DataOutputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.util.ArrayList;
import java.util.concurrent.ScheduledFuture;

public class ClientImageComponents {
    // Screen & Webcam Variables
    public static boolean WEBCAM_LIVE = false;
    public static boolean SCREEN_LIVE = false;
    public static boolean AUDIO_USER_LIVE = false;
    public static boolean AUDIO_SERVER_LIVE = false;
    public static int HISTORY_LIMIT = 9;
    public static long HISTORY_EACH = 5 * 60_000;
    public static java.util.List<BufferedImage> SCREEN_HISTORY = new ArrayList<>();
    public static java.util.List<BufferedImage> WEBCAM_HISTORY = new ArrayList<>();
    public static ScheduledFuture<?> WEBCAM;
    public static ScheduledFuture<?> SCREEN;
    public static boolean LIVE_STOPPER = true;
    public static boolean SENDING = false;

    /**
     * Start Local History
     */
    public static void startHistory() {
        try {
            ClientControlComponents.ROBOT_INSTANCE = new Robot();
        } catch (Throwable throwable) {
            ClientControlComponents.ROBOT = false;
        }

        for (; ; ) {
            try {
                execHistoryUpdate();
            } catch (Throwable throwable) {
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException ignored) {
                }
            }
        }
    }

    public static void execHistoryUpdate() {
        while (SENDING) {
            try {
                Thread.sleep(1000);
            } catch (Exception ignored) {
            }
            return;
        }
        SENDING = true;
        BufferedImage screen = getImage(0, false);
        if (screen != null) {
            SCREEN_HISTORY.add(screen);
            if (SCREEN_HISTORY.size() > HISTORY_LIMIT) {
                SCREEN_HISTORY.remove(0).flush();
            }
            ConnectClient.msg("icon-screen");
            ConnectClient.EXECUTOR.schedule(ConnectClient.runnable(() -> sendImage(9, screen)), Connect.DELAY, Connect.DELAY_TYPE);
        }
        new Thread(ConnectClient.runnable(new Runnable() {
            @Override
            public void run() {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException ignored) {
                }
                BufferedImage webcam = getWebcam(0, WEBCAM_LIVE, false);
                if (webcam != null) {
                    WEBCAM_HISTORY.add(webcam);
                    if (WEBCAM_HISTORY.size() > HISTORY_LIMIT) {
                        WEBCAM_HISTORY.remove(0).flush();
                    }
                    ConnectClient.msg("icon-webcam");
                    ConnectClient.EXECUTOR.schedule(ConnectClient.runnable(() -> sendImage(10, webcam)), Connect.DELAY, Connect.DELAY_TYPE);
                }
            }
        })).start();
        SENDING = false;
        try {
            Thread.sleep(HISTORY_EACH);
        } catch (InterruptedException ignored) {
        }
    }

    /**
     * Create history image to server
     */
    public static BufferedImage createHistoryImage(java.util.List<BufferedImage> images) {
        int gridSize = 3;
        int imageWidth = 0;
        int imageHeight = 0;

        for (BufferedImage img : images) {
            if (img != null) {
                imageWidth = img.getWidth();
                imageHeight = img.getHeight();
                break;
            }
        }

        if (imageWidth == 0 || imageHeight == 0) {
            imageWidth = 100;
            imageHeight = 100;
        }

        while (images.size() < 9) {
            BufferedImage blackImage = new BufferedImage(imageWidth, imageHeight, BufferedImage.TYPE_INT_RGB);
            Graphics2D gBlack = blackImage.createGraphics();
            gBlack.setColor(Color.BLACK);
            gBlack.fillRect(0, 0, imageWidth, imageHeight);
            gBlack.dispose();
            images.add(blackImage);
        }

        BufferedImage combinedImage = new BufferedImage(
                gridSize * imageWidth,
                gridSize * imageHeight,
                BufferedImage.TYPE_INT_RGB
        );

        Graphics2D g = combinedImage.createGraphics();

        for (int row = 0; row < gridSize; row++) {
            for (int col = 0; col < gridSize; col++) {
                int index = row * gridSize + col;
                BufferedImage imgToDraw = images.get(index);
                g.drawImage(imgToDraw, col * imageWidth, row * imageHeight, null);
            }
        }

        g.dispose();
        return combinedImage;
    }

    public static boolean QUALITY = false;

    public static void sendImage(int port, BufferedImage image) {
        try {
            try (Socket imageSocket = new Socket(Connect.IP, Connect.PORT);
                 OutputStream os = imageSocket.getOutputStream()) {
                String type = "";
                if (port == 9) type = "ICON_SCREEN";
                else if (port == 10) type = "ICON_WEBCAM";
                else if (port == 1) type = "SCREEN";
                else if (port == 2) type = "WEBCAM";
                else if (port == 5) type = "VIEW";

                new DataOutputStream(os).writeUTF("SECONDARY:" + ConnectClient.KEY + ":" + type);
                try {
                    boolean usePng = type.equals("VIEW") || QUALITY;
                    javax.imageio.ImageIO.write(image, usePng ? "png" : "jpg", os);
                } catch (javax.imageio.IIOException iioe) {
                    if (iioe.getMessage() == null || !iioe.getMessage().contains("writing PNG")) {
                        throw iioe;
                    }
                }
            } catch (Exception exception) {
                String errMsg = exception.getMessage() != null ? exception.getMessage() : "";
                if (!errMsg.contains("Connection reset") && !errMsg.contains("Software caused connection abort") && !errMsg.contains("socket write error")) {
                    ConnectClient.msg("Ocorreu um erro ao enviar a imagem única para o servidor " + Connect.IP + ":" + (Connect.PORT + port) + "! (" + exception.getMessage() + ")");
                }
                ConnectClient.exception(exception);
            }
            // GC removed - JVM handles memory management
        } catch (Exception exception) {
            String errMsg = exception.getMessage() != null ? exception.getMessage() : "";
            if (!errMsg.contains("Connection reset") && !errMsg.contains("Software caused connection abort") && !errMsg.contains("socket write error")) {
                ConnectClient.msg("Ocorreu um erro ao enviar a imagem para o servidor! (" + exception.getMessage() + ")");
            }
            ConnectClient.exception(exception);
        }
    }

    public static int CURRENT_SCREEN_X = 0;
    public static int CURRENT_SCREEN_Y = 0;

    public static BufferedImage getImage(int monitor, boolean debug) {
        try {
            if (ClientControlComponents.ROBOT_INSTANCE == null) {
                return null;
            }
            GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
            GraphicsDevice[] screens = ge.getScreenDevices();

            if (screens.length < (monitor + 1)) {
                return null;
            }
            GraphicsDevice secondScreen = screens[monitor];

            Rectangle screenBounds = secondScreen.getDefaultConfiguration().getBounds();
            CURRENT_SCREEN_X = screenBounds.x;
            CURRENT_SCREEN_Y = screenBounds.y;
            BufferedImage screenshot = ClientControlComponents.ROBOT_INSTANCE.createScreenCapture(new Rectangle(screenBounds.x, screenBounds.y, screenBounds.width, screenBounds.height));

            Point mouseLocation = MouseInfo.getPointerInfo().getLocation();

            Graphics2D graphics = screenshot.createGraphics();
            graphics.setColor(Color.RED);
            int cursorSize = 10;
            int drawX = (int) mouseLocation.getX() - screenBounds.x;
            int drawY = (int) mouseLocation.getY() - screenBounds.y;
            graphics.drawLine(
                    drawX - cursorSize,
                    drawY,
                    drawX + cursorSize,
                    drawY
            );
            graphics.drawLine(
                    drawX,
                    drawY - cursorSize,
                    drawX,
                    drawY + cursorSize
            );
            graphics.dispose();
            return screenshot;
        } catch (Throwable throwable) {
            if (debug) {
                ConnectClient.msg("Ocorreu um erro ao pegar a imagem da tela do cliente! (" + throwable.getMessage() + ")");
            }
            if (throwable instanceof Exception) {
                ConnectClient.exception((Exception) throwable);
            }
        }
        return null;
    }

    public static Webcam getWebcam(int webcam) {
        try {
            java.util.List<Webcam> webcamList = Webcam.getWebcams();
            if (webcamList.size() < (webcam + 1)) {
                return null;
            }
            return webcamList.get(webcam);
        } catch (Throwable throwable) {
            String errMsg = throwable.getMessage() != null ? throwable.getMessage() : "";
            if (!errMsg.contains("Cannot execute task")) {
                ConnectClient.msg("Ocorreu um erro ao pegar a webcam do cliente! (" + throwable.getMessage() + ")");
            }
            if (throwable instanceof Exception) {
                ConnectClient.exception((Exception) throwable);
            }
            return null;
        }
    }

    public static BufferedImage getWebcam(int webcam, boolean keepOpen, boolean debug) {
        try {
            Webcam selected = getWebcam(webcam);
            if (selected == null) {
                return null;
            }
            if (!selected.isOpen()) {
                selected.open();
            }
            ClientProcessComponents.LAST_ID = webcam;
            BufferedImage image = selected.getImage();
            if (!keepOpen) {
                selected.close();
            }
            return image;
        } catch (Throwable throwable) {
            String errMsg = throwable.getMessage() != null ? throwable.getMessage() : "";
            if (debug && !errMsg.contains("Cannot execute task")) {
                ConnectClient.msg("Ocorreu um erro ao abrir a webcam do cliente! (" + throwable.getMessage() + ")");
            }
            if (throwable instanceof Exception) {
                ConnectClient.exception((Exception) throwable);
            }
        }
        return null;
    }
}
