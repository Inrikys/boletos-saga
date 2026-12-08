package com.example.demo.boleto.adapters.in.web.validators;

import com.example.demo.boleto.adapters.in.web.annotations.CodigoBoleto;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class CodigoBoletoConstraintValidator implements ConstraintValidator<CodigoBoleto, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return false;
        }
        return CodigoBoletoValidator.isValido(value);
    }
}