package com.example.identityservice.dto.request;

import java.time.LocalDate;

import jakarta.validation.constraints.Size;

import com.example.identityservice.validator.DobConstraint;
import lombok.*;
import lombok.experimental.FieldDefaults;

//
// @Getter
// @Setter
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
// setdefaults for field is private
@FieldDefaults(level = AccessLevel.PRIVATE)

// giúp khởi tạo đối tượng khng cần new
public class UserCreationRequest {
  @Size(min = 3, message = "USERNAME_INVALID") // truyền cho key cho error theo string
  String username;

  // validation cho password ít nhất 8 kí tự
  @Size(min = 8, max = 10, message = "PASSWORD_INVALID")
  String password;

  String firstname;
  String lastname;

  @DobConstraint(min = 18, message = "INVALID_DOB")
  LocalDate dob;
}
