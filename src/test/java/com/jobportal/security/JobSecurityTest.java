
package com.jobportal.security;

import com.jobportal.controller.JobController;
import com.jobportal.service.JobService;
import com.jobportal.service.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@WebMvcTest(JobController.class)
class JobSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtService jwtService;
    @MockitoBean
    private JobService jobService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;


    @Test
    @WithMockUser(username = "seeker@gmail.com", roles = "JOB_SEEKER")
    void jobSeekerCannotCreateJob() throws Exception {

        mockMvc.perform(post("/api/v1/jobs")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                {
                    "title": "Java Developer",
                    "description": "Spring Boot developer",
                    "company": "ABC Technologies",
                    "location": "Chennai",
                    "salary": 50000
                }
                """))
                .andExpect(status().isForbidden());
    }

}



