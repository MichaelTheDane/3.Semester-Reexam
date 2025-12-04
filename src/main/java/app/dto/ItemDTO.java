package app.dto;

import app.entities.ItemCategory;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ItemDTO {

    private Long id;
    private String name;
    private double purchasePrice;
    private ItemCategory category;
    private LocalDate acquisitionDate;
    private String description;

    private List<ShopDTO> shops = new ArrayList<>();

    // Borrowing info: which student has it (if any)
    private Long borrowerId;

    public ItemDTO() {
    }

    public ItemDTO(Long id, String name, double purchasePrice, ItemCategory category,
                   LocalDate acquisitionDate, String description, Long borrowerId) {
        this.id = id;
        this.name = name;
        this.purchasePrice = purchasePrice;
        this.category = category;
        this.acquisitionDate = acquisitionDate;
        this.description = description;
        this.borrowerId = borrowerId;
        this.shops = new ArrayList<>();
    }

    // Getters & setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPurchasePrice() {
        return purchasePrice;
    }

    public void setPurchasePrice(double purchasePrice) {
        this.purchasePrice = purchasePrice;
    }

    public ItemCategory getCategory() {
        return category;
    }

    public void setCategory(ItemCategory category) {
        this.category = category;
    }

    public LocalDate getAcquisitionDate() {
        return acquisitionDate;
    }

    public void setAcquisitionDate(LocalDate acquisitionDate) {
        this.acquisitionDate = acquisitionDate;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getBorrowerId() {
        return borrowerId;
    }

    public void setBorrowerId(Long borrowerId) {
        this.borrowerId = borrowerId;
    }

    public List<ShopDTO> getShops() {
        return shops;
    }

    public void setShops(List<ShopDTO> shops) {
        this.shops = shops;
    }
}
