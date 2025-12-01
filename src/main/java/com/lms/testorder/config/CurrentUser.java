package com.lms.testorder.config;

public class CurrentUser {

    public static String userId() {
        UserContext ctx = UserContextHolder.get();
        return ctx != null ? String.valueOf(ctx.getUserId()) : null;
    }

}