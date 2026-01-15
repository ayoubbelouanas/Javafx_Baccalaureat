package com.pfm.baccalaureat.network;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class GameServer {

    private final int port;
    private ServerSocket serverSocket;

    // liste thread-safe des clients
    private final List<ClientHandler> clients = new CopyOnWriteArrayList<>();

    public GameServer(int port) {
        this.port = port;
    }

    public void start() throws IOException {
        serverSocket = new ServerSocket(port);
        System.out.println("🟢 Serveur lancé sur le port " + port);

        while (true) {
            Socket socket = serverSocket.accept();
            System.out.println("🔵 Nouveau client connecté");

            ClientHandler handler = new ClientHandler(socket, this);
            clients.add(handler);
            new Thread(handler).start();
        }
    }

    public void broadcast(String message) {
        for (ClientHandler c : clients) {
            c.send(message);
        }
    }

    public void remove(ClientHandler client) {
        clients.remove(client);
    }
}
