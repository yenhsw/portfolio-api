package com.portfolio.shared.validation;

import com.portfolio.shared.exception.BusinessException;
import com.portfolio.shared.response.ApiError;

public final class SectionTypeValidator {

    private SectionTypeValidator() {}

    public static void requireQueryType(Integer type) {
        if (type == null) {
            throw new BusinessException(ApiError.BAD_REQUEST, "Query param type is required");
        }
        requirePositive(type);
    }

    public static void requireBodyType(Integer type) {
        if (type == null) {
            throw new BusinessException(ApiError.BAD_REQUEST, "Field type is required");
        }
        requirePositive(type);
    }

    private static void requirePositive(Integer type) {
        if (type < 1) {
            throw new BusinessException(ApiError.BAD_REQUEST, "Field type must be a positive integer");
        }
    }
}
