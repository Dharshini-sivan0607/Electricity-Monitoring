package com.electricity.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "bills")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Bill {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(nullable = false)
    private Double consumption; // kWh
    
    @Column(nullable = false)
    private Double unitRate; // Rate per kWh
    
    @Column(nullable = false)
    private Double basicCharge;
    
    @Column(nullable = false)
    private Double totalBill;
    
    @Column(nullable = false)
    private Integer monthOfYear;
    
    @Column(nullable = false)
    private Integer yearOfBill;
    
    @Column(nullable = false)
    private LocalDate billDate;
    
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private BillStatus status = BillStatus.PENDING;
    
    private LocalDate dueDate;
    
    private LocalDate paidDate;
    
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();
}
