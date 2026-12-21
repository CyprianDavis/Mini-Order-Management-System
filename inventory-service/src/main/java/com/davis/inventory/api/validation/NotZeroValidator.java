package com.davis.inventory.api.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Validator implementation for the {@link NotZero} constraint.
 *
 * <p>Checks whether an integer value is non-null and different from zero.
 * Returns false for null or zero values, and true for positive or
 * negative values.</p>
 */
public class NotZeroValidator implements ConstraintValidator<NotZero, Integer> {

    @Override
    public boolean isValid(Integer value, ConstraintValidatorContext context) {
        return value != null && value != 0;
    }
}