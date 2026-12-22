package br.com.startups.backend.common.validation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

/** CNPJ válido, com ou sem máscara. Valores vazios são aceitos; use {@code @NotBlank} para exigir. */
@Target({ ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT })
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = CnpjValidator.class)
public @interface Cnpj {

    String message() default "O CNPJ informado é inválido.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
