package app.controllers;

import app.dto.ShopDTO;
import app.services.ShopService;
import io.javalin.Javalin;
import io.javalin.http.Context;

import java.util.List;
import java.util.Map;

public class ShopController {

    private final ShopService shopService;

    public ShopController(ShopService shopService) {
        this.shopService = shopService;
    }

    public void registerRoutes(Javalin app) {
        app.get("/shops/category/{category}", this::getShopsByCategory);
    }

    // GET /shops/category/{category}
    private void getShopsByCategory(Context ctx) {
        String category = ctx.pathParam("category");
        try {
            List<ShopDTO> shops = shopService.getShopsByCategory(category);
            ctx.json(shops);
        } catch (RuntimeException e) {
            ctx.status(502).json(Map.of(
                    "message", "Failed to fetch shops for category",
                    "category", category,
                    "details", e.getMessage()
            ));
        }
    }
}
