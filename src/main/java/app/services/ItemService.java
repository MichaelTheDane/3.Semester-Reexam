package app.services;

import app.config.DataPopulator;
import app.dto.ItemDTO;
import app.persistence.ItemDAO;
import app.entities.ItemCategory;
import app.services.ShopService;
import app.dto.ShopDTO;

import java.util.Collections;
import java.util.List;



import java.util.List;

public class ItemService {

    private final ItemDAO itemDAO;
    private final ShopService shopService;

    public ItemService() {
        this(new ItemDAO(), new ShopService());
    }

    public ItemService(ItemDAO itemDAO, ShopService shopService) {
        this.itemDAO = itemDAO;
        this.shopService = shopService;
    }

    public List<ItemDTO> getAllItems() {
        return itemDAO.findAll();
    }

    public ItemDTO getItemById(Long id) {
        return itemDAO.findById(id); // may be null
    }

    public ItemDTO createItem(ItemDTO dto) {
        return itemDAO.create(dto);
    }

    public ItemDTO updateItem(Long id, ItemDTO dto) {
        dto.setId(id);
        return itemDAO.update(dto); // may be null if not found
    }

    public boolean deleteItem(Long id) {
        return itemDAO.delete(id);
    }

    public ItemDTO assignItemToStudent(Long itemId, Long studentId) {
        return itemDAO.assignToStudent(itemId, studentId);
    }

    public ItemDTO unassignItemFromStudent(Long itemId) {
        return itemDAO.unassignFromStudent(itemId);
    }

    public void populateSampleData() {
        DataPopulator.populate();
    }

    public List<ItemDTO> getItemsByCategory(String categoryName) {
        if (categoryName == null || categoryName.isBlank()) {
            return getAllItems();
        }

        try {
            ItemCategory category = ItemCategory.valueOf(categoryName.toUpperCase());
            return itemDAO.findByCategory(category);
        } catch (IllegalArgumentException e) {
            // invalid category string
            throw new IllegalArgumentException("Invalid category: " + categoryName);
        }
    }

    public ItemDTO getItemByIdWithShops(Long id) {
        ItemDTO item = getItemById(id);
        if (item == null) {
            return null;
        }

        List<ShopDTO> shops = Collections.emptyList();

        try {
            if (item.getCategory() != null) {
                String categoryName = item.getCategory().name().toLowerCase();
                shops = shopService.getShopsByCategory(categoryName);
            }
        } catch (RuntimeException e) {
            // Optionally log the error, but don't fail the whole request
            // log.warn("Failed to fetch shops for category {}", item.getCategory(), e);
        }

        item.setShops(shops); // ALWAYS set a non-null list (maybe empty)
        return item;
    }

}
