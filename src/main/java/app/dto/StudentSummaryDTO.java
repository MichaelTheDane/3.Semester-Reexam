package app.dto;

public class StudentSummaryDTO {

    private Long studentId;
    private String studentName;
    private double totalPurchasePrice;
    private int itemCount;

    public StudentSummaryDTO() {
    }

    public StudentSummaryDTO(Long studentId, String studentName,
                             double totalPurchasePrice, int itemCount) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.totalPurchasePrice = totalPurchasePrice;
        this.itemCount = itemCount;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public double getTotalPurchasePrice() {
        return totalPurchasePrice;
    }

    public void setTotalPurchasePrice(double totalPurchasePrice) {
        this.totalPurchasePrice = totalPurchasePrice;
    }

    public int getItemCount() {
        return itemCount;
    }

    public void setItemCount(int itemCount) {
        this.itemCount = itemCount;
    }
}
