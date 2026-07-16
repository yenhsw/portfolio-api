package com.portfolio.module.experience;

import com.portfolio.shared.validation.SectionTypeValidator;

public final class ExperienceTypeValidator {

    private ExperienceTypeValidator() {}

    public static void validateQueryType(Integer type) {
        SectionTypeValidator.requireQueryType(type);
    }

    public static void validateBodyType(Integer type) {
        SectionTypeValidator.requireBodyType(type);
    }
}
