package org.example.busticketpro.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.busticketpro.dto.BusDTO;
import org.example.busticketpro.service.BusService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/buses")
public class AdminBusController {

    private final BusService busService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("buses", busService.findAll());
        return "admin/bus/list";
    }

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("busDTO", new BusDTO());
        return "admin/bus/form";
    }

    @PostMapping("/save")
    public String save(
            @Valid @ModelAttribute BusDTO busDTO,
            BindingResult bindingResult,
            Model model
    ) {
        if (bindingResult.hasErrors()) {
            return "admin/bus/form";
        }

        try {
            busService.save(busDTO);
            return "redirect:/admin/buses";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            return "admin/bus/form";
        }
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("busDTO", busService.findById(id));
        return "admin/bus/form";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            busService.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Xóa xe thành công");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/admin/buses";
    }
}