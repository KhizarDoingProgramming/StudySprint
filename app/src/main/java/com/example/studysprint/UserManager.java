package com.example.studysprint;

import android.content.Context;
import android.content.SharedPreferences;

public class UserManager {

    private static final String PREF_NAME = "StudySprintPrefs";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_LOGGED_IN_EMAIL = "logged_in_email";
    private static final String KEY_LOGGED_IN_NAME = "logged_in_name";

    private static final String DEFAULT_ADMIN_NAME = "Admin";
    private static final String DEFAULT_ADMIN_EMAIL = "admin@gmail.com";
    private static final String DEFAULT_ADMIN_PASSWORD = "admin123";
    private static final String DEFAULT_AVATAR = "preset:cat";

    private static SharedPreferences getPrefs(Context context) {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    // StudySprint 4.0 security: passwords are stored as salted SHA-256
    // hashes ("sha256:<saltHex>:<hashHex>"), never plaintext. Legacy
    // plaintext values from v3.0 are upgraded on first successful login.
    // (A real backend with proper auth remains the long-term answer.)
    private static String hashPassword(String password) {
        try {
            byte[] salt = new byte[16];
            new java.security.SecureRandom().nextBytes(salt);
            return "sha256:" + toHex(salt) + ":" + toHex(digest(salt, password));
        } catch (Exception e) {
            throw new IllegalStateException("Password hashing unavailable", e);
        }
    }

    private static boolean verifyPassword(String stored, String candidate) {
        if (stored == null || candidate == null) return false;
        if (!stored.startsWith("sha256:")) {
            return stored.equals(candidate); // legacy v3 plaintext, upgraded by caller
        }
        String[] parts = stored.split(":");
        if (parts.length != 3) return false;
        try {
            byte[] expected = fromHex(parts[2]);
            byte[] actual = digest(fromHex(parts[1]), candidate);
            return java.security.MessageDigest.isEqual(expected, actual);
        } catch (Exception e) {
            return false;
        }
    }

    private static byte[] digest(byte[] salt, String password) throws Exception {
        java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
        md.update(salt);
        return md.digest(password.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) sb.append(String.format("%02x", b));
        return sb.toString();
    }

    private static byte[] fromHex(String hex) {
        byte[] out = new byte[hex.length() / 2];
        for (int i = 0; i < out.length; i++) {
            out[i] = (byte) Integer.parseInt(hex.substring(i * 2, i * 2 + 2), 16);
        }
        return out;
    }

    private static void ensureDefaultAdmin(Context context) {
        SharedPreferences prefs = getPrefs(context);
        String passwordKey = "user_" + DEFAULT_ADMIN_EMAIL + "_password";
        if (!prefs.contains(passwordKey)) {
            prefs.edit()
                    .putString("user_" + DEFAULT_ADMIN_EMAIL + "_name", DEFAULT_ADMIN_NAME)
                    .putString(passwordKey, hashPassword(DEFAULT_ADMIN_PASSWORD))
                    .apply();
        }
    }

    public static boolean registerUser(Context context, String name, String email, String password) {
        ensureDefaultAdmin(context);
        if (emailExists(context, email)) {
            return false; // User already exists
        }

        SharedPreferences.Editor editor = getPrefs(context).edit();
        String normalizedEmail = email.trim().toLowerCase();
        editor.putString("user_" + normalizedEmail + "_name", name.trim());
        editor.putString("user_" + normalizedEmail + "_password", hashPassword(password));
        editor.apply();
        return true;
    }

    public static boolean validateUser(Context context, String email, String password) {
        ensureDefaultAdmin(context);
        String normalizedEmail = email.trim().toLowerCase();
        String storedPassword = getPrefs(context).getString("user_" + normalizedEmail + "_password", null);
        boolean ok = verifyPassword(storedPassword, password);
        if (ok && storedPassword != null && !storedPassword.startsWith("sha256:")) {
            getPrefs(context).edit()
                    .putString("user_" + normalizedEmail + "_password", hashPassword(password))
                    .apply();
        }
        return ok;
    }

    public static boolean emailExists(Context context, String email) {
        ensureDefaultAdmin(context);
        String normalizedEmail = email.trim().toLowerCase();
        return getPrefs(context).contains("user_" + normalizedEmail + "_password");
    }

    public static boolean updatePassword(Context context, String email, String newPassword) {
        ensureDefaultAdmin(context);
        String normalizedEmail = email.trim().toLowerCase();
        if (!emailExists(context, normalizedEmail)) {
            return false;
        }

        SharedPreferences.Editor editor = getPrefs(context).edit();
        editor.putString("user_" + normalizedEmail + "_password", hashPassword(newPassword));
        editor.apply();
        return true;
    }

    public static void setLoggedInUser(Context context, String email) {
        ensureDefaultAdmin(context);
        String normalizedEmail = email.trim().toLowerCase();
        String name = getPrefs(context).getString("user_" + normalizedEmail + "_name", "Student");

        SharedPreferences.Editor editor = getPrefs(context).edit();
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putString(KEY_LOGGED_IN_EMAIL, normalizedEmail);
        editor.putString(KEY_LOGGED_IN_NAME, name);
        editor.apply();
    }

    public static boolean isLoggedIn(Context context) {
        return getPrefs(context).getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public static String getLoggedInUserName(Context context) {
        return getPrefs(context).getString(KEY_LOGGED_IN_NAME, "Student");
    }

    public static String getLoggedInUserEmail(Context context) {
        return getPrefs(context).getString(KEY_LOGGED_IN_EMAIL, DEFAULT_ADMIN_EMAIL);
    }

    public static String getUserAvatar(Context context, String email) {
        ensureDefaultAdmin(context);
        String normalizedEmail = email.trim().toLowerCase();
        return getPrefs(context).getString("user_" + normalizedEmail + "_avatar", DEFAULT_AVATAR);
    }

    public static String getLoggedInUserAvatar(Context context) {
        return getUserAvatar(context, getLoggedInUserEmail(context));
    }

    public static void setUserAvatar(Context context, String email, String avatarValue) {
        String normalizedEmail = email.trim().toLowerCase();
        getPrefs(context).edit()
                .putString("user_" + normalizedEmail + "_avatar", avatarValue)
                .apply();
    }

    public static void logout(Context context) {
        SharedPreferences.Editor editor = getPrefs(context).edit();
        editor.putBoolean(KEY_IS_LOGGED_IN, false);
        editor.remove(KEY_LOGGED_IN_EMAIL);
        editor.remove(KEY_LOGGED_IN_NAME);
        editor.apply();
    }
}