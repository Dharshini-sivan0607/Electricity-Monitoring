package com.electricity.controller;

import com.electricity.entity.Bill;
import com.electricity.entity.User;
import com.electricity.repository.BillRepository;
import com.electricity.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/dashboard")
public class DashboardController {

    private final UserService userService;
    private final BillRepository billRepository;
    private final SuggestionsService suggestionsService;
    private final ChartVisualizationService chartService;

    @GetMapping
    public String dashboard(Authentication authentication, Model model) {
        User user = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        List<Bill> recentBills = billRepository.findTop3ByUserIdOrderByBillDateDesc(user.getId());
        double averageConsumption = suggestionsService.getAverageConsumption(user.getId());
        double currentConsumption = suggestionsService.getCurrentMonthConsumption(user.getId());

        model.addAttribute("user", user);
        model.addAttribute("recentBills", recentBills);
        model.addAttribute("averageConsumption", averageConsumption);
        model.addAttribute("currentConsumption", currentConsumption);
        model.addAttribute("totalBills", billRepository.findByUserId(user.getId()).size());

        return "dashboard";
    }

    @GetMapping("/profile")
    public String profile(Authentication authentication, Model model) {
        User user = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        model.addAttribute("user", user);
        return "profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(Authentication authentication, @ModelAttribute User updatedUser, Model model) {
        try {
            User user = userService.findByUsername(authentication.getName())
                    .orElseThrow(() -> new IllegalArgumentException("User not found"));

            user.setFullName(updatedUser.getFullName());
            user.setPhoneNumber(updatedUser.getPhoneNumber());
            user.setMeterNumber(updatedUser.getMeterNumber());
            
            userService.updateUser(user);
            model.addAttribute("success", "Profile updated successfully!");
            model.addAttribute("user", user);
            
            return "profile";
        } catch (Exception e) {
            model.addAttribute("error", "Failed to update profile: " + e.getMessage());
            return "profile";
        }
    }
}
