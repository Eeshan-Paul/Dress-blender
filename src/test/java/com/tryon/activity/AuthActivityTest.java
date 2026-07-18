package com.tryon.activity;

import com.tryon.activity.mapper.UserActivityMapper;
import com.tryon.component.UserComponent;
import com.tryon.component.model.UserModel;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthActivity.class)
@AutoConfigureMockMvc(addFilters = false) // Ignore security for pure controller tests
class AuthActivityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserComponent userComponent;

    @MockBean
    private UserActivityMapper mapper;

    @Test
    void shouldReturnRegisterForm() throws Exception {
        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/register"))
                .andExpect(model().attributeExists("registerRequest"));
    }

    @Test
    void shouldSubmitRegistrationSuccessfully() throws Exception {
        Mockito.when(mapper.toUserModel(any())).thenReturn(UserModel.builder().build());

        mockMvc.perform(post("/register")
                .with(csrf())
                .param("fullName", "John Doe")
                .param("email", "john@example.com")
                .param("password", "secret123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"))
                .andExpect(flash().attributeExists("successMessage"));
    }

    @Test
    void shouldFailRegistrationOnValidationError() throws Exception {
        // Submitting with empty data should trigger @Valid errors
        mockMvc.perform(post("/register")
                .with(csrf())
                .param("fullName", "")
                .param("email", "not-an-email")
                .param("password", "short"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/register"))
                .andExpect(model().hasErrors());
    }

    @Test
    void shouldHandleEmailVerification() throws Exception {
        Mockito.when(userComponent.verifyEmail("valid-token"))
                .thenReturn("Email verified successfully! You can now log in.");

        mockMvc.perform(get("/auth/verify").param("token", "valid-token"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"))
                .andExpect(flash().attributeExists("successMessage"));
    }
}
