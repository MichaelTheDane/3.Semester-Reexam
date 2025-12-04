package app.controllers;

import app.dto.ItemDTO;
import app.services.AuthService;
import app.services.ItemService;
import io.javalin.Javalin;
import io.javalin.http.Context;

import java.util.List;
import java.util.Map;

public class ItemController {

    private final ItemService itemService;
    private final AuthService authService;

    public ItemController(ItemService itemService, AuthService authService) {
        this.itemService = itemService;
        this.authService = authService;
    }

    public void registerRoutes(Javalin app) {
        app.get("/items", this::getAllItems);
        app.get("/items/{id}", this::getItemById);
        app.post("/items", this::createItem);
        app.put("/items/{id}", this::updateItem);
        app.delete("/items/{id}", this::deleteItem);

        app.put("/items/{itemId}/students/{studentId}", this::assignItemToStudent);
        app.post("/items/populate", this::populateItems);
    }

    // GET /items
    private void getAllItems(Context ctx) {
        String category = ctx.queryParam("category");
        try {
            List<ItemDTO> items = itemService.getItemsByCategory(category);
            ctx.json(items);
        } catch (IllegalArgumentException e) {
            ctx.status(400).json(Map.of("message", e.getMessage()));
        }
    }


    // GET /items/{id}
    private void getItemById(Context ctx) {
        Long id = ctx.pathParamAsClass("id", Long.class).get();

        ItemDTO item = itemService.getItemByIdWithShops(id);
        if (item == null) {
            ctx.status(404).json(Map.of("message", "Item not found"));
        } else {
            ctx.json(item);  // now "shops" will be [] or [ ... ], but not null
        }
    }



    // POST /items
    private void createItem(Context ctx) {
        if (!authService.ensureAdmin(ctx)) return;

        try {
            ItemDTO dto = ctx.bodyAsClass(ItemDTO.class);
            ItemDTO created = itemService.createItem(dto);
            ctx.status(201).json(created);
        } catch (IllegalArgumentException e) {
            ctx.status(400).json(Map.of("message", e.getMessage()));
        }
    }

    // PUT /items/{id}
    private void updateItem(Context ctx) {
        if (!authService.ensureAdmin(ctx)) return;

        Long id = ctx.pathParamAsClass("id", Long.class).get();
        try {
            ItemDTO dto = ctx.bodyAsClass(ItemDTO.class);
            ItemDTO updated = itemService.updateItem(id, dto);
            if (updated == null) {
                ctx.status(404).json(Map.of("message", "Item not found"));
            } else {
                ctx.json(updated);
            }
        } catch (IllegalArgumentException e) {
            ctx.status(400).json(Map.of("message", e.getMessage()));
        }
    }

    // DELETE /items/{id}
    private void deleteItem(Context ctx) {
        if (!authService.ensureAdmin(ctx)) return;

        Long id = ctx.pathParamAsClass("id", Long.class).get();
        boolean deleted = itemService.deleteItem(id);
        if (deleted) {
            ctx.status(204);
        } else {
            ctx.status(404).json(Map.of("message", "Item not found"));
        }
    }

    // PUT /items/{itemId}/students/{studentId}
    private void assignItemToStudent(Context ctx) {
        if (!authService.ensureAdmin(ctx)) return;

        Long itemId = ctx.pathParamAsClass("itemId", Long.class).get();
        Long studentId = ctx.pathParamAsClass("studentId", Long.class).get();

        try {
            ItemDTO updated = itemService.assignItemToStudent(itemId, studentId);
            ctx.json(updated);
        } catch (IllegalArgumentException e) {
            ctx.status(400).json(Map.of("message", e.getMessage()));
        }
    }

    // POST /items/populate
    private void populateItems(Context ctx) {
        if (!authService.ensureAdmin(ctx)) return;

        itemService.populateSampleData();
        ctx.status(200).json(Map.of("message", "Sample data populated"));
    }


}
