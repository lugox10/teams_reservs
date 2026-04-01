package com.lugo.teams.reservs.infrastructure.web.owner;

import com.lugo.teams.reservs.application.dto.owner.OwnerRequestDTO;
import com.lugo.teams.reservs.application.service.OwnerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/owners")
@RequiredArgsConstructor
@Slf4j
public class OwnerRegistrationController {

    private final OwnerService ownerService;

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("ownerRequest", new OwnerRequestDTO());
        return "dashboard/owner/owner-register";
    }

    @PostMapping("/register")
    public String registerOwner(@Valid @ModelAttribute("ownerRequest") OwnerRequestDTO dto,
                                BindingResult result,
                                RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "dashboard/owner/owner-register";
        }
        try {
            var created = ownerService.createOwnerWithUser(dto);
            log.info("Nuevo owner registrado: {}", created.getEmail());
            redirectAttributes.addFlashAttribute("success", "¡Cuenta de owner creada! Ahora puedes iniciar sesión.");
            return "redirect:/teams-reservs/login";
        } catch (Exception e) {
            log.error("Error registrando owner", e);
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/owners/register";
        }
    }
}