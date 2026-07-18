package com.tryon.activity;

import com.tryon.activity.model.GarmentResponse;
import com.tryon.activity.model.UserResponse;
import com.tryon.activity.mapper.GarmentActivityMapper;
import com.tryon.activity.mapper.UserActivityMapper;
import com.tryon.component.GarmentComponent;
import com.tryon.component.UserComponent;
import com.tryon.component.model.GarmentModel;
import com.tryon.component.model.UserModel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;
import java.util.List;

/**
 * Activity — DashboardActivity
 */
@Controller
@RequiredArgsConstructor
public class DashboardActivity {

    private final UserComponent userComponent;
    private final GarmentComponent garmentComponent;

    private final UserActivityMapper userMapper;
    private final GarmentActivityMapper garmentMapper;

    @GetMapping("/")
    public String home(Principal principal) {
        return principal != null ? "redirect:/dashboard" : "redirect:/login";
    }

    @GetMapping("/dashboard")
    public String dashboard(Principal principal, Model model) {
        UserModel user = userComponent.findByEmail(principal.getName());
        if (user == null) {
            return "redirect:/login";
        }

        List<GarmentModel> garments = garmentComponent.findByUserId(user.getId());

        UserResponse userResponse = userMapper.toUserResponse(user);
        List<GarmentResponse> garmentResponses = garmentMapper.toGarmentResponseList(garments);

        model.addAttribute("user", userResponse);
        model.addAttribute("garments", garmentResponses);
        return "dashboard/index";
    }
}
