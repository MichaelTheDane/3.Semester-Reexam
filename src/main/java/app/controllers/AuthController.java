package app.controllers;

import app.dto.LoginRequestDTO;
import app.services.AuthService;
import io.javalin.Javalin;
import io.javalin.http.Context;

import java.util.Map;

public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    public void registerRoutes(Javalin app) {
        app.post("/login", this::login);
    }

    // POST /login
    private void login(Context ctx) {
        try {
            LoginRequestDTO loginRequest = ctx.bodyAsClass(LoginRequestDTO.class);
            String token = authService.loginAndGetToken(loginRequest);
            ctx.json(Map.of("token", token));
        } catch (IllegalArgumentException e) {
            ctx.status(401).json(Map.of("message", e.getMessage()));
        }
    }
}
