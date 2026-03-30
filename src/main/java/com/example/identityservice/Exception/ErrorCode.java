package com.example.identityservice.Exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

import lombok.Getter;

@Getter
public enum ErrorCode {
  UNCATEGORIZED_EXCEPTION(9999, "Uncategorized error", HttpStatus.INTERNAL_SERVER_ERROR),
  INVALID_KEY(1001, "Invalid message key", HttpStatus.BAD_REQUEST),
  USER_EXISTED(1002, "User already existed", HttpStatus.BAD_REQUEST),
  USERNAME_INVALID(1003, "Username must be at least {min} characters", HttpStatus.BAD_REQUEST),
  PASSWORD_INVALID(
      1004, "Password must be at least {min} and max {max} characters", HttpStatus.BAD_REQUEST),
  //    USER_NOT_FOUND(1005, "User not found",HttpStatus.NOT_FOUND),
  USER_NOT_EXISTED(1006, "User not existed", HttpStatus.NOT_FOUND),
  //    này là lỗi unauthenticated 401
  UNAUTHENTICATED(1007, "Unauthenticated", HttpStatus.UNAUTHORIZED),
  // này là không có quyền truy cập lỗi 403
  UNAUTHORIZED(1008, "you do not have permission", HttpStatus.FORBIDDEN),
  INVALID_DOB(1009, "your age must be at least {min}", HttpStatus.BAD_REQUEST);

  ErrorCode(int code, String message, HttpStatusCode statusCode) {
    this.code = code;
    this.message = message;
    this.statusCode = statusCode;
  }

  private int code;
  private String message;
  private HttpStatusCode statusCode;
}
