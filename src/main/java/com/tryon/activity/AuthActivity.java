package com.tryon.activity;

import com.tryon.activity.model.RegisterRequest;
import com.tryon.activity.mapper.UserActivityMapper;
import com.tryon.component.UserComponent;
import com.tryon.component.model.UserModel;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Activity — AuthActivity
 */
@Controller
@RequiredArgsConstructor
public class AuthActivity {

    private final UserComponent userComponent;
    private final UserActivityMapper mapper;

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("registerRequest", new RegisterRequest());
        return "auth/register";
    }

    @PostMapping("/register")
    public String registerSubmit(@Valid @ModelAttribute("registerRequest") RegisterRequest req,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "auth/register";
        }
        try {
            UserModel userModel = mapper.toUserModel(req);
            userComponent.registerUser(userModel);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Registration successful! Please check your email to verify your account.");
            return "redirect:/login";
        } catch (IllegalArgumentException e) {
            bindingResult.rejectValue("email", "error.user", e.getMessage());
            return "auth/register";
        }
    }

    @GetMapping("/auth/verify")
    public String verifyEmail(@RequestParam String token, RedirectAttributes redirectAttributes) {
        try {
            String message = userComponent.verifyEmail(token);
            redirectAttributes.addFlashAttribute("successMessage", message);
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/login";
    }
}
