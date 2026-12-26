package edu.sst.volunteershifthub.dto;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.List;

public class ValidPatchValidator implements ConstraintValidator<ValidPatch, PatchValidatable> {

    @Override
    public boolean isValid(PatchValidatable value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        List<String> nullFields = value.explicitNullFields();
        if (nullFields.isEmpty()) {
            return true;
        }

        context.disableDefaultConstraintViolation();
        for (String field : nullFields) {
            context.buildConstraintViolationWithTemplate(field + " cannot be null")
                    .addPropertyNode(field)
                    .addConstraintViolation();
        }
        return false;
    }
}
