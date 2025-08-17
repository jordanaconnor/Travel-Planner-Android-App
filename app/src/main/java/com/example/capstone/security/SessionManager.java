package com.example.capstone.security;

import android.content.Context;

public final class SessionManager {
    private static final String P = "auth_session";
    private static final String K = "username";

    private SessionManager() {
    }

    public static void setLoggedIn(Context ctx, String username) {
        ctx.getSharedPreferences(P, Context.MODE_PRIVATE)
                .edit().putString(K, username).apply();
    }

    public static String getLoggedInUser(Context ctx) {
        return ctx.getSharedPreferences(P, Context.MODE_PRIVATE).getString(K, null);
    }

    public static void logout(Context ctx) {
        ctx.getSharedPreferences(P, Context.MODE_PRIVATE)
                .edit().remove(K).apply();
    }
}
