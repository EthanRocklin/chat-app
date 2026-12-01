package com.example.chat_app.utilities;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Objects;

public class PreferenceManager {

    private final SharedPreferences sharedPreferences;

    /**
     * This constructor creates a preferences manager while the application is active.
     * @param context a Context object that provides details about the application's
     *                digital environment and device's system services
     */
    public PreferenceManager(Context context) {
        sharedPreferences = context.getSharedPreferences(Constants.KEY_PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    /**
     * This method saves a boolean value to a specified key.
     * @param key a String as the specific key
     * @param value the boolean value to be saved to the key
     */
    public void putBoolean(String key, boolean value) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean(key, value);
        editor.apply();
    }

    /**
     * This method retrieves a boolean value associated with a specified key.
     * @param key a String as the specific key
     * @return the boolean value associated with the key
     */
    public boolean getBoolean(String key) {
        return sharedPreferences.getBoolean(key, false);
    }

    /**
     * This method saves a key of type String with an associated boolean value.
     * @param key a String as the specific key
     * @param value the boolean value to be saved to the key
     */
    public void putString(String key, String value) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(key, value);
        editor.apply();
    }

    /**
     * This method retrieves a key as a String.
     * @param key a String as the specific key
     * @return the String that corresponds with the passed key
     */
    public String getString(String key) {
        return sharedPreferences.getString(key, null);
    }

    /**
     * This method deleted all preferences in the preferences manager. This is called
     * when the user logs out.
     */
    public void clear() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();
    }

}
