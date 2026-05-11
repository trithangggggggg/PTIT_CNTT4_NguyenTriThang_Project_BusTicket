package org.example.busticketpro.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home(HttpSession session) {
        String role = (String) session.getAttribute("currentRole");

        if (role == null) {
            return "redirect:/auth/login";
        }

        if ("ADMIN".equals(role)) {
            return "redirect:/admin/home";
        }

        if ("STAFF".equals(role)) {
            return "redirect:/staff/home";
        }

        return "redirect:/booking/";
    }
}