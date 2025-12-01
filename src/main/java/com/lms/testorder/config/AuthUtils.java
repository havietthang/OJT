package com.lms.testorder.config;

public class AuthUtils {

    public static boolean hasPrivilege(String privilege) {
        UserContext ctx = UserContextHolder.get();
        if (ctx == null) return false;
        return ctx.getPrivileges().contains(privilege);
    }

    public static Long getUserId() {
        return UserContextHolder.get().getUserId();
    }
}
