package com.example.identityservice.Service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.example.identityservice.Exception.AppException;
import com.example.identityservice.dto.request.UserCreationRequest;
import com.example.identityservice.dto.response.UserResponse;
import com.example.identityservice.entity.User;
import com.example.identityservice.repository.UserRepository;

@SpringBootTest
@TestPropertySource("/test.properties")
public class UserServiceTest {
  @Autowired private UserService userService;

  @MockitoBean private UserRepository userRepository;

  private UserCreationRequest request;
  private UserResponse userResponse;
  private User user;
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
    user =
        User.builder()
            .id("e64c8838b365")
            .username("join")
            .firstname("Join")
            .lastname("Doe")
            .dob(dob)
            .build();
  }

  @Test
  void createUser_validRequest_success() {
    // GIVEN
    when(userRepository.existsByUsername(anyString())).thenReturn(false);
    when(userRepository.save(any())).thenReturn(user);

    // WHEN
    var response = userService.createRequest(request);

    // THEN
    Assertions.assertThat(response.getId()).isEqualTo("e64c8838b365");
    Assertions.assertThat(response.getUsername()).isEqualTo("join");
  }

  @Test
  void createUser_userExists_fail() {
    // GIVEN
    when(userRepository.existsByUsername(anyString())).thenReturn(true);

    // WHEN
    // assertThrows nhan 2 params
    var exception = assertThrows(AppException.class, () -> userService.createRequest(request));
    Assertions.assertThat(exception.getErrorCode().getCode()).isEqualTo(1002);
    Assertions.assertThat(exception.getMessage()).isEqualTo("User already existed");
  }

  @Test
  // mock user cua spring security
  @WithMockUser(username = "join")
  void getMyInfo_valid_success() {
    when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(user));

    var response = userService.getMyInfo();

    Assertions.assertThat(response.getUsername()).isEqualTo("join");
    Assertions.assertThat(response.getId()).isEqualTo("e64c8838b365");
  }

  @Test
  // mock user cua spring security
  @WithMockUser(username = "join")
  void getMyInfo_userNotFound_error() {
    when(userRepository.findByUsername(anyString())).thenReturn(Optional.ofNullable(null));

    var exception = assertThrows(AppException.class, () -> userService.getMyInfo());

    Assertions.assertThat(exception.getErrorCode().getCode()).isEqualTo(1006);
  }
}
