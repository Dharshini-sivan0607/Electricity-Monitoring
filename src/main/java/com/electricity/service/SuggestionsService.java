package com.electricity.service;

import com.electricity.entity.Bill;
import com.electricity.entity.MeterReading;
import com.electricity.repository.BillRepository;
import com.electricity.repository.MeterReadingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SuggestionsService {

    private final BillRepository billRepository;
    private final MeterReadingRepository meterReadingRepository;

    public String generateSuggestions(Long userId) {
        // Get last 3 bills for analysis
        List<Bill> recentBills = billRepository.findTop3ByUserIdOrderByBillDateDesc(userId);

        if (recentBills.isEmpty()) {
            return "No consumption data available yet.";
        }

        double totalConsumption = recentBills.stream()
                .mapToDouble(Bill::getConsumption)
                .sum();
        double averageConsumption = totalConsumption / recentBills.size();
        double maxConsumption = recentBills.stream()
                .mapToDouble(Bill::getConsumption)
                .max()
                .orElse(0);

        StringBuilder suggestions = new StringBuilder();
        suggestions.append("Based on your consumption analysis:\n\n");

        if (averageConsumption > 200) {
            suggestions.append("1. HIGH CONSUMPTION: Your average monthly consumption is %.0f kWh, which is high. \n")
                    .append("   - Consider using air conditioning more efficiently (set temperature to 24-26°C).\n")
                    .append("   - Use LED bulbs instead of traditional bulbs.\n")
                    .append("   - Install a solar water heating system.\n\n");
        } else if (averageConsumption > 100) {
            suggestions.append("1. MODERATE CONSUMPTION: Your average monthly consumption is %.0f kWh.\n")
                    .append("   - Consider upgrading old appliances to energy-efficient models.\n")
                    .append("   - Use a power strip to turn off multiple devices at once.\n\n");
        } else {
            suggestions.append("1. LOW CONSUMPTION: You are doing a great job with energy management! Continue these practices.\n\n");
        }

        double percentageIncrease = ((maxConsumption - averageConsumption) / averageConsumption) * 100;
        if (percentageIncrease > 20) {
            suggestions.append("2. CONSUMPTION SPIKE DETECTED: Your highest consumption was ").append(String.format("%.0f", maxConsumption))
                    .append(" kWh (").append(String.format("%.1f", percentageIncrease)).append("% above average).\n")
                    .append("   - Check for unusual usage patterns or faulty appliances.\n")
                    .append("   - Consider having your AC serviced for efficiency.\n\n");
        }

        suggestions.append("3. GENERAL RECOMMENDATIONS:\n")
                .append("   - Unplug chargers when not in use.\n")
                .append("   - Use natural lighting during the day.\n")
                .append("   - Maintain your appliances regularly.\n")
                .append("   - Check for water leaks (water heating accounts for significant energy usage).\n");

        return String.format(suggestions.toString(), averageConsumption);
    }

    public double getAverageConsumption(Long userId) {
        List<Bill> bills = billRepository.findTop12ByUserIdOrderByBillDateDesc(userId);
        if (bills.isEmpty()) return 0;
        return bills.stream()
                .mapToDouble(Bill::getConsumption)
                .average()
                .orElse(0);
    }

    public double getCurrentMonthConsumption(Long userId) {
        List<Bill> bills = billRepository.findTop1ByUserIdOrderByBillDateDesc(userId);
        if (bills.isEmpty()) return 0;
        return bills.get(0).getConsumption();
    }
}
