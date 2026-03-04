package com.electricity.controller;

import com.electricity.dto.BillCalculationRequest;
import com.electricity.dto.BillCalculationResponse;
import com.electricity.entity.Bill;
import com.electricity.entity.User;
import com.electricity.repository.BillRepository;
import com.electricity.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/bills")
public class BillController {

    private final BillCalculationService billCalculationService;
    private final UserService userService;
    private final SuggestionsService suggestionsService;
    private final PDFReportService pdfReportService;
    private final NotificationService notificationService;
    private final ChartVisualizationService chartService;
    private final BillRepository billRepository;

    @GetMapping("/calculate")
    public String calculateBillPage(Authentication authentication, Model model) {
        User user = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        model.addAttribute("user", user);
        model.addAttribute("billRequest", new BillCalculationRequest());
        return "calculate-bill";
    }

    @PostMapping("/calculate")
    public String calculateBill(Authentication authentication,
                                @ModelAttribute BillCalculationRequest request,
                                Model model) {
        try {
            User user = userService.findByUsername(authentication.getName())
                    .orElseThrow(() -> new IllegalArgumentException("User not found"));

            BillCalculationResponse response = billCalculationService.calculateBill(request, user);
            String suggestions = suggestionsService.generateSuggestions(user.getId());

            // Get the bill
            Bill bill = billRepository.findById(response.getBillId()).orElseThrow();

            // Send notification
            notificationService.sendBillNotificationEmail(user, bill, suggestions);
            notificationService.sendSMSNotification(user.getPhoneNumber(), bill);

            model.addAttribute("billResponse", response);
            model.addAttribute("suggestions", suggestions);
            model.addAttribute("success", "Bill calculated successfully! Check your email for the detailed bill.");

            return "bill-result";
        } catch (Exception e) {
            model.addAttribute("error", "Error calculating bill: " + e.getMessage());
            return "calculate-bill";
        }
    }

    @GetMapping("/view/{billId}")
    public String viewBill(@PathVariable Long billId, Model model) {
        try {
            Bill bill = billRepository.findById(billId)
                    .orElseThrow(() -> new IllegalArgumentException("Bill not found"));

            String suggestions = suggestionsService.generateSuggestions(bill.getUser().getId());

            model.addAttribute("bill", bill);
            model.addAttribute("suggestions", suggestions);

            return "bill-details";
        } catch (Exception e) {
            model.addAttribute("error", "Error loading bill: " + e.getMessage());
            return "redirect:/dashboard";
        }
    }

    @GetMapping("/history")
    public String billHistory(Authentication authentication, Model model) {
        User user = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        List<Bill> bills = billRepository.findByUserId(user.getId());
        model.addAttribute("bills", bills);
        return "bill-history";
    }

    @GetMapping("/download-pdf/{billId}")
    public ResponseEntity<byte[]> downloadPDF(@PathVariable Long billId) throws Exception {
        Bill bill = billRepository.findById(billId)
                .orElseThrow(() -> new IllegalArgumentException("Bill not found"));

        String suggestions = suggestionsService.generateSuggestions(bill.getUser().getId());
        byte[] pdfContent = pdfReportService.generateBillPDF(bill.getUser(), bill, suggestions);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=Bill_" + bill.getMonthOfYear() + "_" + bill.getYearOfBill() + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfContent);
    }

    @GetMapping("/chart/trend")
    public ResponseEntity<byte[]> getTrendChart(Authentication authentication) throws Exception {
        User user = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        byte[] chart = chartService.generateConsumptionTrendChart(user.getId());

        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_PNG)
                .body(chart);
    }

    @GetMapping("/chart/breakdown/{billId}")
    public ResponseEntity<byte[]> getBillBreakdownChart(@PathVariable Long billId) throws Exception {
        byte[] chart = chartService.generateBillBreakdownChart(billId);

        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_PNG)
                .body(chart);
    }

    @PostMapping("/{billId}/mark-paid")
    public String markBillAsPaid(@PathVariable Long billId) {
        billCalculationService.markBillAsPaid(billId);
        return "redirect:/bills/history";
    }
}
