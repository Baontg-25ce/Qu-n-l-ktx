package org.example.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Entity
@Table(name = "invoices")
public class Invoice implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Temporal(TemporalType.DATE)
    @Column(name = "invoice_date", nullable = false)
    private Date invoiceDate;

    @Column(name = "month", nullable = false)
    private Integer month;

    @Column(name = "year", nullable = false)
    private Integer year;

    @Column(name = "room_fee", nullable = false)
    private Double roomFee;

    @Column(name = "electric_fee", nullable = false)
    private Double electricFee;

    @Column(name = "water_fee", nullable = false)
    private Double waterFee;

    @Column(name = "service_fee", nullable = false)
    private Double serviceFee;

    @Column(name = "total_amount", nullable = false)
    private Double totalAmount;

    @Column(name = "status", length = 20)
    private String status; // UNPAID, PAID

    @Column(name = "note", length = 255)
    private String note;

    public Invoice() {
        this.invoiceDate = new Date();
        this.status = "UNPAID";
    }

    public Invoice(Student student, Integer month, Integer year,
                   Double roomFee, Double electricFee,
                   Double waterFee, Double serviceFee, String note) {
        this.student = student;
        this.month = month;
        this.year = year;
        this.roomFee = roomFee;
        this.electricFee = electricFee;
        this.waterFee = waterFee;
        this.serviceFee = serviceFee;
        this.note = note;
        this.invoiceDate = new Date();
        this.status = "UNPAID";
        calculateTotal();
    }

    public void calculateTotal() {
        totalAmount = roomFee + electricFee + waterFee + serviceFee;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public Date getInvoiceDate() {
        return invoiceDate;
    }

    public void setInvoiceDate(Date invoiceDate) {
        this.invoiceDate = invoiceDate;
    }

    public Integer getMonth() {
        return month;
    }

    public void setMonth(Integer month) {
        this.month = month;
    }

    public Integer getYear() {
        return year;
    }

    public void setYear(Integer year) {
        this.year = year;
    }

    public Double getRoomFee() {
        return roomFee;
    }

    public void setRoomFee(Double roomFee) {
        this.roomFee = roomFee;
        calculateTotal();
    }

    public Double getElectricFee() {
        return electricFee;
    }

    public void setElectricFee(Double electricFee) {
        this.electricFee = electricFee;
        calculateTotal();
    }

    public Double getWaterFee() {
        return waterFee;
    }

    public void setWaterFee(Double waterFee) {
        this.waterFee = waterFee;
        calculateTotal();
    }

    public Double getServiceFee() {
        return serviceFee;
    }

    public void setServiceFee(Double serviceFee) {
        this.serviceFee = serviceFee;
        calculateTotal();
    }

    public Double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(Double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public boolean isPaid() {
        return "PAID".equalsIgnoreCase(status);
    }

    @Override
    public String toString() {
        return "Hóa đơn " + month + "/" + year + " - " + student.getFullName();
    }
}