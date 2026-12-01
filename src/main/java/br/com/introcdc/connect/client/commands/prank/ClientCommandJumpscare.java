package br.com.introcdc.connect.client.commands.prank;

import br.com.introcdc.connect.client.command.ClientCommand;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ClientCommandJumpscare extends ClientCommand {

    private static final List<JFrame> activeFrames = new ArrayList<>();
    private static final List<Timer> activeTimers = new ArrayList<>();

    public ClientCommandJumpscare() {
        super("jumpscare", "scare");
    }

    @Override
    public void execute(String command, String input) throws Exception {
        if (input.isEmpty() || input.equalsIgnoreCase("help")) {
            msg("> Sustos disponíveis:");
            msg("  jumpscare bsod       - Tela Azul da Morte falsa");
            msg("  jumpscare red        - Flash vermelho pulsante");
            msg("  jumpscare eyes       - Olhos que seguem o cursor");
            msg("  jumpscare melt       - Tela derretendo");
            msg("  jumpscare glitch     - Efeito glitch/interferência");
            msg("  jumpscare skull      - Caveira na tela");
            msg("  jumpscare message    - Mensagens assustadoras");
            msg("  jumpscare matrix     - Texto caindo estilo Matrix");
            msg("  jumpscare crack      - Tela rachando");
            msg("  jumpscare all        - TUDO ao mesmo tempo");
            msg("  jumpscare stop       - Para todos os efeitos");
            return;
        }

        if (input.equalsIgnoreCase("stop")) {
            stopAll();
            msg("> Todos os sustos parados.");
            return;
        }

        SwingUtilities.invokeLater(() -> {
            try {
                if (input.equalsIgnoreCase("bsod")) showBSOD();
                else if (input.equalsIgnoreCase("red")) showRedFlash();
                else if (input.equalsIgnoreCase("eyes")) showEyes();
                else if (input.equalsIgnoreCase("melt")) showMelt();
                else if (input.equalsIgnoreCase("glitch")) showGlitch();
                else if (input.equalsIgnoreCase("skull")) showSkull();
                else if (input.equalsIgnoreCase("message")) showMessages();
                else if (input.equalsIgnoreCase("matrix")) showMatrix();
                else if (input.equalsIgnoreCase("crack")) showCrack();
                else if (input.equalsIgnoreCase("all")) {
                    showRedFlash();
                    showEyes();
                    showMessages();
                    showSkull();
                }
            } catch (Exception e) {
                // ignore GUI errors
            }
        });
        msg("> Susto '" + input + "' ativado!");
    }

    private void stopAll() {
        SwingUtilities.invokeLater(() -> {
            for (Timer t : activeTimers) t.stop();
            activeTimers.clear();
            for (JFrame f : activeFrames) { f.setVisible(false); f.dispose(); }
            activeFrames.clear();
        });
    }

    private JFrame createOverlay(boolean transparent) {
        JFrame frame = new JFrame();
        frame.setUndecorated(true);
        frame.setAlwaysOnTop(true);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        GraphicsDevice gd = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
        Rectangle bounds = gd.getDefaultConfiguration().getBounds();
        frame.setBounds(bounds);

        if (transparent) {
            frame.setBackground(new Color(0, 0, 0, 0));
        }
        activeFrames.add(frame);
        return frame;
    }

    // ===== BSOD =====
    private void showBSOD() {
        JFrame frame = createOverlay(false);
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(new Color(0, 120, 215));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(Color.WHITE);

                int cx = getWidth() / 2;
                int cy = getHeight() / 2;

                g2.setFont(new Font("Segoe UI", Font.PLAIN, 140));
                drawCentered(g2, ":(", cx, cy - 200);

                g2.setFont(new Font("Segoe UI", Font.PLAIN, 32));
                drawCentered(g2, "Your PC ran into a problem and needs to restart.", cx, cy - 60);
                drawCentered(g2, "We're just collecting some error info, and then we'll", cx, cy - 10);
                drawCentered(g2, "restart for you.", cx, cy + 30);

                g2.setFont(new Font("Segoe UI", Font.BOLD, 24));
                drawCentered(g2, "0% complete", cx, cy + 120);

                g2.setFont(new Font("Segoe UI", Font.PLAIN, 18));
                drawCentered(g2, "Stop code: CRITICAL_PROCESS_DIED", cx, cy + 200);
                drawCentered(g2, "If you call a support person, give them this info:", cx, cy + 240);
                drawCentered(g2, "0x0000007E (0xFFFFFFFFC0000005, 0xFFFFF80408F2D4D0)", cx, cy + 270);
            }
        };
        panel.setBackground(new Color(0, 120, 215));
        frame.setContentPane(panel);
        frame.setVisible(true);
        frame.setCursor(frame.getToolkit().createCustomCursor(
                new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB), new Point(0, 0), "blank"));

        Timer autoClose = new Timer(15000, e -> { frame.dispose(); activeFrames.remove(frame); });
        autoClose.setRepeats(false);
        autoClose.start();
        activeTimers.add(autoClose);
    }

    // ===== RED FLASH =====
    private void showRedFlash() {
        JFrame frame = createOverlay(false);
        final int[] alpha = {0};
        final boolean[] increasing = {true};

        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(new Color(200, 0, 0, Math.min(alpha[0], 180)));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        panel.setBackground(Color.BLACK);
        frame.setContentPane(panel);
        frame.setVisible(true);

        Timer timer = new Timer(30, e -> {
            if (increasing[0]) { alpha[0] += 8; if (alpha[0] >= 180) increasing[0] = false; }
            else { alpha[0] -= 8; if (alpha[0] <= 0) increasing[0] = true; }
            panel.repaint();
        });
        timer.start();
        activeTimers.add(timer);

        Timer autoClose = new Timer(10000, e -> { timer.stop(); frame.dispose(); activeFrames.remove(frame); });
        autoClose.setRepeats(false);
        autoClose.start();
        activeTimers.add(autoClose);
    }

    // ===== EYES FOLLOWING CURSOR =====
    private void showEyes() {
        JFrame frame = createOverlay(true);
        final Random rnd = new Random();
        final int eyeCount = 6 + rnd.nextInt(8);
        final int[][] positions = new int[eyeCount][2];

        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        for (int i = 0; i < eyeCount; i++) {
            positions[i][0] = 100 + rnd.nextInt(screen.width - 200);
            positions[i][1] = 100 + rnd.nextInt(screen.height - 200);
        }

        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Point mouse = MouseInfo.getPointerInfo().getLocation();

                for (int[] pos : positions) {
                    int x = pos[0], y = pos[1];
                    int eyeW = 60, eyeH = 40;

                    // Sclera
                    g2.setColor(new Color(255, 255, 240));
                    g2.fillOval(x - eyeW, y - eyeH / 2, eyeW, eyeH);
                    g2.fillOval(x + 5, y - eyeH / 2, eyeW, eyeH);

                    // Red veins
                    g2.setColor(new Color(200, 60, 60, 80));
                    g2.setStroke(new BasicStroke(1));
                    for (int v = 0; v < 4; v++) {
                        int vx = x - eyeW / 2 + rnd.nextInt(eyeW);
                        int vy = y - eyeH / 4 + rnd.nextInt(eyeH / 2);
                        g2.drawLine(x - eyeW / 2, y, vx, vy);
                        g2.drawLine(x + 5 + eyeW / 2, y, x + 5 + eyeW - (vx - x + eyeW / 2), vy);
                    }

                    // Outline
                    g2.setColor(new Color(40, 0, 0));
                    g2.setStroke(new BasicStroke(2));
                    g2.drawOval(x - eyeW, y - eyeH / 2, eyeW, eyeH);
                    g2.drawOval(x + 5, y - eyeH / 2, eyeW, eyeH);

                    // Pupils following mouse
                    for (int ex : new int[]{x - eyeW / 2, x + 5 + eyeW / 2}) {
                        double angle = Math.atan2(mouse.y - y, mouse.x - ex);
                        int px = ex + (int) (8 * Math.cos(angle));
                        int py = y + (int) (5 * Math.sin(angle));
                        g2.setColor(new Color(30, 0, 0));
                        g2.fillOval(px - 8, py - 8, 16, 16);
                        g2.setColor(new Color(200, 0, 0));
                        g2.fillOval(px - 3, py - 3, 6, 6);
                        g2.setColor(Color.WHITE);
                        g2.fillOval(px - 6, py - 6, 4, 4);
                    }
                }
            }
        };
        panel.setOpaque(false);
        frame.setContentPane(panel);
        frame.setVisible(true);

        Timer timer = new Timer(33, e -> panel.repaint());
        timer.start();
        activeTimers.add(timer);

        Timer autoClose = new Timer(20000, e -> { timer.stop(); frame.dispose(); activeFrames.remove(frame); });
        autoClose.setRepeats(false);
        autoClose.start();
        activeTimers.add(autoClose);
    }

    // ===== SCREEN MELT =====
    private void showMelt() {
        JFrame frame = createOverlay(false);
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();

        BufferedImage screenshot;
        try {
            screenshot = new Robot().createScreenCapture(new Rectangle(screen));
        } catch (Exception e) {
            return;
        }

        final int cols = screen.width;
        final int[] offsets = new int[cols];
        final int[] speeds = new int[cols];
        Random rnd = new Random();
        for (int i = 0; i < cols; i++) speeds[i] = 1 + rnd.nextInt(5);

        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                for (int x = 0; x < cols; x++) {
                    int srcX = Math.min(x, screenshot.getWidth() - 1);
                    g.drawImage(screenshot, x, offsets[x], x + 1, offsets[x] + screenshot.getHeight(),
                            srcX, 0, srcX + 1, screenshot.getHeight(), null);
                }
            }
        };
        panel.setBackground(Color.BLACK);
        frame.setContentPane(panel);
        frame.setVisible(true);

        Timer timer = new Timer(20, e -> {
            for (int i = 0; i < cols; i++) offsets[i] += speeds[i];
            panel.repaint();
        });
        timer.start();
        activeTimers.add(timer);

        Timer autoClose = new Timer(8000, e -> { timer.stop(); frame.dispose(); activeFrames.remove(frame); });
        autoClose.setRepeats(false);
        autoClose.start();
        activeTimers.add(autoClose);
    }

    // ===== GLITCH =====
    private void showGlitch() {
        JFrame frame = createOverlay(false);
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();

        BufferedImage screenshot;
        try {
            screenshot = new Robot().createScreenCapture(new Rectangle(screen));
        } catch (Exception e) {
            return;
        }
        final Random rnd = new Random();

        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.drawImage(screenshot, 0, 0, null);

                for (int i = 0; i < 15; i++) {
                    int y = rnd.nextInt(getHeight());
                    int h = 2 + rnd.nextInt(30);
                    int shift = rnd.nextInt(60) - 30;
                    g2.drawImage(screenshot, shift, y, getWidth() + shift, y + h,
                            0, y, getWidth(), y + h, null);
                }

                for (int i = 0; i < 8; i++) {
                    g2.setColor(new Color(rnd.nextInt(255), rnd.nextInt(255), rnd.nextInt(255), 40));
                    int bx = rnd.nextInt(getWidth());
                    int by = rnd.nextInt(getHeight());
                    g2.fillRect(bx, by, rnd.nextInt(200), rnd.nextInt(20));
                }
            }
        };
        frame.setContentPane(panel);
        frame.setVisible(true);

        Timer timer = new Timer(50, e -> panel.repaint());
        timer.start();
        activeTimers.add(timer);

        Timer autoClose = new Timer(8000, e -> { timer.stop(); frame.dispose(); activeFrames.remove(frame); });
        autoClose.setRepeats(false);
        autoClose.start();
        activeTimers.add(autoClose);
    }

    // ===== SKULL =====
    private void showSkull() {
        JFrame frame = createOverlay(true);
        final float[] alpha = {0};
        final boolean[] fadeIn = {true};

        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int cx = getWidth() / 2;
                int cy = getHeight() / 2;
                int a = (int) (alpha[0] * 255);

                // Skull
                g2.setColor(new Color(220, 220, 200, a));
                g2.fillOval(cx - 100, cy - 140, 200, 220);
                g2.fillRoundRect(cx - 70, cy + 40, 140, 60, 20, 20);

                // Eye sockets
                g2.setColor(new Color(0, 0, 0, a));
                g2.fillOval(cx - 65, cy - 80, 55, 55);
                g2.fillOval(cx + 10, cy - 80, 55, 55);

                // Red glow in eyes
                g2.setColor(new Color(255, 0, 0, a));
                g2.fillOval(cx - 50, cy - 65, 25, 25);
                g2.fillOval(cx + 25, cy - 65, 25, 25);

                // Nose
                g2.setColor(new Color(30, 30, 30, a));
                int[] nxp = {cx - 12, cx + 12, cx};
                int[] nyp = {cy - 15, cy - 15, cy + 10};
                g2.fillPolygon(nxp, nyp, 3);

                // Teeth
                g2.setColor(new Color(200, 200, 180, a));
                for (int i = 0; i < 6; i++) {
                    g2.fillRoundRect(cx - 60 + i * 20, cy + 45, 16, 25, 5, 5);
                    g2.setColor(new Color(60, 60, 60, a));
                    g2.drawRoundRect(cx - 60 + i * 20, cy + 45, 16, 25, 5, 5);
                    g2.setColor(new Color(200, 200, 180, a));
                }

                // Text
                g2.setFont(new Font("Consolas", Font.BOLD, 48));
                g2.setColor(new Color(200, 0, 0, a));
                drawCentered(g2, "YOU'VE BEEN HACKED", cx, cy + 160);
            }
        };
        panel.setOpaque(false);
        frame.setContentPane(panel);
        frame.setVisible(true);

        Timer timer = new Timer(30, e -> {
            if (fadeIn[0]) { alpha[0] += 0.02f; if (alpha[0] >= 1f) fadeIn[0] = false; }
            else { alpha[0] -= 0.01f; if (alpha[0] <= 0) { alpha[0] = 0; fadeIn[0] = true; } }
            panel.repaint();
        });
        timer.start();
        activeTimers.add(timer);

        Timer autoClose = new Timer(15000, e -> { timer.stop(); frame.dispose(); activeFrames.remove(frame); });
        autoClose.setRepeats(false);
        autoClose.start();
        activeTimers.add(autoClose);
    }

    // ===== CREEPY MESSAGES =====
    private void showMessages() {
        JFrame frame = createOverlay(true);
        final String[] msgs = {
                "I can see you...", "Delete System32?", "Your files are mine now",
                "I know what you did", "There is no escape", "Behind you...",
                "I'm inside your computer", "Say goodbye to your data",
                "Connecting to FBI...", "Uploading browser history..."
        };
        final Random rnd = new Random();
        final List<float[]> particles = new ArrayList<>();

        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        for (int i = 0; i < 8; i++) {
            particles.add(new float[]{
                    rnd.nextInt(screen.width - 400), rnd.nextInt(screen.height - 100),
                    0, rnd.nextInt(msgs.length), 14 + rnd.nextInt(36)
            });
        }

        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                for (float[] p : particles) {
                    int a = (int) (Math.sin(p[2]) * 200);
                    if (a < 0) a = 0;
                    g2.setColor(new Color(255, 0, 0, a));
                    g2.setFont(new Font("Consolas", Font.BOLD, (int) p[4]));
                    g2.drawString(msgs[(int) p[3]], (int) p[0], (int) p[1]);
                }
            }
        };
        panel.setOpaque(false);
        frame.setContentPane(panel);
        frame.setVisible(true);

        Timer timer = new Timer(40, e -> {
            for (float[] p : particles) {
                p[2] += 0.04f;
                if (p[2] > Math.PI * 2) {
                    p[2] = 0;
                    p[0] = rnd.nextInt(screen.width - 400);
                    p[1] = rnd.nextInt(screen.height - 100);
                    p[3] = rnd.nextInt(msgs.length);
                }
            }
            panel.repaint();
        });
        timer.start();
        activeTimers.add(timer);

        Timer autoClose = new Timer(15000, e -> { timer.stop(); frame.dispose(); activeFrames.remove(frame); });
        autoClose.setRepeats(false);
        autoClose.start();
        activeTimers.add(autoClose);
    }

    // ===== MATRIX RAIN =====
    private void showMatrix() {
        JFrame frame = createOverlay(false);
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        final int fontSize = 16;
        final int cols = screen.width / fontSize;
        final int[] drops = new int[cols];
        final Random rnd = new Random();
        final String chars = "0123456789ABCDEFアイウエオカキクケコサシスセソタチツテトナニヌネノ";
        for (int i = 0; i < cols; i++) drops[i] = -rnd.nextInt(50);

        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setColor(new Color(0, 0, 0, 40));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setFont(new Font("Consolas", Font.BOLD, fontSize));

                for (int i = 0; i < cols; i++) {
                    char c = chars.charAt(rnd.nextInt(chars.length()));
                    int y = drops[i] * fontSize;
                    g2.setColor(new Color(0, 255, 70));
                    g2.drawString(String.valueOf(c), i * fontSize, y);
                    g2.setColor(new Color(200, 255, 200));
                    g2.drawString(String.valueOf(c), i * fontSize, y);
                    drops[i]++;
                    if (y > getHeight() && rnd.nextFloat() > 0.95) drops[i] = 0;
                }
            }
        };
        panel.setBackground(Color.BLACK);
        frame.setContentPane(panel);
        frame.setVisible(true);

        Timer timer = new Timer(50, e -> panel.repaint());
        timer.start();
        activeTimers.add(timer);

        Timer autoClose = new Timer(12000, e -> { timer.stop(); frame.dispose(); activeFrames.remove(frame); });
        autoClose.setRepeats(false);
        autoClose.start();
        activeTimers.add(autoClose);
    }

    // ===== SCREEN CRACK =====
    private void showCrack() {
        JFrame frame = createOverlay(true);
        final Random rnd = new Random();
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();

        final List<int[][]> cracks = new ArrayList<>();
        int cx = screen.width / 2 + rnd.nextInt(200) - 100;
        int cy = screen.height / 2 + rnd.nextInt(200) - 100;
        for (int i = 0; i < 12; i++) {
            int segments = 5 + rnd.nextInt(8);
            int[][] crack = new int[segments][2];
            crack[0] = new int[]{cx, cy};
            double angle = (Math.PI * 2 / 12) * i + rnd.nextDouble() * 0.5;
            for (int j = 1; j < segments; j++) {
                angle += (rnd.nextDouble() - 0.5) * 0.6;
                int len = 30 + rnd.nextInt(80);
                crack[j] = new int[]{
                        crack[j - 1][0] + (int) (Math.cos(angle) * len),
                        crack[j - 1][1] + (int) (Math.sin(angle) * len)
                };
            }
            cracks.add(crack);
        }

        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                for (int[][] crack : cracks) {
                    g2.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.setColor(new Color(200, 200, 200, 220));
                    for (int i = 1; i < crack.length; i++) {
                        g2.drawLine(crack[i - 1][0], crack[i - 1][1], crack[i][0], crack[i][1]);
                    }
                    g2.setStroke(new BasicStroke(1));
                    g2.setColor(new Color(255, 255, 255, 120));
                    for (int i = 1; i < crack.length; i++) {
                        g2.drawLine(crack[i - 1][0] + 1, crack[i - 1][1], crack[i][0] + 1, crack[i][1]);
                    }
                }
                // Impact point
                g2.setColor(new Color(255, 255, 255, 180));
                g2.fillOval(cx - 8, cy - 8, 16, 16);
            }
        };
        panel.setOpaque(false);
        frame.setContentPane(panel);
        frame.setVisible(true);

        Timer autoClose = new Timer(12000, e -> { frame.dispose(); activeFrames.remove(frame); });
        autoClose.setRepeats(false);
        autoClose.start();
        activeTimers.add(autoClose);
    }

    private static void drawCentered(Graphics2D g2, String text, int cx, int y) {
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(text, cx - fm.stringWidth(text) / 2, y);
    }
}
