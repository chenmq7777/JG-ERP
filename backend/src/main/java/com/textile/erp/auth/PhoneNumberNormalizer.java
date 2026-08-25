package com.textile.erp.auth;

import com.textile.erp.api.ApiException;
import org.springframework.http.HttpStatus;

public final class PhoneNumberNormalizer {

    private PhoneNumberNormalizer() {
    }

    public static String normalize(String phone) {
        if (phone == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_PHONE", "手机号不能为空");
        }
        String normalized = phone.replaceAll("\\D", "");
        if (!normalized.matches("^1\\d{10}$")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_PHONE", "手机号格式不正确");
        }
        return normalized;
    }
}
