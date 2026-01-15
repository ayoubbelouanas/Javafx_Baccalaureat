package com.pfm.baccalaureat.network;

import java.io.*;
import java.net.Socket;

public class ClientHandler implements Runnable {

    private final Socket socket;
    private final GameServer server;
    private PrintWriter out;
    private BufferedReader in;

    public ClientHandler(Socket socket, GameServer server) {
        this.socket = socket;
        this.server = server;
    }

    @Override
    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            String msg;
            while ((msg = in.readLine()) != null) {
                System.out.println(" Reçu: " + msg);
                server.broadcast(msg);
            }

        } catch (IOException e) {
            System.out.println("❌ Client déconnecté");
        } finally {
            server.remove(this);
            try { socket.close(); } catch (IOException ignored) {}
        }
    }

    public void send(String msg) {
        out.println(msg);
    }
}
