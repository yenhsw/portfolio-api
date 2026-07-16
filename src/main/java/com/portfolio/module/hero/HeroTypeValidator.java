package com.portfolio.module.hero;

import com.portfolio.shared.validation.SectionTypeValidator;

public final class HeroTypeValidator {

    private HeroTypeValidator() {}

    public static void validateQueryType(Integer type) {
        SectionTypeValidator.requireQueryType(type);
    }

    public static void validateBodyType(Integer type) {
        SectionTypeValidator.requireBodyType(type);
    }
}
