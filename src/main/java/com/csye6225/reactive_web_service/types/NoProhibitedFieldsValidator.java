package com.csye6225.reactive_web_service.types;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.lang.reflect.Field;

public class NoProhibitedFieldsValidator implements ConstraintValidator<NoProhibitedFields, Object> {
    
    private String[] prohibitedFields;

    @Override
    public void initialize(NoProhibitedFields constraintAnnotation) {
        this.prohibitedFields = constraintAnnotation.fields();
    }

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        if (value == null || prohibitedFields == null || prohibitedFields.length == 0) {
            return true;
        }

        for (String fieldName : prohibitedFields) {
            try {
                Field field = value.getClass().getDeclaredField(fieldName);
                field.setAccessible(true);
                Object fieldValue = field.get(value);
                
                if (fieldValue != null) {
                    context.disableDefaultConstraintViolation();
                    String snakeCaseFieldName = convertToSnakeCase(fieldName);
                    context.buildConstraintViolationWithTemplate(
                            String.format("Field '%s' cannot be updated", snakeCaseFieldName))
                            .addConstraintViolation();
                    return false;
                }
            } catch (NoSuchFieldException | IllegalAccessException e) {
                return false;
            }
        }

        return true;
    }

    private String convertToSnakeCase(String camelCase) {
        return camelCase
                .replaceAll("([a-z])([A-Z])", "$1_$2")
                .toLowerCase();
    }
}
