package com.example.identityservice.Controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import com.example.identityservice.Service.UserService;
import com.example.identityservice.dto.request.ApiResponse;
import com.example.identityservice.dto.request.UserCreationRequest;
import com.example.identityservice.dto.request.UserUpdateRequest;
import com.example.identityservice.dto.response.UserResponse;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;

// cho front end lấy dữ liệu từ port này (port frontend "http://localhost:5173")
@Slf4j
@CrossOrigin(origins = "http://localhost:5173")
// controller chỉ dc gọi tới service
@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequestMapping("/users") // khai báo ở đây thì không cần khai báo mấy chổ post get ... nửa
public class UserController {
  UserService userService;

  @PostMapping()
  ApiResponse<UserResponse> createUser(
      @RequestBody @Valid UserCreationRequest request) { // @Valid khai báo để tuân theo
    // những cái rule đã khai báo validation ở class UserCreationRequest
    // trả về ApiResponse chuẩn hóa
    log.info("Controller : create user");
    return ApiResponse.<UserResponse>builder().result(userService.createRequest(request)).build();
    // trả về ApiResponse
    // code
    // message
    // result
  }

  @GetMapping()
  ApiResponse<List<UserResponse>> getUsers() {
    var authentication = SecurityContextHolder.getContext().getAuthentication();
    log.info("username : {}", authentication.getName());
    authentication
        .getAuthorities()
        .forEach(grantedAuthority -> log.info(grantedAuthority.getAuthority()));

    return ApiResponse.<List<UserResponse>>builder().result(userService.getAllUsers()).build();
  }

  //    List<User> getAllUsers() {
  //        return userService.getAllUsers();
  //    }
  @GetMapping("/{userId}")
  // truyền biến userId vào
  ApiResponse<UserResponse> getUser(@PathVariable("userId") String userId) {
    return ApiResponse.<UserResponse>builder().result(userService.getUserById(userId)).build();
  }

  // laays thoong tin chinh minh
  @GetMapping("/myInfo")
  // truyền biến userId vào
  ApiResponse<UserResponse> getMyInfo() {
    return ApiResponse.<UserResponse>builder().result(userService.getMyInfo()).build();
  }

  @PutMapping("/{userId}")
  ApiResponse<UserResponse> updateUser(
      @RequestBody UserUpdateRequest request, @PathVariable("userId") String userId) {
    return ApiResponse.<UserResponse>builder()
        .result(userService.updateUser(userId, request))
        .build();
  }

  @DeleteMapping("/{userId}")
  ApiResponse<String> deleteUser(@PathVariable("userId") String userId) {
    return ApiResponse.<String>builder().result("user has been deleted").build();
  }
}
