package com.ishhwarrii.flint.server;

import com.ishhwarrii.flint.command.RequestHandler;
import com.ishhwarrii.flint.protocol.ProtocolException;
import com.ishhwarrii.flint.protocol.RespDecoder;
import com.ishhwarrii.flint.protocol.RespEncoder;
import com.ishhwarrii.flint.protocol.RespValue;

import java.io.IOException;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;

public class FlintServer {

    private final int port;
    private final RequestHandler handler;

    public FlintServer(int port, RequestHandler handler) {
        this.port = port;
        this.handler = handler;
    }

    public void start() throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Flint listening on port " + port);
            while (true) {
                try (Socket client = serverSocket.accept()) {
                    System.out.println("Client connected: " + client.getRemoteSocketAddress());
                    serve(client);
                    System.out.println("Client disconnected");
                } catch (IOException e) {
                    System.out.println("Connection error: " + e.getMessage());
                }
            }
        }
    }

    private void serve(Socket client) throws IOException {
        RespDecoder decoder = new RespDecoder(client.getInputStream());
        OutputStream out = client.getOutputStream();

        while (true) {
            List<String> command;
            try {
                command = decoder.readCommand();
            } catch (ProtocolException e) {
                out.write(RespEncoder.encode(
                        new RespValue.ErrorReply("ERR Protocol error: " + e.getMessage())));
                out.flush();
                return;
            }
            if (command == null) {
                return;
            }
            out.write(RespEncoder.encode(handler.handle(command)));
            out.flush();
        }
    }
}
