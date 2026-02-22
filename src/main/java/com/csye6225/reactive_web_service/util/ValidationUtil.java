package com.csye6225.reactive_web_service.util;

import org.springframework.stereotype.Component;
import org.springframework.validation.BeanPropertyBindingResult;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;
import org.springframework.validation.Validator;

import com.csye6225.reactive_web_service.exception.ValidationException;


@Component
@RequiredArgsConstructor
public class ValidationUtil {

    private final Validator validator;
    
    public <T> Mono<T> validate(T request, String fieldName) {
        BeanPropertyBindingResult errors = new BeanPropertyBindingResult(request, fieldName);
        validator.validate(request, errors);

        if (errors.hasErrors()) {
            // Collect all error messages
            String errorMessages = errors.getAllErrors().stream()
                    .map(error -> error.getDefaultMessage())
                    .reduce((msg1, msg2) -> msg1 + "; " + msg2)
                    .orElse("Validation failed");

            return Mono.error(new ValidationException(errorMessages));
        }

        return Mono.just(request);
    }

}
