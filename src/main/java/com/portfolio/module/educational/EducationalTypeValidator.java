package com.portfolio.module.educational;

import com.portfolio.shared.validation.SectionTypeValidator;

public final class EducationalTypeValidator {

    private EducationalTypeValidator() {}

    public static void validateQueryType(Integer type) {
        SectionTypeValidator.requireQueryType(type);
    }

    public static void validateBodyType(Integer type) {
        SectionTypeValidator.requireBodyType(type);
    }
}
