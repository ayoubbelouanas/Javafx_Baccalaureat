package com.pfm.baccalaureat.network;

import com.pfm.baccalaureat.multiplayer.server.GameServer;
import com.pfm.baccalaureat.util.Config;

public class ServerMain {

    public static void main(String[] args) {
        try {
            int port = Integer.parseInt(Config.get("multi.port"));
            int timeoutSec = Integer.parseInt(Config.get("multi.timeoutSec"));

            // Optionnel: override via args
            if (args.length >= 1) port = Integer.parseInt(args[0]);
            if (args.length >= 2) timeoutSec = Integer.parseInt(args[1]);

            GameServer server = new GameServer(port, timeoutSec); // ✅ 2 params
            server.start();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
