package br.com.introcdc.connect.client.commands.prank;

import br.com.introcdc.connect.client.ConnectClient;
import br.com.introcdc.connect.client.command.ClientCommand;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class ClientCommandDuckHunt extends ClientCommand {

    private static JFrame duckFrame;
    private static Timer duckTimer;
    private static boolean running = false;
    private static final Map<String, String> stolenFiles = new HashMap<>();
    private static File stashFolder;

    public ClientCommandDuckHunt() {
        super("duckhunt", "duck");
    }

    @Override
    public void execute(String command, String input) throws Exception {
        if (input.equalsIgnoreCase("stop")) {
            stopDuck();
            msg("> Pato parado!");
            return;
        }

        if (input.equalsIgnoreCase("restore")) {
            restoreFiles();
            msg("> Arquivos restaurados ao Desktop!");
            return;
        }

        if (input.equalsIgnoreCase("help") || input.isEmpty()) {
            msg("> Duck Hunt - Pato que rouba arquivos do Desktop");
            msg("  duckhunt start   - Inicia o pato");
            msg("  duckhunt stop    - Para o pato");
            msg("  duckhunt restore - Restaura arquivos roubados");
            if (!input.equalsIgnoreCase("start")) return;
        }

        if (running) {
            msg("> Pato já está ativo!");
            return;
        }

        stashFolder = new File(System.getProperty("java.io.tmpdir"), "duck_stash_" + System.currentTimeMillis());
        stashFolder.mkdirs();

        SwingUtilities.invokeLater(this::startDuck);
        msg("> Pato ativado! Ele vai roubar arquivos do Desktop.");
    }

    private void startDuck() {
        running = true;
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();

        duckFrame = new JFrame();
        duckFrame.setUndecorated(true);
        duckFrame.setAlwaysOnTop(true);
        duckFrame.setBackground(new Color(0, 0, 0, 0));
        duckFrame.setBounds(0, 0, screen.width, screen.height);
        duckFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        final int[] duckX = {-120};
        final int duckY = screen.height - 180;
        final int[] frame = {0};
        final int[] stolenCount = {0};
        final int duckSpeed = 3;
        final Random rnd = new Random();
        final List<String> messages = new ArrayList<>();

        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int x = duckX[0];
                int y = duckY + (int) (Math.sin(frame[0] * 0.15) * 5);

                drawDuck(g2, x, y, frame[0], stolenCount[0]);

                // Speech bubble
                if (!messages.isEmpty()) {
                    String msg = messages.get(messages.size() - 1);
                    g2.setColor(new Color(255, 255, 255, 220));
                    g2.fillRoundRect(x + 60, y - 60, msg.length() * 9 + 20, 30, 15, 15);
                    g2.setColor(Color.BLACK);
                    g2.setFont(new Font("Consolas", Font.BOLD, 13));
                    g2.drawString(msg, x + 70, y - 40);
                }
            }
        };
        panel.setOpaque(false);
        duckFrame.setContentPane(panel);
        duckFrame.setVisible(true);

        File desktop = new File(System.getProperty("user.home") + "\\Desktop");

        duckTimer = new Timer(25, e -> {
            if (!running) {
                ((Timer) e.getSource()).stop();
                if (duckFrame != null) { duckFrame.dispose(); duckFrame = null; }
                return;
            }

            duckX[0] += duckSpeed;
            frame[0]++;

            // Try to steal a file periodically
            if (frame[0] % 120 == 0 && desktop.exists()) {
                File[] files = desktop.listFiles();
                if (files != null) {
                    List<File> stealable = new ArrayList<>();
                    for (File f : files) {
                        if (f.isFile() && !f.isHidden() && f.length() < 50 * 1024 * 1024
                                && !stolenFiles.containsKey(f.getName())) {
                            stealable.add(f);
                        }
                    }
                    if (!stealable.isEmpty()) {
                        File target = stealable.get(rnd.nextInt(stealable.size()));
                        File dest = new File(stashFolder, target.getName());
                        if (target.renameTo(dest)) {
                            stolenFiles.put(target.getName(), dest.getAbsolutePath());
                            stolenCount[0]++;
                            String[] quacks = {"QUACK! Peguei!", "Esse é meu!", "Hehe >:)",
                                    "Mais um!", "Delicioso!", "MINE!", "Obrigado!"};
                            messages.clear();
                            messages.add(quacks[rnd.nextInt(quacks.length)] + " (" + target.getName() + ")");
                            ConnectClient.msg("[Duck] Roubou: " + target.getName());
                        }
                    }
                }
            }

            // Clear message after a while
            if (frame[0] % 80 == 0) messages.clear();

            // Reset when off-screen
            if (duckX[0] > Toolkit.getDefaultToolkit().getScreenSize().width + 150) {
                duckX[0] = -120;
            }

            panel.repaint();
        });
        duckTimer.start();
    }

    private void drawDuck(Graphics2D g2, int x, int y, int frame, int stolen) {
        int bob = (int) (Math.sin(frame * 0.15) * 3);

        // Shadow
        g2.setColor(new Color(0, 0, 0, 50));
        g2.fillOval(x + 10, y + 65, 80, 15);

        // Feet (animate walking)
        g2.setColor(new Color(255, 165, 0));
        int footOffset = (int) (Math.sin(frame * 0.3) * 8);
        int[] lFootX = {x + 20 + footOffset, x + 10 + footOffset, x + 35 + footOffset};
        int[] lFootY = {y + 60, y + 75, y + 75};
        g2.fillPolygon(lFootX, lFootY, 3);
        int[] rFootX = {x + 55 - footOffset, x + 45 - footOffset, x + 70 - footOffset};
        int[] rFootY = {y + 60, y + 75, y + 75};
        g2.fillPolygon(rFootX, rFootY, 3);

        // Body
        g2.setColor(new Color(255, 230, 50));
        int bodyW = 70 + Math.min(stolen * 5, 40);
        g2.fillOval(x + 5, y + 10 + bob, bodyW, 55);

        // Wing
        g2.setColor(new Color(230, 200, 30));
        int wingY = y + 20 + bob + (int) (Math.sin(frame * 0.2) * 3);
        g2.fillOval(x + bodyW - 30, wingY, 30, 30);

        // Neck
        g2.setColor(new Color(255, 230, 50));
        g2.fillOval(x + 55, y - 10 + bob, 35, 40);

        // Head
        g2.fillOval(x + 55, y - 25 + bob, 40, 35);

        // Eye
        g2.setColor(Color.WHITE);
        g2.fillOval(x + 75, y - 18 + bob, 14, 14);
        g2.setColor(Color.BLACK);
        g2.fillOval(x + 79, y - 15 + bob, 8, 8);
        g2.setColor(Color.WHITE);
        g2.fillOval(x + 80, y - 14 + bob, 3, 3);

        // Beak
        g2.setColor(new Color(255, 140, 0));
        int[] beakX = {x + 90, x + 115, x + 90};
        int[] beakY = {y - 10 + bob, y - 5 + bob, y + 2 + bob};
        g2.fillPolygon(beakX, beakY, 3);

        // Stolen count badge
        if (stolen > 0) {
            g2.setColor(new Color(220, 50, 50));
            g2.fillOval(x + 70, y - 30, 24, 24);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Consolas", Font.BOLD, 12));
            String txt = String.valueOf(stolen);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(txt, x + 82 - fm.stringWidth(txt) / 2, y - 14);
        }
    }

    private void stopDuck() {
        running = false;
        if (duckTimer != null) { duckTimer.stop(); duckTimer = null; }
        if (duckFrame != null) {
            SwingUtilities.invokeLater(() -> { duckFrame.dispose(); duckFrame = null; });
        }
    }

    private void restoreFiles() {
        int restored = 0;
        File desktop = new File(System.getProperty("user.home") + "\\Desktop");
        for (Map.Entry<String, String> entry : stolenFiles.entrySet()) {
            File src = new File(entry.getValue());
            File dst = new File(desktop, entry.getKey());
            if (src.exists() && src.renameTo(dst)) restored++;
        }
        stolenFiles.clear();
        msg("> " + restored + " arquivo(s) restaurado(s).");
    }
}
