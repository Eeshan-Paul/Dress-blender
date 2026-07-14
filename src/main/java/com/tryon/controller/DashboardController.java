package com.tryon.controller;

import com.tryon.entity.AppUser;
import com.tryon.entity.Garment;
import com.tryon.repository.GarmentRepository;
import com.tryon.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final UserService userService;
    private final GarmentRepository garmentRepository;

    @GetMapping("/")
    public String home(Principal principal) {
        if (principal != null) {
            return "redirect:/dashboard";
        }
        return "redirect:/login";
    }

    @GetMapping("/dashboard")
    public String dashboard(Principal principal, Model model) {
        AppUser user = userService.findByEmail(principal.getName());
        if (user == null) {
            return "redirect:/login";
        }

        List<Garment> garments = garmentRepository.findByUserIdOrderByUploadedAtDesc(user.getId());

        model.addAttribute("user", user);
        model.addAttribute("garments", garments);

        return "dashboard/index";
    }
}
