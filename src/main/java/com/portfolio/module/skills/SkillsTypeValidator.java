package com.portfolio.module.skills;

import com.portfolio.shared.exception.BusinessException;
import com.portfolio.shared.response.ApiError;

public final class SkillsTypeValidator {

    private SkillsTypeValidator() {}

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
        if (!type.equals(SkillsConstants.SECTION_TYPE)) {
            throw new BusinessException(
                ApiError.BAD_REQUEST,
                "Invalid type for Skills section. Expected type = " + SkillsConstants.SECTION_TYPE);
        }
    }
}
