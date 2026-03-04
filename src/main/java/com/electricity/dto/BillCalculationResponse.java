package com.electricity.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BillCalculationResponse {
    private Long billId;
    private Double consumption;
    private Double unitRate;
    private Double basicCharge;
    private Double totalBill;
    private Integer month;
    private Integer year;
    private LocalDate dueDate;
    private String customerType;
}
