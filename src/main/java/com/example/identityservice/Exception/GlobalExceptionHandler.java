package com.example.identityservice.Exception;

import java.util.Map;
import java.util.Objects;

import jakarta.validation.ConstraintViolation;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import com.example.identityservice.dto.request.ApiResponse;
import lombok.extern.slf4j.Slf4j;

// class quản lí exception tập trung

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {
  private static final String MIN_ATTRIBUTE = "min";
  private static final String MAX_ATTRIBUTE = "max";

  // exception unknown
  @ExceptionHandler(value = RuntimeException.class)
  ResponseEntity<ApiResponse> HandlingRuntimeException(RuntimeException exception) {
    ApiResponse apiResponse = new ApiResponse();
    apiResponse.setCode(ErrorCode.UNCATEGORIZED_EXCEPTION.getCode());
    apiResponse.setMessage(ErrorCode.UNCATEGORIZED_EXCEPTION.getMessage());
    return ResponseEntity.badRequest().body(apiResponse);
  }

  @ExceptionHandler(value = AppException.class)
  ResponseEntity<ApiResponse> HandlingAppException(AppException exception) {
    // xử lí cho từng exception cụ thể
    ErrorCode errorCode = exception.getErrorCode();
    ApiResponse apiResponse = new ApiResponse();
    apiResponse.setCode(errorCode.getCode());
    apiResponse.setMessage(errorCode.getMessage());
    return ResponseEntity.status(errorCode.getStatusCode()).body(apiResponse);
    // .body(exception.getMessage()) trả về message khai báo bên service
    // nên tách ra ví dụ UserNotFoundRuntionException để dễ quản lí
  }

  @ExceptionHandler(value = AccessDeniedException.class)
  ResponseEntity<ApiResponse> HandlingAccessDeniedException(AccessDeniedException exception) {
    ErrorCode errorCode = ErrorCode.UNAUTHORIZED;
    return ResponseEntity.status(errorCode.getStatusCode())
        .body(
            ApiResponse.builder()
                .code(errorCode.getCode())
                .message(errorCode.getMessage())
                .build());
  }

  @ExceptionHandler(value = MethodArgumentNotValidException.class)
  ResponseEntity<ApiResponse> HandlingMethodArgumentNotValidException(
      MethodArgumentNotValidException exception) {
    String enumKey = exception.getFieldError().getDefaultMessage();
    //
    ErrorCode errorCode = ErrorCode.INVALID_KEY;
    Map<String, Object> attributes = null;
    try {
      errorCode = ErrorCode.valueOf(enumKey);
      // unwrap attributes lay dc attribute cua error cac param truyen trong annotation validate
      var constraintsValidation =
          exception.getBindingResult().getAllErrors().getFirst().unwrap(ConstraintViolation.class);
      attributes = constraintsValidation.getConstraintDescriptor().getAttributes();
      log.info(attributes.toString());
    } catch (IllegalArgumentException e) {

    }
    ApiResponse apiResponse = new ApiResponse();
    apiResponse.setCode(errorCode.getCode());
    apiResponse.setMessage(
        Objects.nonNull(attributes)
            ? mapAttribute(errorCode.getMessage(), attributes)
            : errorCode.getMessage());
    return ResponseEntity.badRequest().body(apiResponse);

    // trả về ResponseEntity String
    // xử lí chung cho runtimeexception
    // .body(exception.getMessage()) trả về message khai báo bên service
    // nên tách ra ví dụ UserNotFoundRuntionException để dễ quản lí
  }

  private String mapAttribute(String message, Map<String, Object> attributes) {
    String minValue = String.valueOf(attributes.get(MIN_ATTRIBUTE));
    String maxValue = String.valueOf(attributes.get(MAX_ATTRIBUTE));
    message = message.replace("{" + MIN_ATTRIBUTE + "}", minValue);
    message = message.replace("{" + MAX_ATTRIBUTE + "}", maxValue);
    return message;
  }
}
