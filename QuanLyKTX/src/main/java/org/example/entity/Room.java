package org.example.entity;

import jakarta.persistence.*;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "rooms")
public class Room implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(
            name = "room_number",
            nullable = false,
            unique = true,
            length = 20
    )
    private String roomNumber;

    // =====================================================
    // Nam / Nữ / VIP
    // =====================================================
    @Column(name = "room_type", length = 50)
    private String roomType;

    @Column(name = "capacity", nullable = false)
    private Integer capacity;

    @Column(
            name = "current_occupancy",
            nullable = false
    )
    private Integer currentOccupancy = 0;

    @Column(name = "price", nullable = false)
    private Double price;

    // =====================================================
    // AVAILABLE / FULL / MAINTENANCE
    // =====================================================
    @Column(name = "status", length = 20)
    private String status;

    @Column(name = "description", length = 255)
    private String description;

    // =====================================================
    // SINH VIÊN ĐÃ ĐƯỢC DUYỆT VÀO PHÒNG
    // =====================================================
    @OneToMany(mappedBy = "room")
    private List<Student> students =
            new ArrayList<>();

    // =====================================================
    // SINH VIÊN ĐANG CHỜ DUYỆT
    // =====================================================
    @OneToMany(mappedBy = "requestRoom")
    private List<Student> pendingStudents =
            new ArrayList<>();

    // =====================================================
    // CONSTRUCTOR
    // =====================================================
    public Room() {

        this.status = "AVAILABLE";
    }

    public Room(
            String roomNumber,
            String roomType,
            Integer capacity,
            Double price,
            String description
    ) {

        this.roomNumber = roomNumber;

        this.roomType = roomType;

        this.capacity = capacity;

        this.currentOccupancy = 0;

        this.price = price;

        this.description = description;

        this.status = "AVAILABLE";
    }

    // =====================================================
    // GETTER SETTER
    // =====================================================
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public String getRoomType() {
        return roomType;
    }

    public void setRoomType(String roomType) {
        this.roomType = roomType;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public Integer getCurrentOccupancy() {
        return currentOccupancy;
    }

    public void setCurrentOccupancy(
            Integer currentOccupancy
    ) {
        this.currentOccupancy = currentOccupancy;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(
            String description
    ) {
        this.description = description;
    }

    public List<Student> getStudents() {
        return students;
    }

    public void setStudents(
            List<Student> students
    ) {
        this.students = students;
    }

    public List<Student> getPendingStudents() {
        return pendingStudents;
    }

    public void setPendingStudents(
            List<Student> pendingStudents
    ) {
        this.pendingStudents = pendingStudents;
    }

    // =====================================================
    // SLOT TRỐNG
    // =====================================================
    public int getAvailableSlots() {

        return capacity - currentOccupancy;
    }

    // =====================================================
    // KIỂM TRA FULL
    // =====================================================
    public boolean isFull() {

        return currentOccupancy >= capacity;
    }

    // =====================================================
    // UPDATE STATUS
    // =====================================================
    public void updateStatus() {

        if (currentOccupancy >= capacity) {

            status = "FULL";

        } else {

            status = "AVAILABLE";
        }
    }

    // =====================================================
    // TO STRING
    // =====================================================
    @Override
    public String toString() {

        return roomNumber
                + " ("
                + currentOccupancy
                + "/"
                + capacity
                + ")";
    }
}