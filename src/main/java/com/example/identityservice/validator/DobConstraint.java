package com.example.identityservice.validator;

import java.lang.annotation.*;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

// này là muốn validate ở chổ nào vd này muốn validate ở field dob nên để field còn muốn method thì
// ghi method vào target
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
// nhớ khai báo validator class cho nó
@Constraint(validatedBy = {DobValidator.class})
// validate bằng custom annotation
public @interface DobConstraint {
  String message() default "invalid date of birth";

  //  validate treen 18 age
  int min();

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};
}
