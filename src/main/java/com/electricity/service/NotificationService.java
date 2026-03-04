package com.electricity.service;

import com.electricity.entity.Bill;
import com.electricity.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final JavaMailSender mailSender;

    public void sendBillNotificationEmail(User user, Bill bill, String suggestions) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(user.getEmail());
            message.setSubject("Your Electricity Bill - " + bill.getMonthOfYear() + "/" + bill.getYearOfBill());
            message.setText(buildBillEmailContent(user, bill, suggestions));
            message.setFrom("noreply@electricitybillcalculator.com");

            mailSender.send(message);
        } catch (Exception e) {
            System.err.println("Failed to send email: " + e.getMessage());
        }
    }

    private String buildBillEmailContent(User user, Bill bill, String suggestions) {
        return String.format(
                "Dear %s,\n\n" +
                "Your Electricity Bill for %d/%d:\n\n" +
                "Customer Type: %s\n" +
                "Meter Reading: %s\n" +
                "Consumption: %.2f kWh\n" +
                "Unit Rate: Rs. %.2f per kWh\n" +
                "Basic Charge: Rs. %.2f\n" +
                "Total Amount Due: Rs. %.2f\n" +
                "Due Date: %s\n\n" +
                "Energy Saving Suggestions:\n%s\n\n" +
                "Thank you for using our service.\n\n" +
                "Best Regards,\nElectricity Bill Management System",
                user.getFullName(),
                bill.getMonthOfYear(), bill.getYearOfBill(),
                user.getCustomerType(),
                user.getMeterNumber(),
                bill.getConsumption(),
                bill.getUnitRate(),
                bill.getBasicCharge(),
                bill.getTotalBill(),
                bill.getDueDate(),
                suggestions
        );
    }

    public void sendSMSNotification(String phoneNumber, Bill bill) {
        try {
            String message = String.format(
                    "Your electricity bill for %d/%d is Rs. %.2f. Due date: %s. Pay online at www.ebillsystem.com",
                    bill.getMonthOfYear(), bill.getYearOfBill(), bill.getTotalBill(), bill.getDueDate()
            );
            // SMS implementation would go here (using Twilio or similar)
            System.out.println("SMS would be sent to: " + phoneNumber + " - " + message);
        } catch (Exception e) {
            System.err.println("Failed to send SMS: " + e.getMessage());
        }
    }
}
