package com.donkan.sisvetclinic.modules.notification;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.donkan.sisvetclinic.security.AuthenticatedUser;
import com.donkan.sisvetclinic.security.JwtTokenService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
class SisvetNotificationApplicationTests {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private JwtTokenService jwtTokenService;

    @Test
    void enforcesStatelessJwtAndHandlesNotificationValidation() throws Exception {
        MockMvc mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        mockMvc.perform(get("/api/notifications/health"))
                .andExpect(status().isUnauthorized());

        String token = jwtTokenService.generateToken(
                new AuthenticatedUser(0L, "SISVET Internal", "sisvet-core", "ADMINISTRADOR")
        );

        mockMvc.perform(get("/api/notifications/health")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.service").value("sisvet-ms-notification"))
                .andExpect(jsonPath("$.status").value("UP"));

        mockMvc.perform(post("/api/notifications/send")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"recipientId\":0,\"subject\":\"\",\"message\":\"\",\"channel\":\"EMAIL\",\"idempotencyKey\":\"\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false));
    }
}
