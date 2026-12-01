package com.nexustel.common;

import jakarta.servlet.http.HttpServletRequest;

import java.util.Arrays;

public final class RequestAuth {
    private RequestAuth() {
    }

    public static String userId(HttpServletRequest request) {
        return request.getHeader(AuthHeaders.USER_ID);
    }

    public static String role(HttpServletRequest request) {
        return request.getHeader(AuthHeaders.USER_ROLE);
    }

    public static boolean isCustomer(HttpServletRequest request) {
        return "CUSTOMER".equals(role(request));
    }

    public static void requireRole(HttpServletRequest request, String... roles) {
        String role = role(request);
        if (role == null || role.isBlank()) {
            throw new ApiException(401, "Unauthenticated user.");
        }
        if (Arrays.stream(roles).noneMatch(role::equals)) {
            throw new ApiException(403,
                    "Forbidden: Role '" + role + "' is not authorized to access this resource. Required roles: "
                            + String.join(", ", roles));
        }
    }
}
