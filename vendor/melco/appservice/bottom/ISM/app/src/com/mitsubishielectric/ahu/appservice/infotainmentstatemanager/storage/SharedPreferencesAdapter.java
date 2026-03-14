package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.storage;

import android.content.Context;
import android.content.SharedPreferences;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.storage.exceptions.PersistentStorageException;

public class SharedPreferencesAdapter implements IPersistentStorage {
    private static final String PREFERENCE_FILE_KEY =
            "com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.PREFERENCE_FILE";

    private final SharedPreferences mSharedPreferences;
    private final SharedPreferences.Editor mSharedPrefEditor;

    public SharedPreferencesAdapter(Context context) {
        if (context == null) {
            throw new IllegalArgumentException("Context shouldn't be null");
        }
        mSharedPreferences =
                context.getSharedPreferences(PREFERENCE_FILE_KEY, Context.MODE_PRIVATE);
        mSharedPrefEditor = mSharedPreferences.edit();
    }

    @Override
    public void putInt(String key, int value) {
        mSharedPrefEditor.putInt(key, value);
        if (!mSharedPrefEditor.commit()) {
            throw new PersistentStorageException("Can't write value to persistent storage");
        }
    }

    @Override
    public int getInt(String key, int defValue) {
        int value;
        try {
            value = mSharedPreferences.getInt(key, defValue);
        } catch (ClassCastException e) {
            throw new PersistentStorageException(
                    "Value which corresponds '" + key + "' has non-integer type", e);
        }

        return value;
    }
}
