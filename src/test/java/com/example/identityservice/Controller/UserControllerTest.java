package com.example.identityservice.Controller;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import com.example.identityservice.Service.UserService;
import com.example.identityservice.dto.request.UserCreationRequest;
import com.example.identityservice.dto.response.UserResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.extern.slf4j.Slf4j;

// unitest phai chay duoc bat cu moi truong nao ma khong phu thuoc vao depencency, chay khong phu
// thuoc vao service nao
// phai co Isolation : chay duoc bat cu dau
// khi chay test phai connect toi service khac ma service do khong phu thuoc vao ben ngoai nhu
// service mysql config trong file yaml
// su dung H2 database de chay cho test
@SpringBootTest
@Slf4j
@AutoConfigureMockMvc
@TestPropertySource("/test.properties")
public class UserControllerTest {

  @Autowired private MockMvc mockMvc;

  @MockitoBean private UserService userService;

  private UserCreationRequest request;
  private UserResponse userResponse;
  private LocalDate dob;

  // annotation nay giup method nay chay truoc khi cac method kia chay
  @BeforeEach
  void initData() {
    dob = LocalDate.of(2000, 1, 1);
    request =
        UserCreationRequest.builder()
            .username("join")
            .password("12345678")
            .firstname("Join")
            .lastname("Doe")
            .dob(dob)
            .build();
    userResponse =
        UserResponse.builder()
            .id("e64c8838b365")
            .username("join")
            .firstname("Join")
            .lastname("Doe")
            .dob(dob)
            .build();
  }

  @Test
  // test success create user
  void createUser_validRequest_success() throws Exception {
    // GIVEN
    ObjectMapper objectMapper = new ObjectMapper();
    // handle localdate -> string
    objectMapper.registerModule(new JavaTimeModule());
    String content = objectMapper.writeValueAsString(request);
    // giup khong chay vao ham createUser cua service
    Mockito.when(userService.createRequest(ArgumentMatchers.any())).thenReturn(userResponse);
    // WHEN , THEN
    mockMvc
        .perform(
            MockMvcRequestBuilders.post("/users")
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .content(content))
        // expect status code and code defined
        .andExpect(MockMvcResultMatchers.status().isOk())
        .andExpect(MockMvcResultMatchers.jsonPath("code").value(0))
        .andExpect(MockMvcResultMatchers.jsonPath("result.id").value("e64c8838b365"));
  }

  @Test
  // test success create user
  void createUser_usernameInvalid_fail() throws Exception {
    // GIVEN
    request.setUsername("jo");
    ObjectMapper objectMapper = new ObjectMapper();
    // handle localdate -> string
    objectMapper.registerModule(new JavaTimeModule());
    String content = objectMapper.writeValueAsString(request);

    // WHEN , THEN
    mockMvc
        .perform(
            MockMvcRequestBuilders.post("/users")
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .content(content))
        // expect status code and code defined
        .andExpect(MockMvcResultMatchers.status().isBadRequest())
        .andExpect(MockMvcResultMatchers.jsonPath("code").value(1003))
        .andExpect(
            MockMvcResultMatchers.jsonPath("message")
                .value("Username must be at least 3 characters"));
  }
}
