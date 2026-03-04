package com.electricity.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BillCalculationRequest {
    private Double currentMeterReading;
    private String customerType; // DOMESTIC or INDUSTRIAL
    private String billingPeriod; // MONTHLY or YEARLY
}
