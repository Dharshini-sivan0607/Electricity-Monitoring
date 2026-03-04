package com.electricity.service;

import com.electricity.dto.BillCalculationRequest;
import com.electricity.dto.BillCalculationResponse;
import com.electricity.entity.*;
import com.electricity.repository.BillRepository;
import com.electricity.repository.MeterReadingRepository;
import com.electricity.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class BillCalculationService {

    private final BillRepository billRepository;
    private final MeterReadingRepository meterReadingRepository;
    private final UserRepository userRepository;

    // Tariff rates
    private static final double DOMESTIC_UNIT_RATE = 5.50; // Per kWh
    private static final double DOMESTIC_BASIC_CHARGE = 50.0; // Monthly
    private static final double INDUSTRIAL_UNIT_RATE = 7.25; // Per kWh
    private static final double INDUSTRIAL_BASIC_CHARGE = 200.0; // Per month or yearly

    public BillCalculationResponse calculateBill(BillCalculationRequest request, User user) {
        // Get the latest meter reading
        Optional<MeterReading> previousReadingOpt = meterReadingRepository
                .findLatestReadingByUser(user.getId());

        Double previousReading = previousReadingOpt.map(MeterReading::getMeterReading).orElse(0.0);
        Double currentReading = request.getCurrentMeterReading();

        if (currentReading < previousReading) {
            throw new IllegalArgumentException("Current reading cannot be less than previous reading");
        }

        Double consumption = currentReading - previousReading;

        // Determine rates based on customer type and billing period
        Double unitRate;
        Double basicCharge;

        String customerTypeStr = user.getCustomerType().toString();
        String billingPeriod = request.getBillingPeriod() == null ? "MONTHLY" : request.getBillingPeriod();

        if (customerTypeStr.equals("DOMESTIC")) {
            unitRate = DOMESTIC_UNIT_RATE;
            basicCharge = DOMESTIC_BASIC_CHARGE; // monthly
        } else {
            unitRate = INDUSTRIAL_UNIT_RATE;
            // For industrial users allow yearly billing -- if YEARLY, apply annual basic charge
            if ("YEARLY".equalsIgnoreCase(billingPeriod)) {
                basicCharge = INDUSTRIAL_BASIC_CHARGE * 12; // yearly basic charge
            } else {
                basicCharge = INDUSTRIAL_BASIC_CHARGE; // monthly
            }
        }

        Double billAmount = (consumption * unitRate) + basicCharge;

        // Create and save meter reading
        MeterReading reading = new MeterReading();
        reading.setUser(user);
        reading.setMeterReading(currentReading);
        reading.setPreviousReading(previousReading);
        reading.setReadingDate(LocalDate.now());
        reading.setMonthOfYear(LocalDate.now().getMonthValue());
        reading.setYearOfBill(LocalDate.now().getYear());
        meterReadingRepository.save(reading);

        // Create and save bill
        Bill bill = new Bill();
        bill.setUser(user);
        bill.setConsumption(consumption);
        bill.setUnitRate(unitRate);
        bill.setBasicCharge(basicCharge);
        bill.setTotalBill(billAmount);
        bill.setMonthOfYear(LocalDate.now().getMonthValue());
        bill.setYearOfBill(LocalDate.now().getYear());
        bill.setBillDate(LocalDate.now());

        // Due date logic: domestic monthly -> 30 days, industrial monthly -> 45 days, industrial yearly -> 60 days
        if (user.getCustomerType().toString().equals("DOMESTIC")) {
            bill.setDueDate(LocalDate.now().plusDays(30));
        } else {
            if ("YEARLY".equalsIgnoreCase(billingPeriod)) {
                bill.setDueDate(LocalDate.now().plusDays(60));
            } else {
                bill.setDueDate(LocalDate.now().plusDays(45));
            }
        }
        billRepository.save(bill);

        // Return response
        return BillCalculationResponse.builder()
                .billId(bill.getId())
                .consumption(consumption)
                .unitRate(unitRate)
                .basicCharge(basicCharge)
                .totalBill(billAmount)
                .month(bill.getMonthOfYear())
                .year(bill.getYearOfBill())
                .dueDate(bill.getDueDate())
                .customerType(user.getCustomerType().toString())
                .build();
    }

    public Optional<Bill> getBillById(Long billId) {
        return billRepository.findById(billId);
    }

    public void markBillAsPaid(Long billId) {
        Optional<Bill> bill = billRepository.findById(billId);
        if (bill.isPresent()) {
            Bill b = bill.get();
            b.setStatus(BillStatus.PAID);
            b.setPaidDate(LocalDate.now());
            billRepository.save(b);
        }
    }
}
