package com.example.parkwise.data;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private static final String PREF_NAME = "ParkWiseSession";
    private SharedPreferences sharedPreferences;
    private SharedPreferences.Editor editor;

    // Session Keys
    private static final String KEY_USER_ID = "user_id";

    // Settings Keys
    private static final String KEY_NOTIFICATIONS_ENABLED = "notifications_enabled";
    private static final String KEY_SEARCH_RADIUS = "search_radius";
    private static final String KEY_VEHICLE_TYPE_POSITION = "vehicle_type_position";

    public SessionManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();
    }

    // --- SESSION METHODS ---
    public void saveSession(long userId) {
        editor.putLong(KEY_USER_ID, userId);
        editor.commit();
    }

    public long getUserId() {
        return sharedPreferences.getLong(KEY_USER_ID, -1);
    }

    public void clearSession() {
        editor.clear();
        editor.commit();
    }

    // --- SETTINGS METHODS ---
    public void setNotificationsEnabled(boolean isEnabled) {
        editor.putBoolean(KEY_NOTIFICATIONS_ENABLED, isEnabled);
        editor.commit();
    }

    public boolean areNotificationsEnabled() {
        // Default to true
        return sharedPreferences.getBoolean(KEY_NOTIFICATIONS_ENABLED, true);
    }

    public void setSearchRadius(int radius) {
        editor.putInt(KEY_SEARCH_RADIUS, radius);
        editor.commit();
    }

    public int getSearchRadius() {
        // Default to 5 km
        return sharedPreferences.getInt(KEY_SEARCH_RADIUS, 5);
    }

    public void setVehicleTypePosition(int position) {
        editor.putInt(KEY_VEHICLE_TYPE_POSITION, position);
        editor.commit();
    }

    public int getVehicleTypePosition() {
        // Default to position 0 (the first item in the spinner)
        return sharedPreferences.getInt(KEY_VEHICLE_TYPE_POSITION, 0);
    }
}