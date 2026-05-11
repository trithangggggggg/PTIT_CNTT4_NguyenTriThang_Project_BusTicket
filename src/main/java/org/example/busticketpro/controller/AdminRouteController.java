package org.example.busticketpro.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.busticketpro.dto.RouteDTO;
import org.example.busticketpro.repository.LocationRepository;
import org.example.busticketpro.service.RouteService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/routes")
public class AdminRouteController {

    private final RouteService routeService;
    private final LocationRepository locationRepository;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("routes", routeService.findAll());
        return "admin/route/list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("routeDTO", new RouteDTO());
        model.addAttribute("locations", locationRepository.findAll());
        return "admin/route/form";
    }

    @PostMapping("/save")
    public String save(
            @Valid @ModelAttribute("routeDTO") RouteDTO routeDTO,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("locations", locationRepository.findAll());
            return "admin/route/form";
        }

        try {
            routeService.save(routeDTO);
            redirectAttributes.addFlashAttribute("success", "Lưu tuyến đường thành công");
            return "redirect:/admin/routes";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("locations", locationRepository.findAll());
            return "admin/route/form";
        }
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        try {
            RouteDTO routeDTO = routeService.findById(id);
            // Check if route is system generated
            if (routeService.isSystemGenerated(id)) {
                redirectAttributes.addFlashAttribute("error", "Không thể sửa tuyến đường hệ thống");
                return "redirect:/admin/routes";
            }
            model.addAttribute("routeDTO", routeDTO);
            model.addAttribute("locations", locationRepository.findAll());
            return "admin/route/form";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/routes";
        }
    }

    @GetMapping("/delete/{id}")
    public String delete(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes
    ) {
        try {
            // Check if route is system generated
            if (routeService.isSystemGenerated(id)) {
                redirectAttributes.addFlashAttribute("error", "Không thể xóa tuyến đường hệ thống");
                return "redirect:/admin/routes";
            }
            routeService.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Xóa tuyến đường thành công");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/admin/routes";
    }
}