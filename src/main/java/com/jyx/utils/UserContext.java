package com.jyx.utils;

import com.jyx.healthsys.entity.User;

public class UserContext {
    private static final ThreadLocal<User> currentUser = new ThreadLocal<>();

    public static void setCurrentUser(User user) {
        currentUser.set(user);
    }

    public static User getCurrentUser() {
        return currentUser.get();
    }
    public static Integer getCurrentUserId() {
        User user = currentUser.get();
        return user != null ? user.getId() : null;
    }
    public static void clear() {
        currentUser.remove();
    }
}