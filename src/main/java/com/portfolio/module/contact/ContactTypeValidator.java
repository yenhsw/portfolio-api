package com.portfolio.module.contact;

import com.portfolio.shared.validation.SectionTypeValidator;

public final class ContactTypeValidator {

    private ContactTypeValidator() {}

    public static void validateQueryType(Integer type) {
        SectionTypeValidator.requireQueryType(type);
    }

    public static void validateBodyType(Integer type) {
        SectionTypeValidator.requireBodyType(type);
    }
}
