package app.dto;

import java.time.LocalDate;
import java.util.List;

public class StudentDTO {

    private Long id;
    private String name;
    private String email;
    private String phone;
    private LocalDate enrollmentDate;

    // IDs of borrowed items (for output)
    private List<Long> borrowedItemIds;

    public StudentDTO() {
    }

    public StudentDTO(Long id, String name, String email, String phone,
                      LocalDate enrollmentDate, List<Long> borrowedItemIds) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.enrollmentDate = enrollmentDate;
        this.borrowedItemIds = borrowedItemIds;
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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public LocalDate getEnrollmentDate() {
        return enrollmentDate;
    }

    public void setEnrollmentDate(LocalDate enrollmentDate) {
        this.enrollmentDate = enrollmentDate;
    }

    public List<Long> getBorrowedItemIds() {
        return borrowedItemIds;
    }

    public void setBorrowedItemIds(List<Long> borrowedItemIds) {
        this.borrowedItemIds = borrowedItemIds;
    }
}
