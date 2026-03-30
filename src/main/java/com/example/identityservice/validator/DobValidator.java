package com.example.identityservice.validator;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class DobValidator implements ConstraintValidator<DobConstraint, LocalDate> {

  private int min;

  @Override
  public void initialize(DobConstraint constraintAnnotation) {
    ConstraintValidator.super.initialize(constraintAnnotation);
    // min này là nằm trong annotation  mình đặt ở thuộc tính Dob
    min = constraintAnnotation.min();
  }

  @Override
  public boolean isValid(
      LocalDate localDate, ConstraintValidatorContext constraintValidatorContext) {
    if (Objects.isNull(localDate)) return true;
    // check số năm giữa localDate nhập vào vs thời gian hiện tại
    long years = ChronoUnit.YEARS.between(localDate, LocalDate.now());

    return years >= min;
  }
}
