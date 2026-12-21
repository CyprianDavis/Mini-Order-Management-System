package com.davis.inventory.api.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Validation annotation that ensures a numeric value is not zero.
 *
 * <p>Allows both positive and negative values while rejecting zero.
 * Intended for fields such as stock adjustment quantities, where
 * an adjustment must represent an actual increase or decrease.</p>
 *
 * <p>Uses {@link NotZeroValidator} to perform the validation.</p>
 */
@Documented
@Constraint(validatedBy = NotZeroValidator.class)
@Target({
        ElementType.FIELD,
        ElementType.PARAMETER,
        ElementType.RECORD_COMPONENT
})
@Retention(RetentionPolicy.RUNTIME)
public @interface NotZero {

    String message() default "Value must not be zero";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}