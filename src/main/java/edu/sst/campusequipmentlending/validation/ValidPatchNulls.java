package edu.sst.campusequipmentlending.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;
import java.util.List;

@Documented
@Constraint(validatedBy = ValidPatchNullsValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidPatchNulls {
    String message() default "Explicit null is not allowed for required patch fields";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};

    interface PatchNullCheckable {
        List<String> findExplicitNullFields();
    }
}
