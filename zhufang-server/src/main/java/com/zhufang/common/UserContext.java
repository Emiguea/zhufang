package com.zhufang.common;

public class UserContext {
    private static final ThreadLocal<LoginUser> currentUser = new ThreadLocal<>();

    public static void setCurrentUser(LoginUser user) {
        currentUser.set(user);
    }

    public static LoginUser getCurrentUser() {
        return currentUser.get();
    }

    public static Long getUserId() {
        LoginUser user = currentUser.get();
        return user != null ? user.getUserId() : null;
    }

    public static String getUsername() {
        LoginUser user = currentUser.get();
        return user != null ? user.getUsername() : null;
    }

    public static Integer getUserType() {
        LoginUser user = currentUser.get();
        return user != null ? user.getUserType() : null;
    }

    public static void clear() {
        currentUser.remove();
    }
}