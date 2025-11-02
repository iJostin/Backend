package com.autoapp;

import com.autoapp.socketcontroller.AuthSocketController;
import com.autoapp.socketcontroller.CarSocketController;
import com.autoapp.socketcontroller.MaintenanceSocketController;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import socketserver.IRequestParser;
import socketserver.IResponseSerializer;
import socketserver.MessageBroadcaster;
import socketserver.SocketServer;

/**
 * Clase principal del servidor que inicializa el SocketServer genérico
 * con todos los controladores del sistema de automóviles
 */
public class main {

    private static final int REQUEST_PORT = 12345;
    private static final int BROADCAST_PORT = 12346;

    public static void main(String[] args) {
        System.out.println("=== Iniciando Servidor de Gestión de Automóviles ===");

        // 1. Crear el SocketServer
        SocketServer<JsonObject, JsonObject> server = new SocketServer<>(REQUEST_PORT);

        // 2. Crear el MessageBroadcaster para notificaciones
        MessageBroadcaster broadcaster = new MessageBroadcaster(BROADCAST_PORT);
        server.setMessageBroadcaster(broadcaster);

        // 3. Parser y Serializer genéricos (todos los controladores usan JSON)
        IRequestParser<JsonObject> jsonParser = json -> JsonParser.parseString(json).getAsJsonObject();
        IResponseSerializer<JsonObject> jsonSerializer = JsonObject::toString;

        // 4. Registrar controlador de autenticación
        AuthSocketController authController = new AuthSocketController();
        server.addController(authController, jsonParser, jsonSerializer);
        System.out.println("[ServerMain] Controlador Auth registrado");

        // 5. Registrar controlador de autos
        CarSocketController carController = new CarSocketController();
        server.addController(carController, jsonParser, jsonSerializer);
        System.out.println("[ServerMain] Controlador Car registrado");

        // 6. Registrar controlador de mantenimientos (necesita referencia a CarController)
        MaintenanceSocketController maintenanceController = new MaintenanceSocketController(carController);
        server.addController(maintenanceController, jsonParser, jsonSerializer);
        System.out.println("[ServerMain] Controlador Maintenance registrado");

        // 7. Iniciar servidores
        server.start();
        broadcaster.start();

        System.out.println("\n=== Servidor iniciado correctamente ===");
        System.out.println("Puerto de solicitudes: " + REQUEST_PORT);
        System.out.println("Puerto de broadcasts: " + BROADCAST_PORT);
        System.out.println("Esperando conexiones...\n");

        // 8. Hook para cerrar correctamente
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\n=== Cerrando servidor ===");
            server.stop();
            broadcaster.stop();
        }));
    }
}