package com.example.demo.boleto.adapters.in.web.annotations;

import com.example.demo.boleto.adapters.in.web.validators.CodigoBoletoConstraintValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = CodigoBoletoConstraintValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
public @interface CodigoBoleto {

    String message() default "Código de boleto inválido: informe 44 dígitos (código de barras) ou 47/48 dígitos (linha digitável) com dígitos verificadores válidos.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}