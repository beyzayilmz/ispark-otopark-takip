package com.beyza.otopark.controller;

import com.beyza.otopark.dto.PlanForm;
import com.beyza.otopark.service.SubscriptionPlanService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/plans")
public class AdminPlanController {

    private final SubscriptionPlanService planService;

    public AdminPlanController(SubscriptionPlanService planService) {
        this.planService = planService;
    }

    // READ
    @GetMapping
    public String list(Model model) {
        model.addAttribute("plans", planService.findAll());
        return "admin/plans/list";
    }

    // CREATE: boş form
    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("plan", new PlanForm());
        model.addAttribute("pageTitle", "Yeni Paket");
        return "admin/plans/form";
    }

    // CREATE: kaydet
    @PostMapping
    public String create(@Valid @ModelAttribute("plan") PlanForm form, BindingResult result,
                         Model model, RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                planService.create(form);
                redirect.addFlashAttribute("success", "Paket eklendi: " + form.getName());
                return "redirect:/admin/plans";
            } catch (IllegalArgumentException ex) {
                result.rejectValue("name", "duplicate", ex.getMessage());
            }
        }
        model.addAttribute("pageTitle", "Yeni Paket");
        return "admin/plans/form";
    }

    // UPDATE: dolu form
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("plan", planService.getForm(id));
        model.addAttribute("planId", id);
        model.addAttribute("pageTitle", "Paketi Düzenle");
        return "admin/plans/form";
    }

    // UPDATE: kaydet
    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("plan") PlanForm form,
                         BindingResult result, Model model, RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                planService.update(id, form);
                redirect.addFlashAttribute("success", "Paket güncellendi: " + form.getName());
                return "redirect:/admin/plans";
            } catch (IllegalArgumentException ex) {
                result.rejectValue("name", "duplicate", ex.getMessage());
            }
        }
        model.addAttribute("planId", id);
        model.addAttribute("pageTitle", "Paketi Düzenle");
        return "admin/plans/form";
    }

    // DELETE
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            planService.delete(id);
            redirect.addFlashAttribute("success", "Paket silindi.");
        } catch (IllegalStateException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/plans";
    }
}