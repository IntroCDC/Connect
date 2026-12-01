package br.com.introcdc.connect.client.commands.prank;

import br.com.introcdc.connect.client.command.ClientCommand;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ClientCommandScreenPrank extends ClientCommand {

    private static final List<JFrame> activeFrames = new ArrayList<>();
    private static final List<Timer> activeTimers = new ArrayList<>();

    public ClientCommandScreenPrank() {
        super("screenprank", "prank");
    }

    @Override
    public void execute(String command, String input) throws Exception {
        if (input.isEmpty() || input.equalsIgnoreCase("help")) {
            msg("> Pranks de Tela:");
            msg("  prank flip       - Inverte a tela de cabeça pra baixo");
            msg("  prank shake      - Tela tremendo");
            msg("  prank freeze     - Congela a tela (screenshot estático)");
            msg("  prank pixel      - Pixeliza a tela gradualmente");
            msg("  prank rainbow    - Overlay de arco-íris pulsante");
            msg("  prank cursor     - Cursores fantasma seguindo o mouse");
            msg("  prank rain       - Chuva de caracteres na tela");
            msg("  prank stop       - Para todos os pranks");
            return;
        }

        if (input.equalsIgnoreCase("stop")) {
            stopAll();
            msg("> Todos os pranks parados.");
            return;
        }

        SwingUtilities.invokeLater(() -> {
            try {
                if (input.equalsIgnoreCase("flip")) showFlip();
                else if (input.equalsIgnoreCase("shake")) showShake();
                else if (input.equalsIgnoreCase("freeze")) showFreeze();
                else if (input.equalsIgnoreCase("pixel")) showPixelate();
                else if (input.equalsIgnoreCase("rainbow")) showRainbow();
                else if (input.equalsIgnoreCase("cursor")) showCursorTrail();
                else if (input.equalsIgnoreCase("rain")) showRain();
            } catch (Exception ignored) {}
        });
        msg("> Prank '" + input + "' ativado!");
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
        frame.setBounds(gd.getDefaultConfiguration().getBounds());
        if (transparent) frame.setBackground(new Color(0, 0, 0, 0));
        activeFrames.add(frame);
        return frame;
    }

    // ===== FLIP =====
    private void showFlip() throws Exception {
        JFrame frame = createOverlay(false);
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        BufferedImage screenshot = new Robot().createScreenCapture(new Rectangle(screen));

        BufferedImage flipped = new BufferedImage(screenshot.getWidth(), screenshot.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g2f = flipped.createGraphics();
        g2f.drawImage(screenshot, 0, screenshot.getHeight(), screenshot.getWidth(), 0,
                0, 0, screenshot.getWidth(), screenshot.getHeight(), null);
        g2f.dispose();

        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(flipped, 0, 0, null);
            }
        };
        frame.setContentPane(panel);
        frame.setVisible(true);

        Timer autoClose = new Timer(15000, e -> { frame.dispose(); activeFrames.remove(frame); });
        autoClose.setRepeats(false);
        autoClose.start();
        activeTimers.add(autoClose);
    }

    // ===== SHAKE =====
    private void showShake() throws Exception {
        JFrame frame = createOverlay(false);
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        BufferedImage screenshot = new Robot().createScreenCapture(new Rectangle(screen));
        Random rnd = new Random();

        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                int ox = rnd.nextInt(20) - 10;
                int oy = rnd.nextInt(20) - 10;
                g.drawImage(screenshot, ox, oy, null);
            }
        };
        panel.setBackground(Color.BLACK);
        frame.setContentPane(panel);
        frame.setVisible(true);

        Timer timer = new Timer(30, e -> panel.repaint());
        timer.start();
        activeTimers.add(timer);

        Timer autoClose = new Timer(10000, e -> { timer.stop(); frame.dispose(); activeFrames.remove(frame); });
        autoClose.setRepeats(false);
        autoClose.start();
        activeTimers.add(autoClose);
    }

    // ===== FREEZE =====
    private void showFreeze() throws Exception {
        JFrame frame = createOverlay(false);
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        BufferedImage screenshot = new Robot().createScreenCapture(new Rectangle(screen));

        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(screenshot, 0, 0, null);
            }
        };
        frame.setContentPane(panel);
        frame.setVisible(true);

        frame.setCursor(frame.getToolkit().createCustomCursor(
                new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB), new Point(0, 0), "blank"));

        Timer autoClose = new Timer(15000, e -> { frame.dispose(); activeFrames.remove(frame); });
        autoClose.setRepeats(false);
        autoClose.start();
        activeTimers.add(autoClose);
    }

    // ===== PIXELATE =====
    private void showPixelate() throws Exception {
        JFrame frame = createOverlay(false);
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        BufferedImage screenshot = new Robot().createScreenCapture(new Rectangle(screen));
        final int[] pixelSize = {1};

        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                int ps = pixelSize[0];
                for (int y = 0; y < screenshot.getHeight(); y += ps) {
                    for (int x = 0; x < screenshot.getWidth(); x += ps) {
                        int rgb = screenshot.getRGB(
                                Math.min(x + ps / 2, screenshot.getWidth() - 1),
                                Math.min(y + ps / 2, screenshot.getHeight() - 1));
                        g2.setColor(new Color(rgb));
                        g2.fillRect(x, y, ps, ps);
                    }
                }
            }
        };
        frame.setContentPane(panel);
        frame.setVisible(true);

        Timer timer = new Timer(200, e -> {
            pixelSize[0] = Math.min(pixelSize[0] + 2, 60);
            panel.repaint();
        });
        timer.start();
        activeTimers.add(timer);

        Timer autoClose = new Timer(12000, e -> { timer.stop(); frame.dispose(); activeFrames.remove(frame); });
        autoClose.setRepeats(false);
        autoClose.start();
        activeTimers.add(autoClose);
    }

    // ===== RAINBOW =====
    private void showRainbow() {
        JFrame frame = createOverlay(true);
        final float[] hue = {0};

        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                Color c = Color.getHSBColor(hue[0], 0.7f, 1f);
                g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 60));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        panel.setOpaque(false);
        frame.setContentPane(panel);
        frame.setVisible(true);

        Timer timer = new Timer(30, e -> { hue[0] += 0.005f; if (hue[0] > 1) hue[0] = 0; panel.repaint(); });
        timer.start();
        activeTimers.add(timer);

        Timer autoClose = new Timer(15000, e -> { timer.stop(); frame.dispose(); activeFrames.remove(frame); });
        autoClose.setRepeats(false);
        autoClose.start();
        activeTimers.add(autoClose);
    }

    // ===== CURSOR TRAIL =====
    private void showCursorTrail() {
        JFrame frame = createOverlay(true);
        final List<Point> trail = new ArrayList<>();

        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                for (int i = 0; i < trail.size(); i++) {
                    Point p = trail.get(i);
                    float alpha = (float) i / trail.size();
                    int size = 8 + (int) (alpha * 20);
                    Color c = Color.getHSBColor(alpha, 1f, 1f);
                    g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), (int) (alpha * 180)));
                    g2.fillOval(p.x - size / 2, p.y - size / 2, size, size);
                }
            }
        };
        panel.setOpaque(false);
        frame.setContentPane(panel);
        frame.setVisible(true);

        Timer timer = new Timer(16, e -> {
            Point mouse = MouseInfo.getPointerInfo().getLocation();
            trail.add(mouse);
            if (trail.size() > 60) trail.remove(0);
            panel.repaint();
        });
        timer.start();
        activeTimers.add(timer);

        Timer autoClose = new Timer(15000, e -> { timer.stop(); frame.dispose(); activeFrames.remove(frame); });
        autoClose.setRepeats(false);
        autoClose.start();
        activeTimers.add(autoClose);
    }

    // ===== CHARACTER RAIN =====
    private void showRain() {
        JFrame frame = createOverlay(true);
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        Random rnd = new Random();

        final int count = 200;
        final float[][] drops = new float[count][4];
        String[] emojis = {"01", "10", "ERROR", "HACK", ">>", "##", "**", "!!", "??", "$$"};

        for (int i = 0; i < count; i++) {
            drops[i] = new float[]{
                    rnd.nextInt(screen.width),
                    -rnd.nextInt(screen.height),
                    2 + rnd.nextFloat() * 6,
                    rnd.nextInt(emojis.length)
            };
        }

        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setFont(new Font("Consolas", Font.BOLD, 16));

                for (float[] d : drops) {
                    int a = (int) Math.min(200, d[2] * 30);
                    g2.setColor(new Color(0, 255, 100, a));
                    g2.drawString(emojis[(int) d[3]], (int) d[0], (int) d[1]);
                }
            }
        };
        panel.setOpaque(false);
        frame.setContentPane(panel);
        frame.setVisible(true);

        Timer timer = new Timer(25, e -> {
            for (float[] d : drops) {
                d[1] += d[2];
                if (d[1] > screen.height) {
                    d[1] = -20;
                    d[0] = rnd.nextInt(screen.width);
                    d[3] = rnd.nextInt(emojis.length);
                }
            }
            panel.repaint();
        });
        timer.start();
        activeTimers.add(timer);

        Timer autoClose = new Timer(12000, e -> { timer.stop(); frame.dispose(); activeFrames.remove(frame); });
        autoClose.setRepeats(false);
        autoClose.start();
        activeTimers.add(autoClose);
    }
}
