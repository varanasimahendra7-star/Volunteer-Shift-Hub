package edu.sst.volunteershifthub.dto;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ValidPatchValidator.class)
public @interface ValidPatch {

    String message() default "Explicit null is not allowed in PATCH requests";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
