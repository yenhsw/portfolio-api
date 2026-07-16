package com.portfolio.module.projects;

import com.portfolio.shared.validation.SectionTypeValidator;

public final class ProjectsTypeValidator {

    private ProjectsTypeValidator() {}

    public static void validateQueryType(Integer type) {
        SectionTypeValidator.requireQueryType(type);
    }

    public static void validateBodyType(Integer type) {
        SectionTypeValidator.requireBodyType(type);
    }
}
