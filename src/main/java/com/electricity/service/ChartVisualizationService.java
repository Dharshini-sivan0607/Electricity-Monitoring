package com.electricity.service;

import com.electricity.entity.Bill;
import com.electricity.repository.BillRepository;
import lombok.RequiredArgsConstructor;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ChartVisualizationService {

    private final BillRepository billRepository;

    public byte[] generateConsumptionTrendChart(Long userId) throws Exception {
        List<Bill> bills = billRepository.findTop12ByUserIdOrderByBillDateDesc(userId);

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        
        for (int i = bills.size() - 1; i >= 0; i--) {
            Bill bill = bills.get(i);
            String monthYear = bill.getMonthOfYear() + "/" + bill.getYearOfBill();
            dataset.addValue(bill.getConsumption(), "Consumption (kWh)", monthYear);
        }

        JFreeChart chart = ChartFactory.createLineChart(
                "Monthly Consumption Trend",
                "Month",
                "Consumption (kWh)",
                dataset
        );

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        ChartUtils.writeChartAsPNG(outputStream, chart, 800, 400);
        return outputStream.toByteArray();
    }

    public byte[] generateBillBreakdownChart(Long billId) throws Exception {
        Bill bill = billRepository.findById(billId).orElseThrow();

        DefaultPieDataset dataset = new DefaultPieDataset();
        dataset.setValue("Energy Charges", bill.getConsumption() * bill.getUnitRate());
        dataset.setValue("Basic Charge", bill.getBasicCharge());

        JFreeChart chart = ChartFactory.createPieChart(
                "Bill Breakdown - " + bill.getMonthOfYear() + "/" + bill.getYearOfBill(),
                dataset,
                true,
                true,
                false
        );

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        ChartUtils.writeChartAsPNG(outputStream, chart, 600, 400);
        return outputStream.toByteArray();
    }

    public byte[] generateComparisonChart(Long userId) throws Exception {
        List<Bill> bills = billRepository.findTop6ByUserIdOrderByBillDateDesc(userId);

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        
        for (int i = bills.size() - 1; i >= 0; i--) {
            Bill bill = bills.get(i);
            String monthYear = bill.getMonthOfYear() + "/" + bill.getYearOfBill();
            dataset.addValue(bill.getTotalBill(), "Total Bill (Rs.)", monthYear);
            dataset.addValue(bill.getConsumption(), "Consumption (kWh)", monthYear);
        }

        JFreeChart chart = ChartFactory.createBarChart(
                "Bill Comparison (Last 6 Months)",
                "Month",
                "Amount",
                dataset
        );

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        ChartUtils.writeChartAsPNG(outputStream, chart, 800, 400);
        return outputStream.toByteArray();
    }
}
