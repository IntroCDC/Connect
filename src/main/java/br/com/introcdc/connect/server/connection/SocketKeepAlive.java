package br.com.introcdc.connect.server.connection;
/*
 * Written by IntroCDC, Bruno Coêlho at 15/01/2025 - 18:09
 */

public class SocketKeepAlive implements Runnable {

    private final ClientHandler handler;
    private volatile boolean alive = true;

    public SocketKeepAlive(ClientHandler handler) {
        this.handler = handler;
    }

    public ClientHandler getHandler() {
        return handler;
    }

    public void stop() {
        alive = false;
    }

    @Override
    public void run() {
        while (alive && handler != null && handler.getClientSocket() != null
                && !handler.getClientSocket().isClosed()) {
            handler.send("ignore");
            try {
                Thread.sleep(60 * 1000);
            } catch (InterruptedException ignored) {
                break;
            }
        }
    }

}
