package edu.sst.campusequipmentlending.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.List;

public class ValidPatchNullsValidator implements ConstraintValidator<ValidPatchNulls, ValidPatchNulls.PatchNullCheckable> {

    @Override
    public boolean isValid(ValidPatchNulls.PatchNullCheckable value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        List<String> nullFields = value.findExplicitNullFields();
        if (nullFields.isEmpty()) {
            return true;
        }
        context.disableDefaultConstraintViolation();
        for (String field : nullFields) {
            context.buildConstraintViolationWithTemplate(field + " must not be null")
                    .addPropertyNode(field)
                    .addConstraintViolation();
        }
        return false;
    }
}
