package app.entities;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "items")
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private double purchasePrice;

    @Enumerated(EnumType.STRING)
    private ItemCategory category;

    private LocalDate acquisitionDate;

    @Column(length = 1000)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id")   // FK to students.id
    private Student borrower;

    public Item() {
    }

    public Item(String name, double purchasePrice, ItemCategory category,
                LocalDate acquisitionDate, String description) {
        this.name = name;
        this.purchasePrice = purchasePrice;
        this.category = category;
        this.acquisitionDate = acquisitionDate;
        this.description = description;
    }

    // Getters and setters

    public Long getId() {
        return id;
    }

    // no setter for id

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

    public Student getBorrower() {
        return borrower;
    }

    public void setBorrower(Student borrower) {
        this.borrower = borrower;
    }
}
