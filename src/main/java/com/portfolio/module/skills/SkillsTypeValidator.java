package com.portfolio.module.skills;

import com.portfolio.shared.validation.SectionTypeValidator;

public final class SkillsTypeValidator {

    private SkillsTypeValidator() {}

    public static void validateQueryType(Integer type) {
        SectionTypeValidator.requireQueryType(type);
    }

    public static void validateBodyType(Integer type) {
        SectionTypeValidator.requireBodyType(type);
    }
}
