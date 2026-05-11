package org.example.busticketpro.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.busticketpro.dto.ProfileDTO;
import org.example.busticketpro.service.ProfileService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/profile")
public class ProfileController {

    private final ProfileService profileService;

    @GetMapping
    public String showProfile(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("currentUserId");

        if (userId == null) {
            return "redirect:/auth/login";
        }

        ProfileDTO profileDTO = profileService.getProfile(userId);
        model.addAttribute("profileDTO", profileDTO);
        model.addAttribute("backUrl", getHomeUrlByRole(session));

        return "profile/form";
    }

    @PostMapping("/update")
    public String updateProfile(
            @Valid @ModelAttribute ProfileDTO profileDTO,
            BindingResult bindingResult,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        Long userId = (Long) session.getAttribute("currentUserId");

        if (userId == null) {
            return "redirect:/auth/login";
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("backUrl", getHomeUrlByRole(session));
            return "profile/form";
        }

        profileService.updateProfile(userId, profileDTO);

        redirectAttributes.addFlashAttribute("success", "Cập nhật hồ sơ thành công");

        return "redirect:" + getHomeUrlByRole(session);
    }

    private String getHomeUrlByRole(HttpSession session) {
        String role = (String) session.getAttribute("currentRole");

        if ("ADMIN".equals(role)) {
            return "/admin";
        }

        if ("STAFF".equals(role)) {
            return "/staff";
        }

        return "/booking";
    }
}