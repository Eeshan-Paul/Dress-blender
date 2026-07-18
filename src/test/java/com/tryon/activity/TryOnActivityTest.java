package com.tryon.activity;

import com.tryon.activity.mapper.TryOnActivityMapper;
import com.tryon.activity.model.JobStatusResponse;
import com.tryon.component.TryOnComponent;
import com.tryon.component.UserComponent;
import com.tryon.component.model.JobStatus;
import com.tryon.component.model.TryOnJobModel;
import com.tryon.component.model.UserModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;
import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TryOnActivity.class)
@AutoConfigureMockMvc
class TryOnActivityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TryOnComponent tryOnComponent;

    @MockBean
    private UserComponent userComponent;

    @MockBean
    private TryOnActivityMapper mapper;

    private UserModel mockUser;

    @BeforeEach
    void setUp() {
        mockUser = UserModel.builder()
                .id(1L)
                .email("test@example.com")
                .profileDriveId("drive-123")
                .driveFolderId("folder-123")
                .build();
    }

    @Test
    @WithMockUser(username = "test@example.com")
    void shouldSubmitTryOnJobSuccessfully() throws Exception {
        Mockito.when(userComponent.findByEmail("test@example.com")).thenReturn(mockUser);

        TryOnJobModel mockJob = TryOnJobModel.builder()
                .jobId("job-123")
                .status(JobStatus.PENDING)
                .build();

        Mockito.when(tryOnComponent.getOrCreateJob(1L, 99L, "drive-123")).thenReturn(mockJob);

        mockMvc.perform(post("/tryon/submit")
                .with(csrf())
                .param("garmentId", "99"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tryon/result/job-123"));

        Mockito.verify(tryOnComponent).processJob("job-123", "test@example.com", "folder-123");
    }

    @Test
    @WithMockUser(username = "test@example.com")
    void shouldRejectTryOnIfNoProfilePicture() throws Exception {
        mockUser.setProfileDriveId(null);
        Mockito.when(userComponent.findByEmail("test@example.com")).thenReturn(mockUser);

        mockMvc.perform(post("/tryon/submit")
                .with(csrf())
                .param("garmentId", "99"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"))
                .andExpect(flash().attributeExists("error"));
    }

    @Test
    @WithMockUser(username = "test@example.com")
    void shouldReturnJobStatusAsJson() throws Exception {
        TryOnJobModel mockJob = TryOnJobModel.builder().jobId("job-123").status(JobStatus.COMPLETED).build();

        Mockito.when(tryOnComponent.findByJobId("job-123")).thenReturn(Optional.of(mockJob));
        Mockito.when(mapper.toJobStatusResponse(mockJob))
                .thenReturn(new JobStatusResponse("COMPLETED", "job-123", "url", "driveId", null));

        mockMvc.perform(get("/tryon/api/status/job-123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.jobId").value("job-123"));
    }
}
