package com.portfolio.module.experience;

import com.portfolio.shared.exception.BusinessException;
import com.portfolio.shared.response.ApiError;

public final class ExperienceTypeValidator {

    private ExperienceTypeValidator() {}

    public static void validateQueryType(Integer type) {
        if (type == null) {
            throw new BusinessException(ApiError.BAD_REQUEST, "Query param type is required");
        }
        validateBodyType(type);
    }

    public static void validateBodyType(Integer type) {
        if (type == null) {
            throw new BusinessException(ApiError.BAD_REQUEST, "Field type is required");
        }
        if (!type.equals(ExperienceConstants.SECTION_TYPE)) {
            throw new BusinessException(
                ApiError.BAD_REQUEST,
                "Invalid type for Experience section. Expected type = " + ExperienceConstants.SECTION_TYPE);
        }
    }
}
