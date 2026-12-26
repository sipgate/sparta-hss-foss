package com.sipgate.sparta.hss;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

/// Boots against the shipped `application.yaml` and verifies its actuator exposure: Prometheus
/// metrics and health are served, the raw Micrometer `/metrics` endpoint is not.
@SpringBootTest(properties = {
    "spring.config.location=file:src/main/resources/application.yaml",
    "sipgate.profileDir=src/test/resources/imsiProfiles",
    "sipgate.access-policy=allow-all",
    "sipgate.ims.userProfile.path=src/test/resources/user-profile.xml",
    "sipgate.diameter.origin-host=hss.test.example.org",
    "sipgate.diameter.origin-realm=test.example.org",
    "sipgate.diameter.peers[0].host=localhost",
    "sipgate.diameter.peers[0].port=3868",
    "spring.datasource.url=jdbc:h2:mem:actuator-exposure;DB_CLOSE_ON_EXIT=FALSE;MODE=LEGACY;IGNORECASE=TRUE",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.jpa.hibernate.ddl-auto=create",
    "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
})
class ActuatorExposureTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void prometheusEndpointIsExposed() throws Exception {
        mvc.perform(get("/prometheus"))
            .andExpect(status().isOk());
    }

    @Test
    void metricsEndpointIsNotExposed() throws Exception {
        mvc.perform(get("/metrics"))
            .andExpect(status().isNotFound());
    }

    @Test
    void healthEndpointIsStillExposed() throws Exception {
        mvc.perform(get("/health/live"))
            .andExpect(status().isOk());
    }
}
