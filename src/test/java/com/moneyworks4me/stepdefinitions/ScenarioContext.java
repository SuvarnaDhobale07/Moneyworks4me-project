package com.moneyworks4me.stepdefinitions;

import com.moneyworks4me.utils.TestDataReader.User;

/** Shares data between step-definition classes within one scenario (thread-safe for parallel runs). */
public final class ScenarioContext {

    private static final ThreadLocal<User> CURRENT_USER = new ThreadLocal<>();

    private ScenarioContext() { }

    public static void setUser(User user) {
        CURRENT_USER.set(user);
    }

    public static User getUser() {
        User u = CURRENT_USER.get();
        if (u == null) {
            throw new IllegalStateException("No user logged in yet in this scenario");
        }
        return u;
    }

    public static void clear() {
        CURRENT_USER.remove();
    }
}
