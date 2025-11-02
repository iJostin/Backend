package com.autoapp.server;

import com.autoapp.handler.ClientHandler;
import socketserver.MessageBroadcaster;
import socketserver.SocketServer;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class CarServer {
    private static final int PORT = 12345;

    public static void main(String[] args) {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Servidor iniciado en puerto " + PORT);

            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Nuevo cliente conectado: " + clientSocket.getInetAddress());

                // Crear un nuevo hilo para cada cliente
                ClientHandler clientHandler = new ClientHandler(clientSocket);
                clientHandler.start();
            }
        } catch (IOException e) {
            System.err.println("Error en el servidor: " + e.getMessage());
        }
    }
}
