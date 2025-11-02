package com.autoapp.socketcontroller;

import basecontroller.IBaseController;
import com.autoapp.service.UserService;
import com.google.gson.JsonObject;

/**
 * Controlador de autenticación que implementa IBaseController
 * para integrarse con el SocketServer genérico
 */
public class AuthSocketController implements IBaseController<JsonObject, JsonObject> {

    private final UserService userService;

    public AuthSocketController() {
        this.userService = new UserService();
    }

    @Override
    public String getControllerName() {
        return "Auth";
    }

    @Override
    public JsonObject route(JsonObject request) {
        String action = request.get("action").getAsString();
        JsonObject response = new JsonObject();

        switch (action) {
            case "login":
                return handleLogin(request);
            case "register":
                return handleRegister(request);
            default:
                response.addProperty("success", false);
                response.addProperty("error", "Acción desconocida: " + action);
                return response;
        }
    }

    private JsonObject handleLogin(JsonObject request) {
        JsonObject response = new JsonObject();

        try {
            String username = request.get("username").getAsString();
            String password = request.get("password").getAsString();

            boolean authenticated = userService.authenticate(username, password);

            if (authenticated) {
                response.addProperty("success", true);
                response.addProperty("message", "Login exitoso");
                response.addProperty("username", username);
            } else {
                response.addProperty("success", false);
                response.addProperty("error", "Credenciales inválidas");
            }
        } catch (Exception e) {
            response.addProperty("success", false);
            response.addProperty("error", "Error en el login: " + e.getMessage());
        }

        return response;
    }

    private JsonObject handleRegister(JsonObject request) {
        JsonObject response = new JsonObject();

        try {
            String username = request.get("username").getAsString();
            String password = request.get("password").getAsString();

            if (userService.userExists(username)) {
                response.addProperty("success", false);
                response.addProperty("error", "El usuario ya existe");
                return response;
            }

            boolean created = userService.createUser(username, password);

            if (created) {
                response.addProperty("success", true);
                response.addProperty("message", "Usuario creado exitosamente");
            } else {
                response.addProperty("success", false);
                response.addProperty("error", "No se pudo crear el usuario");
            }
        } catch (Exception e) {
            response.addProperty("success", false);
            response.addProperty("error", "Error en el registro: " + e.getMessage());
        }

        return response;
    }
}