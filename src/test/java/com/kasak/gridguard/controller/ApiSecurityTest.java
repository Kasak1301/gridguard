package com.kasak.gridguard.controller;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ApiSecurityTest {

    private static final String PASSWORD = "Password123";

    @Autowired
    private MockMvc mvc;

    // ---------- helpers ----------

    private String newEmail() {
        return "user-" + UUID.randomUUID() + "@example.com";
    }

    private String credentials(String email, String password) {
        return "{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}";
    }

    private void register(String email) throws Exception {
        mvc.perform(post("/auth/register").contentType(APPLICATION_JSON)
                        .content(credentials(email, PASSWORD)))
                .andExpect(status().isCreated());
    }

    private String login(String email) throws Exception {
        MvcResult res = mvc.perform(post("/auth/login").contentType(APPLICATION_JSON)
                        .content(credentials(email, PASSWORD)))
                .andExpect(status().isOk())
                .andReturn();
        return JsonPath.read(res.getResponse().getContentAsString(), "$.accessToken");
    }

    private String registerAndLogin() throws Exception {
        String email = newEmail();
        register(email);
        return login(email);
    }

    private long createMachine(String token) throws Exception {
        MvcResult res = mvc.perform(post("/machines")
                        .header("Authorization", "Bearer " + token)
                        .contentType(APPLICATION_JSON)
                        .content("{\"name\":\"Motor 1\",\"type\":\"motor\",\"location\":\"Plant A\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        Number id = JsonPath.read(res.getResponse().getContentAsString(), "$.id");
        return id.longValue();
    }

    private void postReading(String token, long machineId, double vibration, double temperature)
            throws Exception {
        mvc.perform(post("/machines/" + machineId + "/readings")
                        .header("Authorization", "Bearer " + token)
                        .contentType(APPLICATION_JSON)
                        .content("{\"vibration\":" + vibration + ",\"current\":20,\"temperature\":"
                                + temperature + "}"))
                .andExpect(status().isCreated());
    }

    // ---------- registration ----------

    @Test
    void registerReturns201() throws Exception {
        String email = newEmail();
        mvc.perform(post("/auth/register").contentType(APPLICATION_JSON)
                        .content(credentials(email, PASSWORD)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value(email));
    }

    @Test
    void registeringSameEmailTwiceReturns409() throws Exception {
        String email = newEmail();
        register(email);
        mvc.perform(post("/auth/register").contentType(APPLICATION_JSON)
                        .content(credentials(email, PASSWORD)))
                .andExpect(status().isConflict());
    }

    @Test
    void registerWithShortPasswordReturns400() throws Exception {
        mvc.perform(post("/auth/register").contentType(APPLICATION_JSON)
                        .content(credentials(newEmail(), "short")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void registerWithInvalidEmailReturns400() throws Exception {
        mvc.perform(post("/auth/register").contentType(APPLICATION_JSON)
                        .content(credentials("not-an-email", PASSWORD)))
                .andExpect(status().isBadRequest());
    }

    // ---------- login ----------

    @Test
    void loginReturnsAccessToken() throws Exception {
        String email = newEmail();
        register(email);
        mvc.perform(post("/auth/login").contentType(APPLICATION_JSON)
                        .content(credentials(email, PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty());
    }

    @Test
    void loginWithWrongPasswordReturns401() throws Exception {
        String email = newEmail();
        register(email);
        mvc.perform(post("/auth/login").contentType(APPLICATION_JSON)
                        .content(credentials(email, "WrongPassword1")))
                .andExpect(status().isUnauthorized());
    }

    // ---------- protected endpoints ----------

    @Test
    void machinesWithoutTokenReturns401() throws Exception {
        mvc.perform(get("/machines")).andExpect(status().isUnauthorized());
    }

    @Test
    void machinesWithGarbageTokenReturns401() throws Exception {
        mvc.perform(get("/machines").header("Authorization", "Bearer not.a.real.token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void machinesWithValidTokenReturns200() throws Exception {
        String token = registerAndLogin();
        mvc.perform(get("/machines").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void createMachineWithInvalidTypeReturns400() throws Exception {
        String token = registerAndLogin();
        mvc.perform(post("/machines")
                        .header("Authorization", "Bearer " + token)
                        .contentType(APPLICATION_JSON)
                        .content("{\"name\":\"Motor 1\",\"type\":\"pump\",\"location\":\"Plant A\"}"))
                .andExpect(status().isBadRequest());
    }

    // ---------- end-to-end alert flow ----------

    @Test
    void criticalReadingProducesTwoCriticalAlerts() throws Exception {
        String token = registerAndLogin();
        long machineId = createMachine(token);
        postReading(token, machineId, 8.0, 95.0);

        mvc.perform(get("/machines/" + machineId + "/alerts")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].severity").value("CRITICAL"))
                .andExpect(jsonPath("$[1].severity").value("CRITICAL"));
    }

    @Test
    void normalReadingProducesNoAlerts() throws Exception {
        String token = registerAndLogin();
        long machineId = createMachine(token);
        postReading(token, machineId, 1.0, 60.0);

        mvc.perform(get("/machines/" + machineId + "/alerts")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    // ---------- authorization: users can't touch each other's machines ----------

    @Test
    void userCannotSeeOrUseAnotherUsersMachine() throws Exception {
        String tokenA = registerAndLogin();
        String tokenB = registerAndLogin();

        long machineOfA = createMachine(tokenA);
        postReading(tokenA, machineOfA, 8.0, 95.0);

        // B's machine list does not contain A's machine
        mvc.perform(get("/machines").header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        // B cannot read A's alerts
        mvc.perform(get("/machines/" + machineOfA + "/alerts")
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isNotFound());

        // B cannot read A's readings
        mvc.perform(get("/machines/" + machineOfA + "/readings")
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isNotFound());

        // B cannot post readings to A's machine
        mvc.perform(post("/machines/" + machineOfA + "/readings")
                        .header("Authorization", "Bearer " + tokenB)
                        .contentType(APPLICATION_JSON)
                        .content("{\"vibration\":1,\"current\":1,\"temperature\":20}"))
                .andExpect(status().isNotFound());

        // A still sees their own alerts
        mvc.perform(get("/machines/" + machineOfA + "/alerts")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }
}